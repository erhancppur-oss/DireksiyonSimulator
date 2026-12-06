package com.maximasoft.direksiyon.engine;

import java.util.ArrayList;
import java.util.Random;

/** AI traffic, pedestrians and the train. */
public final class Traffic {
    public final RoadNetwork net;
    public final ArrayList<Vehicle> cars = new ArrayList<>();
    public final ArrayList<Pedestrian> peds = new ArrayList<>();
    public final Random rnd = new Random(7);
    public Player player;
    public int targetCars = 26;
    public boolean pedsEnabled = true;

    // train
    public boolean trainActive;
    public float trainX, trainDir = 1, trainTimer = 40f;
    public static final float TRAIN_LEN = 96f, TRAIN_SPEED = 21f;

    private final float[] tmp = new float[4];

    static final float[][] COLORS = {
            {0.92f, 0.92f, 0.94f}, {0.08f, 0.08f, 0.09f}, {0.55f, 0.57f, 0.6f}, {0.75f, 0.1f, 0.1f},
            {0.1f, 0.22f, 0.55f}, {0.85f, 0.85f, 0.8f}, {0.3f, 0.32f, 0.35f}, {0.45f, 0.08f, 0.12f},
            {0.12f, 0.4f, 0.25f}, {0.7f, 0.55f, 0.35f}, {0.2f, 0.5f, 0.8f}, {0.95f, 0.6f, 0.1f}};

    public Traffic(RoadNetwork net) { this.net = net; }

    // ------------------------------------------------------------------ spawning
    public void populate(int count) {
        for (int i = 0; i < count * 4 && cars.size() < count; i++) trySpawn(false);
        for (int i = 0; i < 26; i++) spawnStroller();
    }

    Vehicle trySpawn(boolean farOnly) {
        Path lane = net.lanes.get(rnd.nextInt(net.lanes.size()));
        float s = 8 + rnd.nextFloat() * Math.max(1, lane.stopS - 20);
        return spawnAt(lane, s, farOnly ? 140 : 45, -1);
    }

    public Vehicle spawnAt(Path lane, float s, float minPlayerDist, int forceModel) {
        float[] p = tmp;
        lane.sample(s, p);
        if (player != null && player.path != null) {
            float dx = p[0] - player.x, dy = p[1] - player.y;
            if (dx * dx + dy * dy < minPlayerDist * minPlayerDist) return null;
        }
        for (Vehicle o : lane.vehicles) if (Math.abs(o.s - s) < 14) return null;
        Vehicle c = new Vehicle();
        int r = rnd.nextInt(100);
        int model;
        if (forceModel >= 0) model = forceModel;
        else if (lane.seg.avenue && r < 8) model = CarSpec.BUS;
        else if (r < 20) model = CarSpec.HATCH;
        else if (r < 28) model = CarSpec.CITY;
        else if (r < 44) model = CarSpec.SEDAN;
        else if (r < 50) model = CarSpec.WAGON;
        else if (r < 58) model = CarSpec.CROSSOVER;
        else if (r < 66) model = CarSpec.SUV;
        else if (r < 78) model = CarSpec.TAXI;
        else if (r < 88) model = CarSpec.VAN;
        else if (r < 94) model = CarSpec.MINIBUS;
        else model = CarSpec.TRUCK;
        CarSpec spec = CarSpec.ALL[model];
        c.model = model;
        c.len = spec.len;
        c.width = spec.width;
        c.isBus = model == CarSpec.BUS;
        c.color = spec.fixedColor != null ? spec.fixedColor : COLORS[rnd.nextInt(COLORS.length)];
        c.desired = 0.78f + rnd.nextFloat() * 0.2f;
        if (c.isBus || model == CarSpec.TRUCK) c.desired *= 0.85f;
        c.setPath(lane, s);
        c.v = lane.limit / 3.6f * 0.5f;
        c.place();
        cars.add(c);
        return c;
    }

    public Vehicle spawnAmbulance(Path lane, float s) {
        Vehicle c = spawnAt(lane, s, 0, CarSpec.AMBULANCE);
        if (c != null) {
            c.emergency = true;
            c.desired = 1.0f;
            c.v = 15f;
        }
        return c;
    }

