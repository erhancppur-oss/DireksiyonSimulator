package com.maximasoft.direksiyon.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Simulation + Turkish traffic-rule checker + virtual examiner.
 * Runs on the GL thread; the UI sends commands through {@link #post(Runnable)}.
 */
public final class World {
    public interface Listener {
        /** Speech / subtitle in both languages; the UI picks the subtitle and the voice language. */
        void onSpeak(String tr, String en, int kind);
        void onViolation(Event e);
        void onFinished(World w);
    }

    public static final int SAY_INFO = 0, SAY_INSTR = 1, SAY_ERROR = 2, SAY_PRAISE = 3, SAY_HINT = 4;
    public static final float CURB = 1.15f;
    public static boolean DEBUG;

    public static final class Event {
        public final Rule rule;
        public final float time;
        public final String detail, detailEn;
        Event(Rule r, float t, String d, String dEn) { rule = r; time = t; detail = d; detailEn = dEn; }
        public String detail(boolean en) { return en ? detailEn : detail; }
    }

    public static final class Decision {
        public RoadNetwork.Node node;
        public RoadNetwork.Arm in, out;
        public int turn, exitNo;
        public boolean announced, reminded;
    }

    public final RoadNetwork net;
    public final Traffic traffic;
    public final Player player = new Player();
    public final Lesson lesson;
    public Listener listener;

    // ---- state visible to the HUD ----
    public float time;
    public volatile int score = 100;
    public volatile int reds, yellows, blues;
    public volatile boolean failed, finished, passed;
    public volatile String instruction = "", hint = "";
    public volatile int instrTurn = -1;           // arrow shown in the HUD
    public volatile float instrDist;
    public volatile boolean night;
    public volatile boolean movedOnce;
    public volatile float mirrorFlash;
    public volatile boolean emergencyNear, trainNear;
    public final ArrayList<Event> log = new ArrayList<>();
    public boolean stopOnRed = true;
    public boolean praise = true;
    /** The learner's first name (may be empty) for personal remarks. */
    public String driverName = "";
    /** Active accident scene (tow truck / ambulance), or null. */
    public volatile Incident incident;
    public int crashes;

    // ---- route ----
    public final ArrayList<Decision> route = new ArrayList<>();
    public int routeIdx, wpIdx;

    private final ConcurrentLinkedQueue<Runnable> commands = new ConcurrentLinkedQueue<>();
    private final HashMap<Rule, Float> lastRuleTime = new HashMap<>();
    private final HashSet<String> once = new HashSet<>();
    private final ArrayDeque<Runnable> later = new ArrayDeque<>();

    // rule-check helpers
    private float prevFront;
    private Path prevPath;
    private float minVNearStop = 99f;
    private float yellowDist = -1;
    private int lastLightState = -1;
    private boolean speeding, heavySpeeding;
    private float overTime, followTime, darkTime, emergencyBlock, stopTime, curbTime;
    private boolean turnSignalPending;          // signal must self-cancel after leaving the junction
    private float signalUnusedTime;
    private float hornCooldown;
    private float crashCooldown;
    private boolean hornWasDown;
    private boolean ambulanceSpawned, ambulancePassedPraised;
    private Vehicle ambulance;
    private float finishTimer = -1;
    private boolean parkJudged;
    private int pullOutChecked;
    private int approachKey = -1;
    private final float[] tmp = new float[4];

    public World(Lesson lesson, int carModel, float[] carColor, boolean manual) {
        this.lesson = lesson;
        net = RoadNetwork.build();
        traffic = new Traffic(net);
        traffic.player = player;
        traffic.targetCars = lesson.traffic;
        night = lesson.night;

        CarSpec spec = CarSpec.ALL[carModel];
        player.model = carModel;
        player.len = spec.len;
        player.width = spec.width;
        player.color = carColor;
        player.accel = spec.accel;
        player.topSpeed = spec.top;
        player.manual = manual && !CarSpec.autoOnly(carModel);
        player.moto = CarSpec.isMoto(carModel);

        Path[] ls = net.lanesFrom(lesson.start[0], lesson.start[1], lesson.start[2], lesson.start[3]);
        Path lane = ls[lesson.startInnerLane ? 0 : ls.length - 1];
        player.setPath(lane, lane.length * lesson.startFrac);
        player.atCurb = lesson.atCurb;
        player.lat = player.latTarget = lesson.atCurb ? CURB : 0;
        if (lesson.ready) {
            player.engineOn = true;
            player.belt = true;
            player.seatSet = player.mirrorsSet = true;
            player.handbrake = false;
            player.gear = player.manual ? 1 : 3;
            player.lowBeam = night ? false : false;
            movedOnce = true;
            pullOutChecked = 2;
            player.sinceMirror = 0;
        } else {
            player.gear = player.moto && !player.manual ? 2 : 0;   // automatic motorcycle: N
        }
        player.place();
        prevFront = player.front();
        prevPath = player.path;

        traffic.populate(lesson.traffic);
        traffic.clearAround(player.x, player.y, 35);
        if (lesson.night) traffic.targetCars = Math.max(10, lesson.traffic - 8);

        replan();
    }

    public void post(Runnable r) { commands.add(r); }

    // =====================================================================================
    // update
    // =====================================================================================
    public void update(float dt) {
        if (dt > 0.06f) dt = 0.06f;
        Runnable r;
        while ((r = commands.poll()) != null) r.run();
        time += dt;
        if (finished) {
            player.v = 0;
            traffic.update(dt, night);
            for (RoadNetwork.Node n : net.nodes) if (n.signal != null) n.signal.update(dt);
            return;
        }

        for (RoadNetwork.Node n : net.nodes) if (n.signal != null) n.signal.update(dt);

        Player p = player;
        if (incident != null) {
            traffic.update(dt, night);
            incident.update(dt, p);
            if (incident.done && !finished) finish();
            while (!later.isEmpty()) later.poll().run();
            return;
        }
        handleSteer();
        if (p.physics(dt)) {
            if (p.moto && p.handbrake) say("Yan sehpa açıkken vitese takınca güvenlik şalteri motoru durdurur. Sehpayı kaldırın.",
                    "With the side stand down, engaging a gear cuts the engine. Fold the stand.", SAY_HINT);
            else addViolation(Rule.STALL, "");
        }
        p.updateLateral(dt);
        if (p.atCurb && Math.abs(p.lat - CURB) > 0.02f && p.latTarget == 0) p.atCurb = false;

        // movement along the network
        float oldS = p.s;
        p.s += p.v * dt;
        p.odometer += Math.abs(p.v) * dt;
        p.wheelSpin += p.v * dt / 0.31f;
        if (p.s < 0) { p.s = 0; if (p.v < 0) p.v = 0; }
        p.next = p.path.kind == Path.LANE ? chooseNextForPlayer() : p.path.to;
        if (p.s > p.path.length) {
            if (p.next == null) { p.s = p.path.length; p.v = 0; }
            else {
                Path from = p.path;
                p.advancePath();
                onPathChanged(from, p.path);
            }
        }
        p.place();
        if (Math.abs(p.v) > 0.3f && !movedOnce) onFirstMove();

        // timers
        p.sinceMirror += dt;
        p.sinceLaneChange += dt;
        mirrorFlash = Math.max(0, mirrorFlash - dt);
        if (p.signal != Vehicle.SIG_NONE) { p.signalOnTime += dt; p.signalOnDist += Math.abs(p.v) * dt; }
        else { p.signalOnTime = 0; p.signalOnDist = 0; }

        traffic.update(dt, night);
        events(dt);
        checkRules(dt, oldS);
        directions();
        checkGoal(dt);

        prevFront = p.front();
        prevPath = p.path;
        while (!later.isEmpty()) later.poll().run();
    }

    // =====================================================================================
    // player decisions
    // =====================================================================================
    private Path chooseNextForPlayer() {
        Player p = player;
        Path lane = p.path;
        if (lane.nexts.isEmpty()) return null;
        Decision d = currentDecision();
        RoadNetwork.Node nd = lane.toArm.node;
        if (nd.control == RoadNetwork.Control.ROUNDABOUT && d != null && d.node == nd) {
            Path c = lane.nextTo(d.out, false);
            if (c != null) return c;
        }
        int want = p.turnChoice;
        if (nd.control == RoadNetwork.Control.ROUNDABOUT && (d == null || d.node != nd)) {
            // free driving: choose exit by the selected direction
            for (Path c : lane.nexts) if (c.turn == want && c.turn != Path.UTURN) return c;
        }
        Path c = lane.findNext(want, true);
        if (c == null) c = lane.findNext(want, false);
        if (c != null) return c;
        // the chosen direction does not exist (e.g. straight at a T-junction): follow instruction, else right
        if (d != null && d.node == nd) {
            c = lane.nextTo(d.out, false);
            if (c != null) return c;
        }
        c = lane.findNext(Path.RIGHT, false);
        if (c == null) c = lane.findNext(Path.LEFT, false);
        if (c == null) c = lane.findNext(Path.STRAIGHT, false);
        return c != null ? c : lane.nexts.get(0);
    }

    /** UI: steering tap (-1 left, +1 right). */
    private void handleSteer() {
        Player p = player;
        int d = p.pendingSteer;
        if (d == 0) return;
        p.pendingSteer = 0;
        Path lane = p.path;
        if (lane.kind != Path.LANE) return;
        if (p.atCurb || p.latTarget > 0.5f) {
            if (d < 0) pullOut();
            return;
        }
        float toEnd = lane.length - p.front();
        boolean hasChoice = lane.nexts.size() > 1 || lane.toArm.node.control == RoadNetwork.Control.ROUNDABOUT;
        if (toEnd < 55 && hasChoice && lane.toArm.node.control != RoadNetwork.Control.ROUNDABOUT) {
            int want = d < 0 ? Path.LEFT : Path.RIGHT;
            p.turnChoice = p.turnChoice == want ? Path.STRAIGHT : want;
            return;
        }
        if (toEnd < 55 && lane.toArm.node.control == RoadNetwork.Control.ROUNDABOUT && currentDecision() == null) {
            int want = d < 0 ? Path.LEFT : Path.RIGHT;
            p.turnChoice = p.turnChoice == want ? Path.STRAIGHT : want;
            return;
        }
        int target = lane.laneIdx + (d > 0 ? 1 : -1);
        Path[] lanes = lane.forward ? lane.seg.ab : lane.seg.ba;
        if (target < 0) {
            say("Karşı şeride geçemezsiniz. Burası iki yönlü yol; ters yöne girmek yasaktır.",
                    "You cannot move into the oncoming lane. This is a two-way road; driving the wrong way is forbidden.", SAY_HINT);
            return;
        }
        if (target >= lanes.length) {
            if (p.kmh() > 25) {
                say("Sağa yanaşmak için önce hızınızı 25 km/s altına düşürün.", "Slow down below 25 km/h before pulling over.", SAY_HINT);
                return;
            }
            // pull over to the curb
            if (p.signal != Vehicle.SIG_RIGHT) addViolation(Rule.LANE_NO_SIGNAL, "Sağa yanaşırken sağa sinyal verilmedi.", "You did not signal right when pulling over.");
            p.latTarget = CURB;
            p.atCurb = true;
            return;
        }
        Path to = lanes[target];
        int want = d > 0 ? Vehicle.SIG_RIGHT : Vehicle.SIG_LEFT;
        if (p.signal != want || p.signalOnTime < 0.8f) addViolation(Rule.LANE_NO_SIGNAL, "");
        if (p.sinceMirror > 6f) addViolation(Rule.LANE_NO_MIRROR, "Şerit değiştirmeden önce AYNA tuşuyla kontrol yapın.", "Check with the MIRROR button before changing lanes.");
        if (toEnd < 32) addViolation(Rule.SOLID_LINE, "");
        for (Vehicle o : to.vehicles) {
            if (Math.abs(o.s - p.s) < (o.len + p.len) / 2 + 0.5f) {
                addViolation(Rule.CRASH, "Şerit değiştirirken yan şeritteki araca çarpıldı. Kör noktayı kontrol edin.",
                        "You hit a car in the next lane while changing lanes. Check your blind spot.");
                o.remove();
                p.v *= 0.3f;
                onCrash(false);
                break;
            }
        }
        Traffic.changeLane(p, to, d);
        p.latTarget = 0;
        p.laneChangeT = 3f;
        p.sinceLaneChange = 0;
    }

    private void pullOut() {
        Player p = player;
        if (!p.engineOn) { say("Önce motoru çalıştırın.", "Start the engine first.", SAY_HINT); return; }
        if (pullOutChecked < 2 && lesson.atCurb) {
            if (p.signal != Vehicle.SIG_LEFT) addViolation(Rule.PULL_OUT_NO_SIGNAL, "");
            if (p.sinceMirror > 6f) addViolation(Rule.PULL_OUT_NO_MIRROR, "");
            pullOutChecked = 2;
        } else if (p.signal != Vehicle.SIG_LEFT) {
            addViolation(Rule.PULL_OUT_NO_SIGNAL, "");
        }
        p.latTarget = 0;
        p.atCurb = false;
        p.sinceLaneChange = 0;
    }

    // ---- commands from the UI ----
    public void cmdSignal(int which) {
        post(() -> {
            player.signal = player.signal == which ? Vehicle.SIG_NONE : which;
            player.signalOnTime = 0;
            player.signalOnDist = 0;
            signalUnusedTime = 0;
        });
    }

    /** Indicator stalk: sets the signal exactly (SIG_NONE cancels). */
    public void cmdSignalSet(int which) {
        post(() -> {
            if (player.signal == which) return;
            player.signal = which;
            player.signalOnTime = 0;
            player.signalOnDist = 0;
            signalUnusedTime = 0;
        });
    }

    public void cmdMirror() {
        post(() -> { player.sinceMirror = 0; mirrorFlash = 1.2f; });
    }

    public void cmdBelt() {
        post(() -> {
            player.belt = !player.belt;
            if (player.moto) say(player.belt ? "Kask takıldı, çene kayışı bağlandı. Kask kamerası kayıtta." : "Kask çıkarıldı.",
                    player.belt ? "Helmet on, chin strap fastened. Helmet camera recording." : "Helmet removed.", SAY_INFO);
            else say(player.belt ? "Emniyet kemeri takıldı." : "Emniyet kemeri çıkarıldı.", player.belt ? "Seat belt fastened." : "Seat belt unfastened.", SAY_INFO);
        });
    }
    public void cmdSeat() {
        post(() -> {
            player.seatSet = true;
            if (player.moto) say("Eldiven, mont, dizlik, dirseklik ve bot giyildi.", "Gloves, jacket, knee and elbow pads and boots on.", SAY_INFO);
            else say("Koltuk ayarlandı.", "Seat adjusted.", SAY_INFO);
        });
    }
    public void cmdMirrors() { post(() -> { player.mirrorsSet = true; player.sinceMirror = 0; mirrorFlash = 1.2f; say("Aynalar ayarlandı.", "Mirrors adjusted.", SAY_INFO); }); }

    public void cmdEngine() {
        post(() -> {
            Player p = player;
            if (p.engineOn) {
                if (Math.abs(p.v) > 0.5f) { say("Araç hareket halindeyken motor kapatılmaz.", "Do not switch off the engine while moving.", SAY_HINT); return; }
                p.engineOn = false;
                say("Motor durduruldu.", "Engine switched off.", SAY_INFO);
                return;
            }
            boolean neutral = p.manual ? (p.gear == 0 || p.clutch) : (p.gear == 0 || p.gear == 2);
            if (!neutral) {
                if (p.moto && !p.manual) say("Motoru çalıştırmak için N konumuna alın.", "Select N to start the engine.", SAY_HINT);
                else if (p.manual) say("Motoru çalıştırmak için debriyaja basın veya boş vitese alın.", "Press the clutch or select neutral to start the engine.", SAY_HINT);
                else say("Motoru çalıştırmak için vitesi P konumuna alın.", "Select P to start the engine.", SAY_HINT);
                return;
            }
            p.engineOn = true;
            say("Motor çalıştı.", "Engine started.", SAY_INFO);
        });
    }

    public void cmdHandbrake() {
        post(() -> {
            player.handbrake = !player.handbrake;
            if (player.moto) {
                if (player.handbrake && Math.abs(player.v) > 0.3f) { player.handbrake = false; say("Yan sehpa motosiklet dururken açılır.", "Only lower the side stand when stopped.", SAY_HINT); return; }
                say(player.handbrake ? "Yan sehpa açıldı." : "Yan sehpa kaldırıldı.", player.handbrake ? "Side stand down." : "Side stand up.", SAY_INFO);
            } else say(player.handbrake ? "El freni çekildi." : "El freni indirildi.", player.handbrake ? "Handbrake on." : "Handbrake released.", SAY_INFO);
        });
    }

    public void cmdGear(int g) {
        post(() -> {
            Player p = player;
            if (p.manual) {
                if (!p.clutch && p.engineOn) { say("Vites değiştirmek için önce debriyaja basın.", "Press the clutch before changing gear.", SAY_HINT); return; }
                if (g == -1 && p.v > 0.5f) { say("Geri vitese araç dururken geçilir.", "Only select reverse when the car has stopped.", SAY_HINT); return; }
                p.gear = g;
            } else if (p.moto) {
                p.gear = g == 3 ? 3 : 2;   // automatic motorcycle: N or D only
            } else {
                if ((g == 0 || g == 1) && Math.abs(p.v) > 0.5f) { say("P ve R konumuna araç tamamen dururken geçilir.", "Only select P or R when the car has fully stopped.", SAY_HINT); return; }
                p.gear = g;
            }
        });
    }

    public void cmdLowBeam() { post(() -> { player.lowBeam = !player.lowBeam; if (!player.lowBeam) player.highBeam = false; }); }
    public void cmdHighBeam() { post(() -> { player.highBeam = !player.highBeam; if (player.highBeam) player.lowBeam = true; }); }

    // =====================================================================================
    // path transitions & junction rules
    // =====================================================================================
    private void onPathChanged(Path from, Path to) {
        Player p = player;
        if (to.kind == Path.CONNECTOR) {
            Path conn = to;
            RoadNetwork.Node nd = conn.node;
            // right of way
            Vehicle v = Priority.conflict(p, conn, false);
            if (v != null) {
                Rule rule;
                switch (nd.control) {
                    case ROUNDABOUT: rule = Rule.YIELD_ROUNDABOUT; break;
                    case STOP: case YIELD: rule = from.toArm.major ? Rule.YIELD_ONCOMING : Rule.YIELD_JUNCTION; break;
                    case UNCONTROLLED: rule = isOpposite(v, from.toArm) ? Rule.YIELD_ONCOMING : Rule.YIELD_RIGHT; break;
                    default: rule = Rule.YIELD_ONCOMING; break;
                }
                addViolation(rule, "");
            } else if (praise && !lesson.exam && (nd.control == RoadNetwork.Control.ROUNDABOUT || nd.control == RoadNetwork.Control.UNCONTROLLED || nd.control == RoadNetwork.Control.YIELD) && hadToWait) {
                sayPraise("Geçiş hakkını doğru verdiniz.", "You gave way correctly.");
            }
            hadToWait = false;
            // signals for turns (roundabout exit signal is checked separately)
            if (nd.control != RoadNetwork.Control.ROUNDABOUT && conn.turn != Path.STRAIGHT && nd.arms.size() > 2) {
                int need = conn.turn == Path.LEFT ? Vehicle.SIG_LEFT : Vehicle.SIG_RIGHT;
                if (p.signal == Vehicle.SIG_NONE || p.signal == Vehicle.SIG_HAZARD) addViolation(Rule.TURN_NO_SIGNAL, cap(Path.turnName(conn.turn)) + " dönüşte sinyal yoktu.", "No signal for the " + Path.turnName(conn.turn, true) + " turn.");
                else if (p.signal != need) addViolation(Rule.TURN_WRONG_SIGNAL, "");
                else if (p.signalOnDist < 12f && p.signalOnTime < 2.5f) addViolation(Rule.LATE_SIGNAL, "");
                if (p.sinceMirror > 9f) addViolation(Rule.LANE_NO_MIRROR, "Dönüşten önce aynaya bakılmadı (AYNA tuşu).", "No mirror check before the turn (MIRROR button).");
                turnSignalPending = true;
            } else if (nd.arms.size() == 2 && conn.turn != Path.STRAIGHT) {
                turnSignalPending = p.signal != Vehicle.SIG_NONE;   // bends: signal optional
            }
            if (!conn.legal) addViolation(Rule.WRONG_LANE_TURN, "");
            // examiner's instruction
            Decision d = currentDecision();
            if (d != null && d.node == nd) {
                if (conn.to.fromArm == d.out) routeIdx++;
                else {
                    addViolation(Rule.INSTRUCTION, "İstenen: " + describe(d, false) + ".", "Asked for: " + describe(d, true) + ".");
                    later.add(this::replan);
                }
            }
            minVNearStop = 99f;
        } else {
            // entered a new lane
            if (turnSignalPending && p.signal != Vehicle.SIG_HAZARD) {
                p.signal = Vehicle.SIG_NONE;       // self-cancelling indicator
            }
            turnSignalPending = false;
            p.turnChoice = Path.STRAIGHT;
            p.prevConnector = from;
            yellowDist = -1;
            lastLightState = -1;
            minVNearStop = 99f;
            approachKey = -1;
            // waypoint progress
            if (wpIdx < lesson.waypoints.length && matches(to, lesson.waypoints[wpIdx])) wpIdx++;
            if (to.seg.school && !lesson.exam) say("Okul bölgesi. Hız sınırı 30. Çocuklara dikkat edin.", "School zone. Speed limit 30. Watch out for children.", SAY_HINT);
            if (to.seg.hospital && !lesson.exam) say("Hastane bölgesi. Korna çalmak yasaktır.", "Hospital zone. Using the horn is forbidden.", SAY_HINT);
        }
    }

    private boolean hadToWait;

    private static boolean isOpposite(Vehicle v, RoadNetwork.Arm myArm) {
        if (v.path.kind != Path.LANE || v.path.toArm == null) return false;
        RoadNetwork.Arm a = v.path.toArm;
        return a.ux * myArm.ux + a.uy * myArm.uy < -0.7f;
    }

    private boolean matches(Path lane, int[] wp) {
        RoadNetwork.Node a = net.node(wp[0], wp[1]), b = net.node(wp[2], wp[3]);
        RoadNetwork.Segment s = lane.seg;
        return lane.forward ? (s.a == a && s.b == b) : (s.b == a && s.a == b);
    }

    // =====================================================================================
    // continuous rules
    // =====================================================================================
    private void checkRules(float dt, float oldS) {
        Player p = player;
        float kmh = p.kmh();
        Path path = p.path;
        hornCooldown -= dt;
        crashCooldown -= dt;

        // preparation
        if (Math.abs(p.v) > 0.8f) {
            if (!p.belt && first("belt")) addViolation(p.moto ? Rule.NO_HELMET : Rule.NO_BELT, "");
            if (p.handbrake && first("hb" + (int) (time / 20))) addViolation(p.moto ? Rule.SIDESTAND : Rule.HANDBRAKE_ON, "");
        }

        // speed
        float limit = path.limit;
        if (kmh > limit + 3) {
            overTime += dt;
            if (overTime > 1.0f && !speeding) {
                speeding = true;
                addViolation(Rule.SPEEDING, String.format("Sınır %d km/s, hızınız %d km/s.", (int) limit, Math.round(kmh)),
                        String.format("Limit %d km/h, your speed %d km/h.", (int) limit, Math.round(kmh)));
            }
            if (kmh > limit + 30 && !heavySpeeding) {
                heavySpeeding = true;
                addViolation(Rule.SPEEDING_HEAVY, String.format("Sınır %d km/s, hızınız %d km/s.", (int) limit, Math.round(kmh)),
                        String.format("Limit %d km/h, your speed %d km/h.", (int) limit, Math.round(kmh)));
            }
        } else {
            overTime = 0;
            if (kmh < limit) { speeding = false; heavySpeeding = false; }
        }
        if (path.kind == Path.CONNECTOR && (path.turn != Path.STRAIGHT || path.ringStart >= 0) && kmh > 32 && first("ft" + path.id + "_" + (int) (time / 30))) {
            addViolation(Rule.FAST_TURN, String.format("Dönüşte hızınız %d km/s idi.", Math.round(kmh)), String.format("You took the turn at %d km/h.", Math.round(kmh)));
        }

        // approach to junction: stop line, lights, STOP sign
        if (path.kind == Path.LANE) {
            RoadNetwork.Arm arm = path.toArm;
            RoadNetwork.Node nd = arm.node;
            float front = p.front();
            float toLine = path.stopS - front;
            int key = path.id;
            if (approachKey != key) { approachKey = key; minVNearStop = 99f; yellowDist = -1; lastLightState = -1; }
            if (toLine < 14 && toLine > -1) minVNearStop = Math.min(minVNearStop, p.v);
            if (nd.control == RoadNetwork.Control.SIGNAL) {
                int st = nd.signal.state(arm.group);
                if (st == Signal.YELLOW && lastLightState == Signal.GREEN && toLine > 0) yellowDist = toLine;
                lastLightState = st;
                if (prevFront <= path.stopS && front > path.stopS && p.v > 0.3f && prevPath == path) {
                    if (st == Signal.RED || st == Signal.RED_AMBER) addViolation(Rule.RED_LIGHT, st == Signal.RED_AMBER ? "Kırmızı-sarı birlikte yanarken geçildi: bu 'hazırlan' demektir." : "",
                            st == Signal.RED_AMBER ? "You went on red and amber together: that only means get ready." : "");
                    else if (st == Signal.YELLOW && yellowDist > 0) {
                        float need = p.v * 0.8f + p.v * p.v / (2 * 4.5f);
                        if (yellowDist > need + 3) addViolation(Rule.YELLOW_LIGHT, "");
                    }
                }
                if ((st == Signal.RED || st == Signal.RED_AMBER) && p.v < 0.1f && toLine < 0 && toLine > -5 && first("sl" + key + "_" + (int) (time / 40))) {
                    addViolation(Rule.STOP_LINE, "");
                }
                if ((st == Signal.RED) && p.v < 0.1f && toLine >= 0 && toLine < 12 && praise && first("redok" + key + "_" + (int) (time / 60))) {
                    sayPraise("Kırmızıda doğru yerde durdunuz.", "You stopped in the right place at the red light.");
                }
                if (st != Signal.GREEN && toLine < 40 && toLine > 0) hadToWait = true;
            } else if (nd.control == RoadNetwork.Control.STOP && !arm.major) {
                if (prevFront <= path.stopS && front > path.stopS && prevPath == path) {
                    if (minVNearStop > 0.35f) addViolation(Rule.STOP_SIGN, "");
                    else if (praise && !lesson.exam) sayPraise("DUR levhasında tam durdunuz.", "You made a full stop at the STOP sign.");
                }
                if (p.v < 0.1f && toLine < -0.8f && toLine > -5 && first("sl" + key + "_" + (int) (time / 40))) addViolation(Rule.STOP_LINE, "");
                hadToWait = true;
            } else if (nd.control != RoadNetwork.Control.NONE) {
                if (toLine < 25 && p.v < 1f) hadToWait = true;
            }

            // level crossing
            if (path.railS >= 0) {
                float stopPt = path.railS - 6.5f;
                RoadNetwork.LevelCrossing lc = path.rail;
                if (prevFront <= stopPt && front > stopPt && p.v > 0.2f && prevPath == path && (lc.warning || lc.barrier > 0.05f)) addViolation(Rule.RAILWAY, "");
                if (lc.warning && p.v < 0.1f && front <= stopPt + 0.5f && front > stopPt - 25 && praise && first("railok" + (int) (time / 60)))
                    sayPraise("Hemzemin geçitte doğru şekilde durdunuz.", "You stopped correctly at the level crossing.");
                trainNear = lc.warning && Math.abs(path.railS - front) < 120;
            } else trainNear = false;
        }

        // crosswalks
        float fx = p.x + p.hx * p.len / 2, fy = p.y + p.hy * p.len / 2;
        for (RoadNetwork.Crosswalk cw : net.crosswalks) {
            float dx = cw.cx - p.x, dy = cw.cy - p.y;
            if (dx * dx + dy * dy > 30 * 30) continue;
            float along = cw.along(fx, fy);
            float across = cw.across(fx, fy);
            if (Math.abs(across) > cw.half) continue;
            if (Math.abs(along) < 2.3f && Math.abs(p.v) > 1.0f) {
                for (Pedestrian ped : cw.peds) {
                    if (ped.state != Pedestrian.CROSS || !ped.onRoad()) continue;
                    if (Math.abs(ped.acrossPos() - across) < 4.2f && first("ped" + cw.id + "_" + (int) (time / 15))) {
                        String dbg = DEBUG ? "cw=" + cw.id + " mid=" + cw.midblock + " ped=" + ped.acrossPos() + " me=" + across + " forced=" + ped.forced + " v=" + p.v : "";
                        addViolation(Rule.PEDESTRIAN, dbg, dbg);
                    }
                }
            }
            // stopped on the crosswalk
            float ra = cw.along(p.x, p.y);
            if (Math.abs(p.v) < 0.05f && Math.abs(ra) < p.len / 2 + 1.5f && Math.abs(across) < cw.half && stopTime > 1.5f
                    && !p.atCurb && first("swc" + cw.id + "_" + (int) (time / 60))) {
                addViolation(Rule.STOP_ON_CROSSWALK, "");
            }
            // praise for waiting
            if (praise && !lesson.exam && Math.abs(p.v) < 0.3f && along < -1 && along > -14 && Traffic.pedBlocking(cw) && first("pedok" + cw.id + "_" + (int) (time / 30))) {
                sayPraise("Yayaya yol verdiniz, aferin.", "You gave way to the pedestrian, well done.");
            }
        }
        if (Math.abs(p.v) < 0.05f) stopTime += dt; else stopTime = 0;

        // hitting pedestrians
        for (int i = 0; i < traffic.peds.size(); i++) {
            Pedestrian ped = traffic.peds.get(i);
            if (ped.state != Pedestrian.CROSS) continue;
            float dx = ped.x - p.x, dy = ped.y - p.y;
            float fwd = dx * p.hx + dy * p.hy, side = Math.abs(dx * p.hy - dy * p.hx);
            if (Math.abs(fwd) < p.len / 2 + 0.3f && side < p.width / 2 + 0.3f && Math.abs(p.v) > 1.2f) {
                addViolation(Rule.HIT_PEDESTRIAN, "", "");
                p.v = 0;
                startAmbulance(ped);
                return;
            }
        }

        // collisions with cars
        if (crashCooldown <= 0) {
            for (int i = 0; i < traffic.cars.size(); i++) {
                Vehicle o = traffic.cars.get(i);
                if (collide(p, o)) {
                    String dbg = DEBUG ? "other=" + (o.path.kind == Path.LANE ? "lane" : "conn turn=" + o.path.turn) + " me=" + (p.path.kind == Path.LANE ? "lane" : "conn") + " ov=" + o.v + " v=" + p.v + " ring=" + (o.path.ringStart >= 0) : "";
                    addViolation(Rule.CRASH, dbg, dbg);
                    o.remove();
                    p.v = 0;
                    crashCooldown = 3f;
                    onCrash(false);
                    if (incident != null) return;
                    break;
                }
            }
            if (traffic.trainHits(p.x, p.y, 1.5f)) {
                addViolation(Rule.CRASH, "Trene çarpıldı! Hemzemin geçitte bariyer kapanırken asla geçmeyin.",
                        "You were hit by the train! Never cross while the barriers are closing.");
                p.v = 0;
                crashCooldown = 5f;
                onCrash(true);
                if (incident != null) return;
            }
        }

        // following distance
        float gap = gapAhead();
        if (kmh > 20 && gap < kmh / 2f * 0.7f && gap < 60) {
            followTime += dt;
            if (followTime > 2.5f && first("fd" + (int) (time / 20))) addViolation(Rule.FOLLOW_DISTANCE, String.format("Mesafe %d m, olması gereken en az %d m.", Math.round(gap), Math.round(kmh / 2)),
                    String.format("Gap %d m, it should be at least %d m.", Math.round(gap), Math.round(kmh / 2)));
        } else followTime = 0;

        // emergency vehicles
        emergencyNear = false;
        for (Vehicle o : traffic.cars) {
            if (!o.emergency) continue;
            float dx = p.x - o.x, dy = p.y - o.y;
            float dist = (float) Math.hypot(dx, dy);
            float behind = dx * o.hx + dy * o.hy;
            if (dist < 90 && behind > 0) emergencyNear = true;
            boolean sameLane = o.path == p.path;
            if (sameLane && behind > 0 && behind < 45) {
                boolean givingWay = p.atCurb || p.latTarget > 0.5f;
                if (!givingWay) emergencyBlock += dt; else emergencyBlock = 0;
                if (emergencyBlock > 8f && first("emg" + (int) (time / 30))) addViolation(Rule.EMERGENCY, "");
            }
            if (o == ambulance && behind < -8 && !ambulancePassedPraised && praise && !lesson.exam) {
                ambulancePassedPraised = true;
                if (!hasRule(Rule.EMERGENCY)) sayPraise("Ambulansa yol verdiniz. Hayat kurtarmaya yardım ettiniz.", "You made way for the ambulance. You helped save a life.");
            }
        }

        // lights at night
        if (night && Math.abs(p.v) > 1 && !p.lowBeam && !p.highBeam) {
            darkTime += dt;
            if (darkTime > 4f && first("dark" + (int) (time / 40))) addViolation(Rule.NO_HEADLIGHTS, "");
        } else darkTime = 0;
        if (p.highBeam && oncomingWithin(130) && first("hb_" + (int) (time / 20))) addViolation(Rule.HIGH_BEAM, "");

        // horn
        boolean horn = p.hornDown;
        if (horn && !hornWasDown && hornCooldown <= 0) {
            hornCooldown = 6f;
            boolean hospital = path.seg != null && path.seg.hospital || (path.kind == Path.CONNECTOR && path.to.seg.hospital);
            if (hospital) addViolation(Rule.HORN, "Hastane bölgesinde korna çalınmaz.", "No horn in the hospital zone.");
            else if (gapAhead() > 18 && nearestPedAhead() > 18) addViolation(Rule.HORN, "");
        }
        hornWasDown = horn;

        // roundabout exit signal
        if (path.kind == Path.CONNECTOR && path.ringStart >= 0) {
            if (p.s > path.ringEnd - 10 && p.s < path.ringEnd && first("rx" + path.id + "_" + (int) (time / 30))) {
                if (p.signal != Vehicle.SIG_RIGHT) addViolation(Rule.ROUNDABOUT_EXIT_SIGNAL, "");
                turnSignalPending = true;
            }
        }

        // indicator left on
        if (p.signal == Vehicle.SIG_LEFT || p.signal == Vehicle.SIG_RIGHT) {
            boolean purpose = path.kind == Path.CONNECTOR || (path.kind == Path.LANE && path.length - p.front() < 70)
                    || p.laneChangeT > 0 || p.atCurb || !movedOnce || p.v < 0.5f;
            if (!purpose) signalUnusedTime += dt; else signalUnusedTime = 0;
            if (signalUnusedTime > 7f) {
                signalUnusedTime = 0;
                addViolation(Rule.SIGNAL_LEFT_ON, "");
                p.signal = Vehicle.SIG_NONE;
            }
        }
    }

    private boolean collide(Vehicle a, Vehicle b) {
        float dx = b.x - a.x, dy = b.y - a.y;
        if (dx * dx + dy * dy > 64) return false;
        for (int i = -1; i <= 1; i += 2) {
            float ax = a.x + a.hx * a.len * 0.28f * i, ay = a.y + a.hy * a.len * 0.28f * i;
            for (int j = -1; j <= 1; j += 2) {
                float bx = b.x + b.hx * b.len * 0.28f * j, by = b.y + b.hy * b.len * 0.28f * j;
                float r = (a.width + b.width) * 0.42f;
                float ex = bx - ax, ey = by - ay;
                if (ex * ex + ey * ey < r * r) return true;
            }
        }
        return false;
    }

    /** Distance to the car ahead in the player's lane (bumper to bumper). */
    public float gapAhead() {
        Player p = player;
        float best = 999;
        for (Vehicle o : p.path.vehicles) {
            if (o == p || o.s <= p.s) continue;
            best = Math.min(best, o.s - p.s - (o.len + p.len) / 2);
        }
        if (best > 500 && p.next != null) {
            for (Vehicle o : p.next.vehicles) best = Math.min(best, p.path.length - p.s + o.s - (o.len + p.len) / 2);
        }
        // anything straight ahead on another path (roundabout ring, merging cars)
        for (int i = 0; i < traffic.cars.size(); i++) {
            Vehicle o = traffic.cars.get(i);
            float dx = o.x - p.x, dy = o.y - p.y;
            float fwd = dx * p.hx + dy * p.hy;
            if (fwd <= 0 || fwd > 40) continue;
            if (Math.abs(dx * p.hy - dy * p.hx) > 1.9f) continue;
            best = Math.min(best, fwd - (o.len + p.len) / 2);
        }
        return best;
    }

    private float nearestPedAhead() {
        Player p = player;
        float best = 999;
        for (Pedestrian ped : traffic.peds) {
            float dx = ped.x - p.x, dy = ped.y - p.y;
            float fwd = dx * p.hx + dy * p.hy;
            if (fwd > 0 && Math.abs(dx * p.hy - dy * p.hx) < 5) best = Math.min(best, fwd);
        }
        return best;
    }

    private boolean oncomingWithin(float d) {
        Player p = player;
        for (Vehicle o : traffic.cars) {
            float dx = o.x - p.x, dy = o.y - p.y;
            float fwd = dx * p.hx + dy * p.hy;
            if (fwd < 0 || fwd > d) continue;
            if (Math.abs(dx * p.hy - dy * p.hx) > 12) continue;
            if (o.hx * p.hx + o.hy * p.hy < -0.7f) return true;
        }
        return false;
    }

    private void onFirstMove() {
        movedOnce = true;
        Player p = player;
        if (!lesson.ready) {
            if (!p.seatSet) addViolation(p.moto ? Rule.NO_GEAR : Rule.NO_SEAT, "");
            if (!p.mirrorsSet) addViolation(Rule.NO_MIRROR_SETUP, "");
        }
        if (p.atCurb && pullOutChecked < 2) {
            // moving off from the curb without steering yet: check now
            if (p.signal != Vehicle.SIG_LEFT) addViolation(Rule.PULL_OUT_NO_SIGNAL, "");
            if (p.sinceMirror > 6f) addViolation(Rule.PULL_OUT_NO_MIRROR, "");
            pullOutChecked = 2;
            p.latTarget = 0;
            p.atCurb = false;
        }
    }

    // =====================================================================================
    // scripted events (lessons / exam)
    // =====================================================================================
    private void events(float dt) {
        Player p = player;
        Path path = p.path;
        if (path.kind != Path.LANE) return;
        float front = p.front();
        RoadNetwork.Node nd = path.toArm.node;
        float toEnd = path.length - front;

        if (lesson.forcePeds && p.v > 2f) {
            for (Path.CwRef r : path.crosswalks) {
                float d = r.s - front;
                if (d > 42 && d < 60 && !Traffic.pedBlocking(r.cw) && first("fp" + r.cw.id + "_" + (int) (time / 45))) {
                    if (!lesson.exam || traffic.rnd.nextInt(100) < 55) {
                        // the pedestrian appears at the kerb on the driver's side, waits a moment, then crosses
                        boolean fromRight = r.cw.across(p.x, p.y) < 0;
                        Pedestrian ped = traffic.spawnCrosser(r.cw, false, !fromRight);
                        ped.wait = 0.8f;
                        ped.forced = true;
                    }
                }
            }
        }

        if (lesson.forceCross && toEnd > 50 && toEnd < 75 && p.v > 2f && first("fc" + path.id + "_" + (int) (time / 60))) {
            if (!lesson.exam || traffic.rnd.nextInt(100) < 60) spawnCrossTraffic(nd, path.toArm, toEnd);
        }

        if (lesson.signalStop && nd.control == RoadNetwork.Control.SIGNAL && toEnd > 55 && toEnd < 80 && first("ss" + path.id)) {
            int st = nd.signal.state(path.toArm.group);
            if (st == Signal.GREEN) nd.signal.forceYellow(path.toArm.group);
        }

        if (lesson.ambulance && !ambulanceSpawned && path.seg.avenue && p.s > 45 && toEnd > 40) {
            ambulanceSpawned = true;
            Path[] ls = path.forward ? path.seg.ab : path.seg.ba;
            Path lane = ls[0];
            float s0 = Math.max(2f, p.s - 70);
            traffic.clearAround(p.x - p.hx * 40, p.y - p.hy * 40, 30);
            ambulance = traffic.spawnAmbulance(lane, s0);
            if (ambulance == null) ambulance = traffic.spawnAmbulance(ls[ls.length - 1], s0);
            if (!lesson.exam) say("Arkadan sirenli bir ambulans geliyor! Sağ şeride geçip yavaşlayın.", "An ambulance with its siren on is coming from behind! Move to the right lane and slow down.", SAY_HINT);
        }

        if (lesson.train && path.railS >= 0 && !traffic.trainActive) {
            float d = path.railS - front;
            if (d > 70 && d < 150 && first("tr" + path.id + "_" + (int) (time / 90))) {
                traffic.scheduleTrainAt(path.rail.x, Math.max(6f, d / Math.max(p.v, 7f)) + 4f);
                if (!lesson.exam) say("Hemzemin geçide yaklaşıyorsunuz. Işıklara ve bariyere dikkat!", "You are approaching a level crossing. Watch the lights and the barrier!", SAY_HINT);
            }
        }

        // lesson hints near junctions (not in the exam)
        if (!lesson.exam && toEnd < 70 && toEnd > 40 && first("hint" + path.id + "_" + (int) (time / 60))) {
            switch (nd.control) {
                case STOP: if (!path.toArm.major) say("DUR levhası: çizgide tam durun, sonra ana yolu kontrol edin.", "STOP sign: stop fully at the line, then check the main road.", SAY_HINT); break;
                case YIELD: if (!path.toArm.major) say("YOL VER levhası: ana yoldaki araçlara yol verin.", "GIVE WAY sign: give way to traffic on the main road.", SAY_HINT); break;
                case UNCONTROLLED: say("Kontrolsüz kavşak: sağdan gelen araca yol verin.", "Uncontrolled junction: give way to traffic from the right.", SAY_HINT); break;
                case ROUNDABOUT: say("Dönel kavşak: içerideki araçlara yol verin, çıkarken sağa sinyal verin.", "Roundabout: give way to cars on it and signal right when you leave.", SAY_HINT); break;
                case SIGNAL: say("Işıklı kavşak yaklaşıyor. Hızınızı azaltın.", "Traffic lights ahead. Slow down.", SAY_HINT); break;
                default: break;
            }
        }
    }

    private void spawnCrossTraffic(RoadNetwork.Node nd, RoadNetwork.Arm myArm, float myDist) {
        float t = myDist / Math.max(4f, player.v);
        RoadNetwork.Arm src = null;
        switch (nd.control) {
            case STOP:
            case YIELD:
                if (myArm.major) {
                    if (player.turnChoice == Path.LEFT || (currentDecision() != null && currentDecision().turn == Path.LEFT)) src = opposite(nd, myArm);
                } else {
                    for (RoadNetwork.Arm a : nd.arms) if (a != myArm && a.major) { src = a; if (traffic.rnd.nextBoolean()) break; }
                }
                break;
            case UNCONTROLLED: {
                float d0x = -myArm.ux, d0y = -myArm.uy, rx = d0y, ry = -d0x;
                for (RoadNetwork.Arm a : nd.arms) if (a.ux * rx + a.uy * ry > 0.7f) src = a;
                break;
            }
            case ROUNDABOUT: {
                float d0x = -myArm.ux, d0y = -myArm.uy, lx = -d0y, ly = d0x;
                for (RoadNetwork.Arm a : nd.arms) if (a.ux * lx + a.uy * ly > 0.7f) src = a;
                if (src == null) src = opposite(nd, myArm);
                t += 1.5f;
                break;
            }
            case SIGNAL:
                src = opposite(nd, myArm);
                t += 2f;
                break;
            default:
                return;
        }
        if (src == null) return;
        Path lane = src.in[src.in.length - 1];
        float speed = lane.limit / 3.6f * 0.75f;
        float s = lane.length - Math.min(lane.length - 5, t * speed + 4);
        Vehicle v = traffic.spawnAt(lane, Math.max(3, s), 20, -1);
        if (v != null) {
            v.v = speed;
            v.desired = 0.85f;
            // go straight across so the conflict is real
            Path st = lane.findNext(Path.STRAIGHT, true);
            if (st != null && nd.control != RoadNetwork.Control.ROUNDABOUT) v.next = st;
        }
    }

    private static RoadNetwork.Arm opposite(RoadNetwork.Node nd, RoadNetwork.Arm a) {
        for (RoadNetwork.Arm b : nd.arms) if (b.ux * a.ux + b.uy * a.uy < -0.7f) return b;
        return null;
    }

    // =====================================================================================
    // route & examiner directions
    // =====================================================================================
    public Decision currentDecision() {
        return routeIdx < route.size() ? route.get(routeIdx) : null;
    }

    private void replan() {
        route.clear();
        routeIdx = 0;
        Path lane = player.path.kind == Path.LANE ? player.path : player.path.to;
        // skip waypoints already reached
        while (wpIdx < lesson.waypoints.length && matches(lane, lesson.waypoints[wpIdx])) wpIdx++;
        RoadNetwork.Segment seg = lane.seg;
        boolean fwd = lane.forward;
        for (int w = wpIdx; w < lesson.waypoints.length; w++) {
            int[] wp = lesson.waypoints[w];
            RoadNetwork.Node a = net.node(wp[0], wp[1]), b = net.node(wp[2], wp[3]);
            RoadNetwork.Segment ts = net.segment(wp[0], wp[1], wp[2], wp[3]);
            boolean tf = ts.a == a;
            ArrayList<Decision> part = bfs(seg, fwd, ts, tf);
            if (part == null) break;
            route.addAll(part);
            seg = ts;
            fwd = tf;
        }
    }

    private ArrayList<Decision> bfs(RoadNetwork.Segment s0, boolean f0, RoadNetwork.Segment s1, boolean f1) {
        int n = net.segments.size() * 2;
        int[] prev = new int[n];
        java.util.Arrays.fill(prev, -2);
        int start = s0.id * 2 + (f0 ? 1 : 0), goal = s1.id * 2 + (f1 ? 1 : 0);
        if (start == goal) return new ArrayList<>();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(start);
        prev[start] = -1;
        while (!q.isEmpty()) {
            int cur = q.poll();
            if (cur == goal) break;
            RoadNetwork.Segment s = net.segments.get(cur / 2);
            boolean f = (cur & 1) == 1;
            RoadNetwork.Node nd = f ? s.b : s.a;
            for (RoadNetwork.Arm ao : nd.arms) {
                if (ao.seg == s) continue;
                int nx = ao.seg.id * 2 + (ao.seg.a == nd ? 1 : 0);
                if (prev[nx] != -2) continue;
                prev[nx] = cur;
                q.add(nx);
            }
        }
        if (prev[goal] == -2) return null;
        ArrayList<Integer> chain = new ArrayList<>();
        for (int c = goal; c != -1; c = prev[c]) chain.add(0, c);
        ArrayList<Decision> out = new ArrayList<>();
        for (int i = 0; i + 1 < chain.size(); i++) {
            RoadNetwork.Segment s = net.segments.get(chain.get(i) / 2);
            boolean f = (chain.get(i) & 1) == 1;
            RoadNetwork.Segment t = net.segments.get(chain.get(i + 1) / 2);
            RoadNetwork.Node nd = f ? s.b : s.a;
            Decision d = new Decision();
            d.node = nd;
            d.in = nd.armOf(s);
            d.out = nd.armOf(t);
            float d0x = -d.in.ux, d0y = -d.in.uy, d1x = d.out.ux, d1y = d.out.uy;
            float cross = d0x * d1y - d0y * d1x, dot = d0x * d1x + d0y * d1y;
            d.turn = dot > 0.7f ? Path.STRAIGHT : (cross > 0 ? Path.LEFT : Path.RIGHT);
            if (nd.control == RoadNetwork.Control.ROUNDABOUT) {
                Path lane = (f ? s.ab : s.ba)[0];
                Path c = lane.nextTo(d.out, false);
                d.exitNo = c != null ? c.exitNo : 1;
            }
            out.add(d);
        }
        return out;
    }

    public String describe(Decision d, boolean en) {
        if (en) {
            if (d.node.control == RoadNetwork.Control.ROUNDABOUT) return "the " + ordinalEn(d.exitNo) + " exit at the roundabout";
            if (d.node.arms.size() == 2) return "follow the road";
            return d.turn == Path.STRAIGHT ? "straight on" : "turn " + Path.turnName(d.turn, true);
        }
        if (d.node.control == RoadNetwork.Control.ROUNDABOUT) return "dönel kavşaktan " + ordinal(d.exitNo) + " çıkış";
        if (d.node.arms.size() == 2) return "yolu takip";
        return d.turn == Path.STRAIGHT ? "düz devam" : Path.turnName(d.turn) + " dönüş";
    }

    static String ordinalEn(int n) {
        switch (n) {
            case 1: return "first";
            case 2: return "second";
            case 3: return "third";
            default: return "fourth";
        }
    }

    private static String cap(String s) { return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(T.TR) + s.substring(1); }

    static String ordinal(int n) {
        switch (n) {
            case 1: return "birinci";
            case 2: return "ikinci";
            case 3: return "üçüncü";
            default: return "dördüncü";
        }
    }

    private void directions() {
        Player p = player;
        Decision d = currentDecision();
        if (d == null) {
            instrTurn = -1;
            if (lesson.goal == Lesson.GOAL_PARK) instruction = T.t("Park alanına sağa yanaşıp park edin", "Pull over into the parking area and park");
            else if (lesson.goal == Lesson.GOAL_CURB) instruction = T.t("Uygun bir yerde sağa yanaşıp durun", "Pull over on the right where it is safe");
            else if (lesson.goal == Lesson.GOAL_FREE) instruction = T.t("Serbest sürüş", "Free drive");
            else instruction = T.t("Yolu takip edin", "Follow the road");
            return;
        }
        Path lane = p.path.kind == Path.LANE ? p.path : null;
        float dist;
        if (lane != null && lane.toArm.node == d.node) dist = lane.length - p.front();
        else if (lane != null) dist = lane.length - p.front() + 150;
        else dist = 999;
        instrDist = dist;
        instrTurn = d.node.control == RoadNetwork.Control.ROUNDABOUT ? 10 + d.exitNo : d.turn;
        String what, whatEn;
        if (d.node.control == RoadNetwork.Control.ROUNDABOUT) { what = "Dönel kavşaktan " + ordinal(d.exitNo) + " çıkıştan çıkın"; whatEn = "Take the " + ordinalEn(d.exitNo) + " exit at the roundabout"; }
        else if (d.node.arms.size() == 2) { what = "Yolu takip edin"; whatEn = "Follow the road"; }
        else if (d.turn == Path.STRAIGHT) { what = "Kavşaktan düz devam edin"; whatEn = "Go straight on at the junction"; }
        else { what = "Kavşaktan " + Path.turnName(d.turn) + " dönün"; whatEn = "Turn " + Path.turnName(d.turn, true) + " at the junction"; }
        instruction = T.t(what, whatEn);
        if (lane != null && lane.toArm.node == d.node) {
            if (!d.announced && dist < 140) {
                d.announced = true;
                if (d.node.arms.size() > 2) {
                    String extra = "", extraEn = "";
                    if (lane.laneCount > 1 && d.turn == Path.LEFT && lane.laneIdx != 0 && !lesson.exam) { extra = " Sol şeride geçin."; extraEn = " Move into the left lane."; }
                    if (lane.laneCount > 1 && d.turn == Path.RIGHT && lane.laneIdx != lane.laneCount - 1 && !lesson.exam) { extra = " Sağ şeride geçin."; extraEn = " Move into the right lane."; }
                    say("İleriden " + what.substring(0, 1).toLowerCase(T.TR) + what.substring(1) + "." + extra,
                            "Up ahead, " + whatEn.substring(0, 1).toLowerCase(java.util.Locale.US) + whatEn.substring(1) + "." + extraEn, SAY_INSTR);
                }
            }
            if (!d.reminded && dist < 48 && d.turn != Path.STRAIGHT && d.node.control != RoadNetwork.Control.ROUNDABOUT
                    && d.node.arms.size() > 2 && p.turnChoice != d.turn && !lesson.exam) {
                d.reminded = true;
                if (d.turn == Path.LEFT) say("Sola dönmek için ◄ tuşuna basın; sinyal kolunu aşağı çekmeyi unutmayın.", "Press ◄ to turn left; remember to pull the indicator stalk down.", SAY_HINT);
                else say("Sağa dönmek için ► tuşuna basın; sinyal kolunu yukarı itmeyi unutmayın.", "Press ► to turn right; remember to push the indicator stalk up.", SAY_HINT);
            }
        }
    }

    // =====================================================================================
    // goal / finishing
    // =====================================================================================
    private void checkGoal(float dt) {
        Player p = player;
        if (finishTimer >= 0) {
            finishTimer -= dt;
            if (finishTimer < 0) finish();
            return;
        }
        boolean routeDone = wpIdx >= lesson.waypoints.length && currentDecision() == null;
        if (p.path.kind != Path.LANE) return;
        switch (lesson.goal) {
            case Lesson.GOAL_ROUTE:
                if (routeDone && p.s > Math.min(55f, p.path.length * 0.5f)) {
                    say("Görev tamamlandı.", "Task completed.", SAY_INFO);
                    finishTimer = 1.5f;
                }
                break;
            case Lesson.GOAL_CURB:
            case Lesson.GOAL_PARK: {
                if (!routeDone || !movedOnce || p.odometer < 40f) break;
                if (p.atCurb && Math.abs(p.v) < 0.05f && Math.abs(p.lat - CURB) < 0.1f) {
                    curbTime += dt;
                    if (!parkJudged) {
                        parkJudged = true;
                        judgeParkSpot();
                        if (p.moto) say(p.manual ? "Şimdi boş vitese alın, motoru durdurun ve yan sehpayı açın." : "Şimdi N konumuna alın, motoru durdurun ve yan sehpayı açın.",
                                p.manual ? "Now select neutral, switch off the engine and lower the side stand." : "Now select N, switch off the engine and lower the side stand.", SAY_INSTR);
                        else say("Şimdi el frenini çekin, vitesi " + (p.manual ? "boşa" : "P konumuna") + " alın ve motoru durdurun.",
                                "Now apply the handbrake, select " + (p.manual ? "neutral" : "P") + " and switch off the engine.", SAY_INSTR);
                    }
                    boolean secured = p.moto ? p.inNeutral() && p.handbrake
                            : p.handbrake && (p.manual ? (p.gear == 0 || p.gear == 1 || p.gear == -1) : p.gear == 0);
                    if (secured && (!p.engineOn || curbTime > 12f)) {
                        if (p.engineOn && first("eng")) addViolation(Rule.PARK_INCOMPLETE, "Motor durdurulmadı.", "The engine was not switched off.");
                        if (lesson.exam) say("Park tamamlandı. Sınav bitti.", "Parking complete. The exam is over.", SAY_INFO);
                        else say("Park tamamlandı. Ders bitti.", "Parking complete. The lesson is over.", SAY_INFO);
                        finishTimer = 1.5f;
                    } else if (curbTime > 25f) {
                        addViolation(Rule.PARK_INCOMPLETE, "");
                        finishTimer = 1.0f;
                    }
                } else {
                    curbTime = 0;
                    if (!p.atCurb) parkJudged = false;
                }
                break;
            }
            default:
                break;
        }
    }

    private void judgeParkSpot() {
        Player p = player;
        Path lane = p.path;
        RoadNetwork.Segment s = lane.seg;
        float rear = p.s - p.len / 2, front = p.s + p.len / 2;
        // near a crosswalk or junction (5 m)
        for (Path.CwRef r : lane.crosswalks) {
            if (front > r.s - 2 - 5 && rear < r.s + 2 + 5) { addViolation(Rule.PARK_FORBIDDEN, "Yaya geçidine 5 m'den yakın park edildi.", "Parked within 5 m of a pedestrian crossing."); return; }
        }
        if (front > lane.length - 5 || rear < 5) { addViolation(Rule.PARK_FORBIDDEN, "Kavşağa 5 m'den yakın park edildi.", "Parked within 5 m of a junction."); return; }
        if (lane.forward && s.busStop && front > s.busFrom - 15 && rear < s.busTo + 15) {
            addViolation(Rule.PARK_FORBIDDEN, "Otobüs durağına 15 m'den yakın park edildi.", "Parked within 15 m of a bus stop.");
            return;
        }
        if (lesson.goal == Lesson.GOAL_PARK) {
            boolean inBay = lane.forward && s.parkFrom >= 0 && rear > s.parkFrom - 1.5f && front < s.parkTo + 1.5f;
            if (!inBay) addViolation(Rule.PARK_INCOMPLETE, "Araç işaretli park alanının dışında.", "The car is outside the marked parking area.");
            else if (praise) sayPraise("Park alanına doğru yanaştınız.", "You pulled into the parking area correctly.");
        }
    }

    private void finish() {
        finished = true;
        passed = !failed && score >= 70 && incident == null;
        if (listener != null) listener.onFinished(this);
    }

    // =====================================================================================
    // violations / speech
    // =====================================================================================
    public void addViolation(Rule r, String detail) { addViolation(r, detail, detail); }

    public void addViolation(Rule r, String detail, String detailEn) {
        if (finished || incident != null) return;
        Float last = lastRuleTime.get(r);
        if (last != null && time - last < 4f) return;
        lastRuleTime.put(r, time);
        Event e = new Event(r, time, detail, detailEn);
        synchronized (log) { log.add(e); }
        score = Math.max(0, score - r.sev.points);
        switch (r.sev) {
            case RED: reds++; failed = true; break;
            case YELLOW: yellows++; if (yellows >= 2) failed = true; break;
            default: blues++; break;
        }
        if (listener != null) listener.onViolation(e);
        if (lesson.exam && stopOnRed && (r.sev == Rule.Sev.RED || yellows >= 2) && finishTimer < 0) {
            finishTimer = 4.5f;
        }
    }

    public boolean hasRule(Rule r) {
        synchronized (log) {
            for (Event e : log) if (e.rule == r) return true;
        }
        return false;
    }

    private void say(String tr, String en, int kind) {
        if (kind == SAY_HINT) hint = T.t(tr, en);
        if (listener != null) listener.onSpeak(tr, en, kind);
    }

    private void sayPraise(String tr, String en) {
        if (lesson.exam) return;
        say(tr, en, SAY_PRAISE);
    }

    private String named() { return driverName == null || driverName.isEmpty() ? "" : driverName + ", "; }

    // =====================================================================================
    // accident scenes
    // =====================================================================================
    /** After a collision: too many crashes (or a crash that ends the exam, or the train) call the tow truck. */
    private void onCrash(boolean train) {
        crashes++;
        boolean examEnds = lesson.exam && stopOnRed;
        if (crashes >= 3 || train || examEnds) startTow();
        else if (crashes == 2) say(named() + "bu ikinci kazanız. Bir kaza daha olursa aracı çekici alacak.",
                named() + "that is your second crash. One more and the car will be towed away.", SAY_INFO);
    }

    /** Test hook: start the tow (false) or ambulance (true) scene now. */
    public void debugIncident(boolean ambulance) {
        post(() -> {
            Pedestrian best = null;
            float bd = Float.MAX_VALUE;
            if (ambulance) for (Pedestrian q : traffic.peds) {
                float d = (q.x - player.x) * (q.x - player.x) + (q.y - player.y) * (q.y - player.y);
                if (d < bd) { bd = d; best = q; }
            }
            if (best != null) startAmbulance(best); else startTow();
        });
    }

    private void startTow() {
        if (incident != null || finished) return;
        finishTimer = -1;
        Incident in = new Incident(Incident.TOW, player);
        player.v = 0;
        traffic.targetCars = 0;
        traffic.clearAround(player.x, player.y, 110);
        incident = in;
        say(named() + "bu sürüşte çok fazla kaza yaptınız. Lütfen dörtlüleri yakın ve araçtan inin. Aracı çekici alacak.",
                named() + "you have had too many crashes on this drive. Please switch on the hazard lights and get out of the car. A tow truck will take it away.", SAY_INFO);
    }

    private void startAmbulance(Pedestrian ped) {
        if (incident != null || finished) return;
        finishTimer = -1;
        Incident in = new Incident(Incident.AMBULANCE, player);
        ped.state = Pedestrian.DONE;
        if (ped.cw != null) ped.cw.peds.remove(ped);
        traffic.peds.remove(ped);
        in.setVictim(ped);
        player.v = 0;
        traffic.targetCars = 0;
        traffic.clearAround(player.x, player.y, 120);
        incident = in;
        say(named() + "yayaya çarptınız! Hemen durun, dörtlüleri yakın ve 112'yi arayın. Ambulans yolda.",
                named() + "you have hit a pedestrian! Stop now, switch on the hazard lights and call 112. An ambulance is on its way.", SAY_INFO);
    }

    private boolean first(String key) { return once.add(key); }

    public ArrayList<Event> logCopy() {
        synchronized (log) { return new ArrayList<>(log); }
    }
}