    void spawnStroller() {
        RoadNetwork.Segment s = net.segments.get(rnd.nextInt(net.segments.size()));
        Pedestrian p = new Pedestrian();
        p.state = Pedestrian.STROLL;
        float side = rnd.nextBoolean() ? 1 : -1;
        float off = (s.hw + 2.2f) * side;
        float t0 = s.a.r + 8, t1 = s.len - s.b.r - 8;
        p.sx0 = s.a.x + s.ux * t0 + s.nx * off;
        p.sy0 = s.a.y + s.uy * t0 + s.ny * off;
        p.sx1 = s.a.x + s.ux * t1 + s.nx * off;
        p.sy1 = s.a.y + s.uy * t1 + s.ny * off;
        p.t = rnd.nextFloat();
        p.dir = rnd.nextBoolean() ? 1 : -1;
        p.speed = (1.0f + rnd.nextFloat() * 0.5f) / Math.max(1f, t1 - t0);
        dressUp(p);
        p.place();
        peds.add(p);
    }

    void dressUp(Pedestrian p) {
        float[][] shirts = {{0.8f, 0.15f, 0.15f}, {0.15f, 0.35f, 0.75f}, {0.9f, 0.75f, 0.2f}, {0.2f, 0.6f, 0.3f},
                {0.95f, 0.95f, 0.95f}, {0.5f, 0.2f, 0.55f}, {0.9f, 0.45f, 0.1f}, {0.25f, 0.25f, 0.28f}};
        float[][] pants = {{0.15f, 0.18f, 0.3f}, {0.2f, 0.2f, 0.2f}, {0.45f, 0.35f, 0.25f}, {0.3f, 0.32f, 0.36f}};
        p.shirt = shirts[rnd.nextInt(shirts.length)];
        p.pants = pants[rnd.nextInt(pants.length)];
        p.skin = rnd.nextInt(3);
        p.phase = rnd.nextFloat() * 6f;
    }

    public Pedestrian spawnCrosser(RoadNetwork.Crosswalk cw, boolean startNow, boolean fromRight) {
        Pedestrian p = new Pedestrian();
        p.cw = cw;
        p.child = cw.school && rnd.nextInt(3) > 0;
        p.speed = p.child ? 1.15f : 1.15f + rnd.nextFloat() * 0.35f;
        boolean side = fromRight;
        p.t = side ? 0f : 1f;
        p.dir = side ? 1 : -1;
        p.offset = (rnd.nextFloat() - 0.5f) * 2.2f;
        p.state = startNow ? Pedestrian.CROSS : Pedestrian.WAIT;
        p.wait = 1.5f + rnd.nextFloat() * 3f;
        p.forced = startNow;
        dressUp(p);
        if (p.child) p.shirt = new float[]{0.15f, 0.3f, 0.65f};   // school uniform
        p.place();
        cw.peds.add(p);
        peds.add(p);
        return p;
    }

    // ------------------------------------------------------------------ update
    public void update(float dt, boolean night) {
        // AI cars
        for (int i = cars.size() - 1; i >= 0; i--) {
            Vehicle c = cars.get(i);
            if (c.dead) { cars.remove(i); continue; }
            updateCar(c, dt);
            if (c.dead) cars.remove(i);
        }
        if (cars.size() < targetCars && rnd.nextInt(20) == 0) trySpawn(true);

        // pedestrians
        if (pedsEnabled) {
            for (RoadNetwork.Crosswalk cw : net.crosswalks) updateCrosswalk(cw, dt);
        }
        for (int i = peds.size() - 1; i >= 0; i--) {
            Pedestrian p = peds.get(i);
            if (p.state == Pedestrian.STROLL) {
                p.t += p.dir * p.speed * dt;
                if (p.t > 1) { p.t = 1; p.dir = -1; }
                if (p.t < 0) { p.t = 0; p.dir = 1; }
                p.phase += dt * 6f;
                p.place();
                continue;
            }
            if (p.state == Pedestrian.CROSS) {
                // pedestrians do not walk into a car that is standing on the crosswalk
                if (!blockedByCar(p)) p.t += p.dir * p.speed * dt / (2 * p.cw.half);
                p.phase += dt * 7f;
                if (p.t > 1.02f || p.t < -0.02f) p.state = Pedestrian.DONE;
            } else if (p.state == Pedestrian.DONE) {
                p.cw.peds.remove(p);
                peds.remove(i);
                continue;
            }
            p.place();
        }

        // train
        updateTrain(dt);
    }

    private void updateCrosswalk(RoadNetwork.Crosswalk cw, float dt) {
        cw.spawnTimer -= dt;
        int waiting = 0;
        for (Pedestrian p : cw.peds) if (p.state == Pedestrian.WAIT) waiting++;
        if (cw.spawnTimer <= 0 && cw.peds.size() < 2 && peds.size() < 60) {
            cw.spawnTimer = 6 + rnd.nextFloat() * (cw.school ? 6 : 14);
            spawnCrosser(cw, false, rnd.nextBoolean());
        }
        for (Pedestrian p : cw.peds) {
            if (p.state != Pedestrian.WAIT) continue;
            p.wait -= dt;
            if (p.wait > 0) continue;
            boolean go;
            if (p.forced) {
                go = !carTooClose(cw);
            } else if (cw.signalized) {
                RoadNetwork.Node nd = cw.arm.node;
                int st = nd.signal.state(cw.arm.group);
                go = st == Signal.RED && nd.signal.untilGreen(cw.arm.group) > 9f && !carTooClose(cw);
            } else {
                go = !carComing(cw);
            }
            if (go) p.state = Pedestrian.CROSS;
        }
    }

    /** True if any vehicle would reach the crosswalk soon (pedestrians wait for a gap). */
    private boolean carComing(RoadNetwork.Crosswalk cw) {
        RoadNetwork.Segment s = cw.seg;
        for (int dir = 0; dir < 2; dir++) {
            Path[] ls = dir == 0 ? s.ab : s.ba;
            for (Path l : ls) {
                for (Path.CwRef r : l.crosswalks) {
                    if (r.cw != cw) continue;
                    for (Vehicle v : l.vehicles) {
                        float d = r.s - v.front();
                        if (d > -2 && d < 35 && v.v > 2.5f) return true;
                        if (d > -2 && d < 6) return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean blockedByCar(Pedestrian p) {
        float px = p.cw.ay * p.dir, py = -p.cw.ax * p.dir;   // walking direction
        float ax = p.x + px * 1.1f, ay = p.y + py * 1.1f;
        ArrayList<Vehicle> all = new ArrayList<>(cars);
        if (player != null) all.add(player);
        for (Vehicle v : all) {
            float dx = ax - v.x, dy = ay - v.y;
            if (dx * dx + dy * dy > 40) continue;
            float f = Math.abs(dx * v.hx + dy * v.hy), sd = Math.abs(dx * v.hy - dy * v.hx);
            if (f < v.len / 2 + 0.3f && sd < v.width / 2 + 0.3f) return true;
        }
        return false;
    }

    /** A pedestrian does not step out in front of a car that could not stop any more. */
    private boolean carTooClose(RoadNetwork.Crosswalk cw) {
        ArrayList<Vehicle> all = new ArrayList<>(cars);
        if (player != null) all.add(player);
        for (Vehicle v : all) {
            float dx = cw.cx - v.x, dy = cw.cy - v.y;
            float dist = (float) Math.hypot(dx, dy);
            if (dist > 60) continue;
            float toward = (dx * v.hx + dy * v.hy) / Math.max(0.01f, dist);
            if (toward < 0.3f && dist > 5) continue;           // moving away
            if (Math.abs(cw.across(v.x, v.y)) > cw.half + 2 && dist > 12) continue;
            if (dist - v.len / 2 < 7 + v.v * 1.6f + v.v * v.v / 12f) return true;
        }
        return false;
    }

    public static boolean pedBlocking(RoadNetwork.Crosswalk cw) {
        for (Pedestrian p : cw.peds) if (p.state == Pedestrian.CROSS) return true;
        return false;
    }

    private void updateTrain(float dt) {
        float minX = -700, maxX = (RoadNetwork.N - 1) * RoadNetwork.B + 700;
        if (!trainActive) {
            trainTimer -= dt;
            if (trainTimer <= 0) startTrain(rnd.nextBoolean());
        } else {
            trainX += trainDir * TRAIN_SPEED * dt;
            if ((trainDir > 0 && trainX - TRAIN_LEN > maxX) || (trainDir < 0 && trainX + TRAIN_LEN < minX)) {
                trainActive = false;
                trainTimer = 70 + rnd.nextFloat() * 50;
            }
        }
        for (RoadNetwork.LevelCrossing lc : net.rails) {
            boolean warn = false;
            if (trainActive) {
                float dist = (lc.x - trainX) * trainDir;        // >0: front still approaching
                warn = dist < 300 && dist > -(TRAIN_LEN + 20);
            }
            lc.warning = warn;
            if (warn) lc.barrier = Math.min(1f, lc.barrier + dt * 0.3f);
            else lc.barrier = Math.max(0f, lc.barrier - dt * 0.35f);
        }
    }

    public void startTrain(boolean eastbound) {
        float minX = -650, maxX = (RoadNetwork.N - 1) * RoadNetwork.B + 650;
        trainActive = true;
        trainDir = eastbound ? 1 : -1;
        trainX = eastbound ? minX : maxX;
    }

    /** Bring the train so that it reaches world x in about `seconds`. */
    public void scheduleTrainAt(float x, float seconds) {
        trainActive = true;
        trainDir = rnd.nextBoolean() ? 1 : -1;
        trainX = x - trainDir * TRAIN_SPEED * seconds;
    }

    /** Train occupies world point (rough box test). */
    public boolean trainHits(float x, float y, float r) {
        if (!trainActive) return false;
        if (Math.abs(y - RoadNetwork.RAIL_Y) > 1.8f + r) return false;
        float back = trainX - trainDir * TRAIN_LEN;
        float lo = Math.min(trainX, back), hi = Math.max(trainX, back);
        return x > lo - r && x < hi + r;
    }

    // ------------------------------------------------------------------ AI driving
    private void chooseNext(Vehicle c) {
        Path p = c.path;
        if (p.kind == Path.CONNECTOR) { c.next = p.to; return; }
        ArrayList<Path> opts = new ArrayList<>();
        Path straight = null;
        for (Path n : p.nexts) {
            if (!n.legal) continue;
            if (n.node.control == RoadNetwork.Control.ROUNDABOUT && n.turn == Path.UTURN) continue;
            if (c.isBus && !n.to.seg.avenue) continue;
            opts.add(n);
            if (n.turn == Path.STRAIGHT) straight = n;
        }
        if (opts.isEmpty()) {
            for (Path n : p.nexts) if (n.legal) opts.add(n);
        }
        if (opts.isEmpty()) { c.next = null; return; }
        if (straight != null && rnd.nextInt(100) < 45) c.next = straight;
        else c.next = opts.get(rnd.nextInt(opts.size()));
    }

    private void updateCar(Vehicle c, float dt) {
        c.life += dt;
        if (c.next == null) chooseNext(c);
        Path path = c.path;
        float v0 = path.limit / 3.6f * c.desired;
        if (c.emergency) v0 = 72 / 3.6f;
        if (path.kind == Path.CONNECTOR) {
            if (path.ringStart >= 0) v0 = Math.min(v0, 7.5f);
            else if (path.turn != Path.STRAIGHT) v0 = Math.min(v0, 6.0f);
        } else if (c.next != null && c.next.turn != Path.STRAIGHT) {
            float d = path.length - c.front();
            float allowed = (float) Math.sqrt(36 + 2 * 2.2f * Math.max(0, d));
            v0 = Math.min(v0, allowed);
        }

        float gap = 999, leaderV = 0;
        for (Vehicle o : path.vehicles) {
            if (o == c || o.s <= c.s) continue;
            float g = o.s - c.s - (o.len + c.len) / 2;
            if (g < gap) { gap = g; leaderV = o.v; }
        }
        if (gap > 120 && c.next != null) {
            float base = path.length - c.s;
            for (Vehicle o : c.next.vehicles) {
                if (o == c) continue;
                float g = base + o.s - (o.len + c.len) / 2;
                if (g < gap) { gap = g; leaderV = o.v; }
            }
            if (gap > 120 && c.next.kind == Path.CONNECTOR) {
                float base2 = base + c.next.length;
                for (Vehicle o : c.next.to.vehicles) {
                    float g = base2 + o.s - (o.len + c.len) / 2;
                    if (g < gap) { gap = g; leaderV = o.v; }
                }
            }
        }

        float stopAt = 999;
        if (path.kind == Path.LANE) {
            float dEnd = path.stopS - c.front();
            RoadNetwork.Arm arm = path.toArm;
            RoadNetwork.Node nd = arm.node;
            boolean mustStop = false;
            if (dEnd > -1.5f && dEnd < 70) {
                if (c.emergency) {
                    if (nd.signal != null && nd.signal.state(arm.group) != Signal.GREEN) v0 = Math.min(v0, 8f);
                } else {
                    switch (nd.control) {
                        case SIGNAL: {
                            int st = nd.signal.state(arm.group);
                            if (st == Signal.RED || st == Signal.RED_AMBER) mustStop = true;
                            else if (st == Signal.YELLOW && dEnd > c.v * c.v / 7f + 1f) mustStop = true;
                            else if (c.next != null && c.next.turn == Path.LEFT && dEnd < 25 && Priority.conflict(c, c.next, true) != null) mustStop = true;
                            break;
                        }
                        case STOP:
                            if (!arm.major) {
                                if (!c.stoppedAtLine) {
                                    mustStop = true;
                                    if (c.v < 0.3f && dEnd < 2.5f) c.stoppedAtLine = true;
                                } else if (c.next != null && c.waitTime < 7 && Priority.conflict(c, c.next, true) != null) {
                                    mustStop = true;
                                }
                                break;
                            }
                            // major arm -> fall through to left-turn check
                        case YIELD:
                        case UNCONTROLLED:
                        case ROUNDABOUT:
                            if (c.next != null && dEnd < 28 && c.waitTime < 7f && Priority.conflict(c, c.next, true) != null) mustStop = true;
                            break;
                        default:
                            break;
                    }
                }
            }
            if (mustStop) stopAt = Math.max(0, dEnd);
            if (path.railS >= 0 && path.rail.warning && !c.emergency) {
                float d = path.railS - 7 - c.front();
                if (d > -0.5f) stopAt = Math.min(stopAt, Math.max(0, d));
            }
            for (Path.CwRef r : path.crosswalks) {
                float d = r.s - 3.2f - c.front();
                if (d > -1f && d < 45 && pedBlocking(r.cw)) stopAt = Math.min(stopAt, Math.max(0, d));
            }
        } else {
            // still on the entry curve of a roundabout: keep yielding to circulating traffic
            if (path.ringStart >= 0 && c.front() < path.ringStart - 0.5f && !c.emergency
                    && Priority.ringConflict(c, path, true, 1.2f) != null) {
                stopAt = Math.min(stopAt, Math.max(0, path.ringStart - 1.5f - c.front()));
            }
            Path to = path.to;
            for (Path.CwRef r : to.crosswalks) {
                if (r.s > 12) continue;
                float d = path.length - c.front() + r.s - 3.2f;
                if (d > -1f && pedBlocking(r.cw)) stopAt = Math.min(stopAt, Math.max(0, d));
            }
        }
        if (c.next != null && c.next.kind == Path.LANE) {
            // just before the end of a connector: look at crosswalks of next lane handled above
        } else if (c.next == null && path.kind == Path.LANE) {
            stopAt = Math.min(stopAt, path.length - c.front());
        }

        // safety cone (player and crossing traffic)
        float cone = 5f + c.v * 1.3f;
        Player pl = player;
        if (pl != null && pl.path != null) {
            float g = coneGap(c, pl.x, pl.y, pl.len, cone);
            if (g < gap) { gap = g; leaderV = Math.max(0, pl.v * 0.5f); }
        }
        for (int i = 0; i < cars.size(); i++) {
            Vehicle o = cars.get(i);
            if (o == c || o.path == c.path) continue;
            float dx = o.x - c.x, dy = o.y - c.y;
            if (dx * dx + dy * dy > cone * cone + 30) continue;
            float g = coneGap(c, o.x, o.y, o.len, cone);
            if (g < gap) { gap = g; leaderV = 0; }
        }
        for (int i = 0; i < peds.size(); i++) {
            Pedestrian p = peds.get(i);
            if (p.state != Pedestrian.CROSS) continue;
            float g = coneGap(c, p.x, p.y, 0.6f, cone);
            if (g < stopAt) stopAt = Math.max(0, g);
        }

        if (stopAt < gap) { gap = stopAt; leaderV = 0; }

        // IDM
        float v = c.v;
        float sStar = 2.0f + v * 1.1f + v * (v - leaderV) / (2 * (float) Math.sqrt(2.0f * 3.0f));
        float acc = 2.0f * (1 - (float) Math.pow(v / Math.max(0.5f, v0), 4) - (sStar / Math.max(0.2f, gap)) * (sStar / Math.max(0.2f, gap)));
        if (acc < -9f) acc = -9f;
        c.braking = acc < -0.5f;
        c.v = Math.max(0, v + acc * dt);
        if (gap < 0.3f) c.v = Math.min(c.v, 0.2f);
        c.s += c.v * dt;
        c.wheelSpin += c.v * dt / 0.32f;
        if (c.v < 0.3f) c.waitTime += dt; else c.waitTime = 0;

        // blinkers for turns
        if (c.next != null && c.path.kind == Path.LANE && c.path.length - c.s < 45) {
            c.signal = c.next.turn == Path.LEFT ? Vehicle.SIG_LEFT : c.next.turn == Path.RIGHT ? Vehicle.SIG_RIGHT : Vehicle.SIG_NONE;
            if (c.next.ringStart >= 0) c.signal = Vehicle.SIG_RIGHT;
        } else if (c.path.kind == Path.LANE) c.signal = Vehicle.SIG_NONE;

        // emergency: give way by moving right on avenues
        if (!c.emergency && path.kind == Path.LANE && path.laneCount == 2 && path.laneIdx == 0 && c.lat == 0) {
            for (Vehicle o : path.vehicles) {
                if (o.emergency && o.s < c.s && c.s - o.s < 60) {
                    Path right = (path.forward ? path.seg.ab : path.seg.ba)[1];
                    if (laneFree(right, c.s, 12)) changeLane(c, right, +1);
                    break;
                }
            }
        }
        if (c.lat != 0) {
            float step = 1.4f * dt;
            if (Math.abs(c.lat) <= step) c.lat = 0; else c.lat -= Math.signum(c.lat) * step;
        }

        if (c.s > c.path.length) {
            if (c.next == null) { c.remove(); return; }
            boolean wasLane = c.path.kind == Path.LANE;
            c.advancePath();
            if (wasLane) { c.stoppedAtLine = false; }
            if (c.path.kind == Path.LANE) chooseNext(c);
        }
        c.place();
        if (c.emergency && player != null) {
            float dx = c.x - player.x, dy = c.y - player.y;
            if (c.life > 20 && dx * dx + dy * dy > 350 * 350) c.remove();
        }
    }

    private float coneGap(Vehicle c, float ox, float oy, float olen, float cone) {
        float dx = ox - c.x, dy = oy - c.y;
        float fwd = dx * c.hx + dy * c.hy;
        if (fwd <= 0 || fwd > cone + olen) return 999;
        float side = Math.abs(dx * c.hy - dy * c.hx);
        if (side > 1.9f) return 999;
        return fwd - (olen + c.len) / 2;
    }

    public static boolean laneFree(Path lane, float s, float margin) {
        for (Vehicle o : lane.vehicles) if (Math.abs(o.s - s) < margin) return false;
        return true;
    }

    public static void changeLane(Vehicle c, Path to, int dirRight) {
        float off = to.seg.laneOff(to.laneIdx) - to.seg.laneOff(c.path.laneIdx);
        c.path.vehicles.remove(c);
        c.path = to;
        to.vehicles.add(c);
        c.lat -= off;   // the car stays where it is; it now sits beside its new lane centre
        c.next = null;
    }

    public void clearAround(float x, float y, float r) {
        for (Vehicle c : cars) {
            float dx = c.x - x, dy = c.y - y;
            if (dx * dx + dy * dy < r * r) c.remove();
        }
    }
}
