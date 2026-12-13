package com.maximasoft.direksiyon.engine;

import java.util.ArrayList;

/**
 * A2 motorcycle exam yard ("pist"): free-steering bike physics and the course manoeuvres of the
 * MEB motorcycle test (Özel MTSK Yönetmeliği; dimensions as published by Turkish riding schools):
 * slalom between 9 cones, figure of eight in two 7 m circles, 20 m x 20 cm balance line, U-turn in a
 * 6 x 8 m box, 0-40 km/h in 30 m and stop in the next 30 m, obstacle avoidance at 20 km/h and an
 * emergency stop from 20 km/h. Every stage lies on its own strip of the yard (local frame: start at
 * y = 0, riding north); the bike is moved to the next stage's start after each manoeuvre.
 *
 * Pure Java (no Android) so it can be unit tested. World frame: x east, y north, heading 0 = north.
 */
public final class MotoTrack {
    public static final int SLALOM = 0, EIGHT = 1, BALANCE = 2, UTURN = 3, ACCEL = 4, OBSTACLE = 5, BRAKE = 6;
    public static final int STAGES = 7;
    static final String[][] NAMES = {
            {"Slalom", "Slalom"}, {"Sekiz Çizme", "Figure of Eight"}, {"Denge Çizgisi", "Balance Line"},
            {"Dar Alanda U Dönüşü", "U-turn in a Box"}, {"Hızlanma ve Durma", "Accelerate and Stop"},
            {"Engelden Kaçınma", "Obstacle Avoidance"}, {"Ani Fren", "Emergency Stop"}};
    static final String[][] BRIEF = {
            {"9 koni arasında, ilk koninin SAĞINDAN başlayarak sırayla bir sağdan bir soldan geçin. Koniye değmeyin, ayağınızı yere koymayın. Düşük viteste, sabit ve az gazla, bakışınızı bir sonraki koniye çevirin.",
                    "Weave through the 9 cones, passing the first one on its RIGHT, then alternate. Do not touch a cone or put a foot down. Low gear, steady light throttle, look at the next cone."},
            {"Yerdeki iki 7 m'lik çemberin içinde sekiz çizin: önce bir çemberi, sonra diğerini tam dolaşın. Çizgi dışına çıkmayın, ayağınızı yere koymayın. Debriyajı kavrama noktasında tutun, bakışınızı dönüşün içine verin.",
                    "Ride a figure of eight inside the two 7 m circles: one full circle, then the other. Stay inside the lines and keep your feet up. Hold the clutch at the biting point and look into the turn."},
            {"20 m uzunluğundaki 20 cm genişliğindeki denge çizgisinin üzerinden ön tekerleği çizgide tutarak geçin. Ayağınızı yere koymadan, düşük hızda dengede kalın.",
                    "Ride the 20 m long, 20 cm wide balance line with the front wheel on the line. Stay balanced at low speed without putting a foot down."},
            {"6 m genişliğinde ve 8 m uzunluğundaki alanın sağından girin, alanın içinde U dönüşü yapın ve solundan çıkın. Tekerlekler alan dışına çıkmamalı, konilere değmemelisiniz.",
                    "Enter the 6 m wide, 8 m long box on the right, make a U-turn inside it and leave on the left. The wheels must stay inside and must not touch the cones."},
            {"Duruştan kalkın, ilk 30 metrede 40 km/s hıza ulaşın, sarı çizgiden sonraki 30 metre içinde ön ve arka freni birlikte kullanarak güvenle durun.",
                    "Move off, reach 40 km/h within the first 30 m, then stop safely within the next 30 m using both front and rear brakes."},
            {"Şeritte 20 km/s hızla engele yaklaşın; engele 3 metre kala şeritten çıkıp engelin yanındaki 1 m'lik boşluktan geçin ve şeride geri dönün. Erken manevra yapmayın, engele ve konilere değmeyin.",
                    "Approach the obstacle in the lane at 20 km/h; 3 m before it leave the lane, pass through the 1 m gap beside it and return to the lane. Do not swerve early or touch anything."},
            {"20 km/s hıza çıkın ve ışık kırmızı yandığında (DUR komutu) ön ve arka frenle en kısa mesafede, düz bir çizgide durun.",
                    "Reach 20 km/h and when the light turns red (STOP command) brake with both brakes and stop in the shortest distance, in a straight line."}};
    /** X offset of each stage strip in the yard. */
    public static final float[] STAGE_X = {0, 22, 40, 54, 70, 84, 98};

    public static String name(int s) { return T.en ? NAMES[s][1] : NAMES[s][0]; }
    public static String name(int s, boolean en) { return en ? NAMES[s][1] : NAMES[s][0]; }
    public static String brief(int s, boolean en) { return en ? BRIEF[s][1] : BRIEF[s][0]; }

    public interface Listener {
        void say(String tr, String en, boolean flush);
        void fault(Fault f);
        void stageChanged(int stage);
        void finished();
    }

    public static final class Fault {
        public final int stage;
        public final boolean fail;          // fails the manoeuvre (the course)
        public final String tr, en;
        Fault(int stage, boolean fail, String tr, String en) { this.stage = stage; this.fail = fail; this.tr = tr; this.en = en; }
        public String text(boolean english) { return english ? en : tr; }
    }

    public static final class Cone {
        public final float x, y;
        public boolean down;
        public float fallDir;
        Cone(float x, float y) { this.x = x; this.y = y; }
    }

    // ---- inputs (UI thread) ----
    public volatile float steer;            // -1 (left) .. +1 (right)
    public volatile float throttle, frontBrake, rearBrake;
    public volatile boolean clutch;

    // ---- bike ----
    public float x, y, heading, v;          // heading: 0 = north, + = clockwise
    public float lean, barAngle;            // degrees (render)
    public int gear;                        // 0 = N, 1..6 (automatic: 0 = N, 1 = D)
    /** Automatic gearbox (scooter CVT / DCT): no clutch, no stalling, N / D only. */
    public boolean auto;
    public boolean engineOn, standDown = true, helmet, gearOn, mirrors;
    public float rpm;
    public static final float WHEELBASE = 1.36f;
    static final float[] GEAR_MAX = {0, 8, 13, 18, 24, 31, 45};

    // ---- course ----
    public final boolean exam;
    public final int only;                  // practice a single stage, or -1 for the full course
    public int stage = -1;
    public boolean started, done, passed;
    public float time, stageTime;
    public final ArrayList<Cone> cones = new ArrayList<>();
    public final ArrayList<Fault> faults = new ArrayList<>();
    public final boolean[] stageFailed = new boolean[STAGES];
    public final boolean[] stageDone = new boolean[STAGES];
    public Listener listener;
    public volatile String hint = "";
    /** Brake test: the light is red; distance travelled since. */
    public boolean brakeLight;
    public float brakeAt = -1, brakeTrigger;
    public float speedAt30 = -1, stopDistance = -1;
    private float slowTime, outTime, wobble;
    private boolean helmetFault;
    private int slalomNext;
    private float wind1, wind2, prevA1, prevA2;
    private boolean inEight, swervedEarly, gapPassed, rearOnly, frontUsed;
    private final java.util.Random rnd = new java.util.Random();
    private final ArrayList<Runnable> commands = new ArrayList<>();

    public MotoTrack(boolean exam, int only) {
        this.exam = exam;
        this.only = only;
        buildCones();
    }

    public static float stageX(int s) { return STAGE_X[s]; }

    private void buildCones() {
        cones.clear();
        float ox;
        ox = STAGE_X[SLALOM];
        for (int i = 0; i < 9; i++) cones.add(new Cone(ox, 8 + i * 6.5f));
        ox = STAGE_X[UTURN];
        cones.add(new Cone(ox - 3, 0)); cones.add(new Cone(ox + 3, 0));
        cones.add(new Cone(ox - 3, 8)); cones.add(new Cone(ox + 3, 8));
        ox = STAGE_X[OBSTACLE];
        for (float yy = 4; yy <= 26.1f; yy += 2.5f) { cones.add(new Cone(ox - LANE, yy)); cones.add(new Cone(ox + LANE, yy)); }
        cones.add(new Cone(ox + 1.65f, 29)); cones.add(new Cone(ox + 1.65f, 31));
        for (float yy = 35; yy <= 47.1f; yy += 2.5f) { cones.add(new Cone(ox - LANE, yy)); cones.add(new Cone(ox + LANE, yy)); }
    }

    /** Half width of the obstacle-test lane (cone lines). */
    public static final float LANE = 1.1f;

    /** Obstacle block of the avoidance test (1 m wide, the 1 m gap is on its right): x range and y range. */
    public static float[] obstacle() {
        float ox = STAGE_X[OBSTACLE];
        return new float[]{ox - 0.6f, ox + 0.4f, 29.5f, 30.5f};
    }

    public void post(Runnable r) { synchronized (commands) { commands.add(r); } }

    // ------------------------------------------------------------------ commands
    public void cmdEngine() {
        post(() -> {
            if (engineOn) {
                if (v > 0.3f) { say("Hareket halindeyken motor kapatılmaz.", "Do not switch off while moving.", false); return; }
                engineOn = false;
                say("Motor durduruldu.", "Engine off.", false);
                return;
            }
            if (auto && gear != 0) { say("Motoru çalıştırmak için N konumuna alın.", "Select N to start the engine.", true); return; }
            if (gear != 0 && !clutch) { say("Motoru çalıştırmak için boş vitese alın ya da debriyajı çekin.", "Select neutral or pull the clutch to start the engine.", true); return; }
            engineOn = true;
            say("Motor çalıştı.", "Engine started.", false);
        });
    }

    public void cmdStand() {
        post(() -> {
            if (!standDown && v > 0.2f) return;
            standDown = !standDown;
            say(standDown ? "Yan sehpa açıldı." : "Yan sehpa kaldırıldı.", standDown ? "Side stand down." : "Side stand up.", false);
        });
    }

    public void cmdShift(boolean up) {
        post(() -> {
            if (auto) { gear = up ? 1 : 0; return; }
            int[] order = {1, 0, 2, 3, 4, 5, 6};
            int idx = 0;
            for (int i = 0; i < order.length; i++) if (order[i] == gear) idx = i;
            idx = Math.max(0, Math.min(order.length - 1, idx + (up ? 1 : -1)));
            // neutral sits half a click between 1st and 2nd: while rolling a full click skips it
            if (order[idx] == 0 && gear != 0 && v > 1.0f) idx += up ? 1 : -1;
            if (engineOn && !clutch && order[idx] != gear && (gear == 0 || order[idx] == 0 || v < 0.5f)) {
                say("Vites değiştirmek için debriyajı çekin.", "Pull the clutch to change gear.", true);
                return;
            }
            gear = order[idx];
        });
    }

    public void cmdMirrors() { post(() -> { mirrors = true; say("Aynalar ayarlandı.", "Mirrors adjusted.", false); }); }

    // ------------------------------------------------------------------ simulation
    public void start() {
        started = true;
        stage = only >= 0 ? only : 0;
        enterStage(stage, true);
    }

    private void enterStage(int s, boolean first) {
        stage = s;
        stageTime = 0;
        slowTime = 0;
        outTime = 0;
        float ox = STAGE_X[s];
        x = ox; y = -6; heading = 0; v = 0; lean = 0;
        if (s == BALANCE) y = -5;
        if (s == UTURN) { x = ox + 1.6f; y = -5; }
        if (s == ACCEL || s == BRAKE) y = -2;
        if (s == OBSTACLE) y = -4;
        if (!first && engineOn) { gear = 1; }
        slalomNext = 0;
        wind1 = wind2 = 0;
        prevA1 = prevA2 = Float.NaN;
        inEight = false;
        swervedEarly = false;
        gapPassed = false;
        rearOnly = false;
        frontUsed = false;
        brakeLight = false;
        brakeAt = -1;
        brakeTrigger = 24 + rnd.nextFloat() * 10;
        speedAt30 = -1;
        stopDistance = -1;
        if (listener != null) listener.stageChanged(s);
    }

    private void nextStage() {
        stageDone[stage] = true;
        if (!stageFailed[stage]) say(name(stage, false) + " tamam.", name(stage, true) + " complete.", true);
        if (only >= 0 || stage == STAGES - 1) { finish(); return; }
        enterStage(stage + 1, false);
    }

    private void finish() {
        done = true;
        boolean ok = true;
        for (int i = 0; i < STAGES; i++) if ((only < 0 || i == only) && stageFailed[i]) ok = false;
        passed = ok;
        if (listener != null) listener.finished();
    }

    private void say(String tr, String en, boolean flush) { if (listener != null) listener.say(tr, en, flush); }

    private void fault(boolean fail, String tr, String en) {
        Fault f = new Fault(stage, fail, tr, en);
        faults.add(f);
        if (fail && stage >= 0) stageFailed[stage] = true;
        if (listener != null) listener.fault(f);
    }

    public void update(float dt) {
        ArrayList<Runnable> cmds;
        synchronized (commands) { cmds = new ArrayList<>(commands); commands.clear(); }
        for (Runnable r : cmds) r.run();
        if (!started || done) return;
        time += dt;
        stageTime += dt;
        physics(dt);
        rules(dt);
    }

    private void physics(float dt) {
        float a = 0;
        if (auto) clutch = false;
        boolean drive = engineOn && gear >= 1 && !clutch;
        if (engineOn && gear >= 1 && standDown && !clutch) {
            engineOn = false;
            say("Yan sehpa açıkken vitese takınca motor durur. Sehpayı kaldırın.", "With the side stand down the engine cuts out in gear. Fold the stand.", true);
        }
        if (drive && auto) {
            // CVT: smooth pull, centrifugal clutch (no creep at idle, cannot stall)
            float r = Math.min(1f, v / 38f);
            a += throttle * 5.0f * (1f - r * r);
            rpm = 1600 + throttle * 6200 + r * 1800;
        } else if (drive) {
            float gmax = GEAR_MAX[gear];
            float lo = gear == 1 ? 0 : GEAR_MAX[gear - 1] * 0.4f;
            float r = Math.min(1f, v / gmax);
            float acc = 5.5f * (1f - r * r * r);
            if (v < lo) acc *= 0.3f;
            a += throttle * acc;
            // idle drive in 1st/2nd: the bike creeps at walking pace
            if (gear <= 2 && throttle < 0.05f && v < 1.8f) a += 0.9f;
            rpm = 1300 + Math.min(1f, v / gmax) * 9000 + throttle * 600;
            boolean braking = frontBrake + rearBrake > 0.2f;
            if ((v < 0.5f && braking && throttle < 0.05f) || (v < 1.5f && gear >= 3 && throttle > 0.1f)) {
                engineOn = false;
                v = 0;
                fault(false, "Motor stop etti (debriyaj).", "Engine stalled (clutch).");
            }
        } else rpm = engineOn ? 1300 + throttle * (clutch || gear == 0 ? 7000 : 0) : 0;
        float drag = 0.1f + 0.0012f * v * v;
        float stop = frontBrake * 6.2f + rearBrake * 3.0f;
        if (frontBrake > 0.2f) frontUsed = true;
        if (rearBrake > 0.2f && frontBrake < 0.1f && v > 4) rearOnly = true;
        v += (a - drag - stop) * dt;
        if (v < 0) v = 0;
        // steering: lock shrinks with speed
        float lock = (float) Math.toRadians(36 - Math.min(30, v * 2.2f));
        // low-speed wobble: balance gets harder the slower you ride
        wobble += ((rnd.nextFloat() - 0.5f) * 1.6f - wobble * 0.8f) * dt;
        float delta = steer * lock + (v > 0.3f ? wobble * Math.min(1f, 1.2f / Math.max(v, 0.6f)) * 0.12f : 0);
        float yawRate = v * (float) Math.tan(delta) / WHEELBASE;
        heading += yawRate * dt;
        x += (float) Math.sin(heading) * v * dt;
        y += (float) Math.cos(heading) * v * dt;
        float tl = (float) Math.toDegrees(Math.atan(v * yawRate / 9.81f));
        tl = Math.max(-42, Math.min(42, tl));
        if (v < 1.2f) tl *= v / 1.2f;
        lean += (tl - lean) * Math.min(1, dt * 6);
        barAngle += ((float) Math.toDegrees(delta) - barAngle) * Math.min(1, dt * 10);
    }

    /** Front axle position. */
    public float frontX() { return x + (float) Math.sin(heading) * WHEELBASE / 2; }
    public float frontY() { return y + (float) Math.cos(heading) * WHEELBASE / 2; }
    public float rearX() { return x - (float) Math.sin(heading) * WHEELBASE / 2; }
    public float rearY() { return y - (float) Math.cos(heading) * WHEELBASE / 2; }

    private void rules(float dt) {
        float ox = STAGE_X[stage];
        float lx = x - ox, ly = y;
        float flx = frontX() - ox, fly = frontY();
        float kmh = v * 3.6f;
        boolean moving = stageTime > 0.5f;
        if (!helmet && v > 0.5f && !helmetFault && (helmetFault = true)) fault(true, "Kasksız sürüş: aday sınava alınmaz.", "Riding without a helmet: the candidate is not examined.");
        if (standDown && v > 0.6f) { standDown = false; fault(false, "Yan sehpa açıkken hareket edildi.", "Moved off with the side stand down."); }

        // foot down: too slow inside a low-speed manoeuvre
        boolean lowSpeedZone = (stage == SLALOM && ly > 2 && ly < 66) || (stage == EIGHT && inEight)
                || (stage == BALANCE && fly > 0 && fly < 20) || (stage == UTURN && ly > 0.3f && ly < 8);
        if (lowSpeedZone && v < 0.55f) {
            slowTime += dt;
            if (slowTime > 0.35f) {
                slowTime = -999;
                fault(true, "Denge kaybedildi: ayak yere basıldı.", "Lost balance: foot put down.");
            }
        } else if (slowTime > 0) slowTime = 0;
        if (slowTime < -100 && v > 1.2f) slowTime = 0;

        // cones
        for (Cone c : cones) {
            if (c.down) continue;
            if (distToBike(c.x, c.y) < 0.36f) {
                c.down = true;
                c.fallDir = heading;
                fault(true, "Koniye çarpıldı.", "A cone was hit.");
            }
        }

        switch (stage) {
            case SLALOM: {
                if (slalomNext < 9) {
                    Cone c = cones.get(slalomNext);
                    if (y > c.y) {
                        boolean right = x > c.x;
                        boolean want = slalomNext % 2 == 0;
                        if (right != want) fault(true, (slalomNext + 1) + ". koni yanlış taraftan geçildi.", "Cone " + (slalomNext + 1) + " passed on the wrong side.");
                        slalomNext++;
                    }
                }
                if (Math.abs(lx) > 4.5f && ly > 4 && ly < 64 && outTime >= 0) { outTime = -1; fault(true, "Slalom parkurunun dışına çıkıldı.", "Left the slalom lane."); }
                if (ly > 68) nextStage();
                break;
            }
            case EIGHT: {
                float c1x = -3.5f, c2x = 3.5f, cy = 6f;
                float d1 = (float) Math.hypot(lx - c1x, ly - cy), d2 = (float) Math.hypot(lx - c2x, ly - cy);
                if (!inEight && Math.min(d1, d2) < 3.6f) inEight = true;
                if (inEight) {
                    float a1 = (float) Math.atan2(ly - cy, lx - c1x), a2 = (float) Math.atan2(ly - cy, lx - c2x);
                    if (d1 < 4.5f && !Float.isNaN(prevA1)) wind1 += Math.abs(wrap(a1 - prevA1));
                    if (d2 < 4.5f && !Float.isNaN(prevA2)) wind2 += Math.abs(wrap(a2 - prevA2));
                    prevA1 = a1; prevA2 = a2;
                    float out = Math.min(d1, d2);
                    if (out > 4.0f && outTime >= 0) { outTime = -1; fault(true, "Sekiz çizerken çember dışına çıkıldı.", "Left the circles during the figure of eight."); }
                    float need = (float) (2 * Math.PI * 0.92);
                    if (wind1 > need && wind2 > need) nextStage();
                }
                if (stageTime > 70) { fault(true, "Sekiz süresinde tamamlanamadı.", "The figure of eight was not completed in time."); nextStage(); }
                break;
            }
            case BALANCE: {
                if (fly > 0 && fly < 20 && Math.abs(flx) > 0.27f && outTime >= 0) { outTime = -1; fault(true, "Denge çizgisinin dışına çıkıldı.", "Left the balance line."); }
                if (fly > 21.5f) nextStage();
                break;
            }
            case UTURN: {
                boolean inside = ly > 0.2f;
                if (inside && ly < 9) {
                    float fx = frontX() - ox, fy = frontY(), rx = rearX() - ox, ry = rearY();
                    boolean out = Math.abs(fx) > 3 || Math.abs(rx) > 3 || fy > 8 || ry > 8;
                    if (out && outTime >= 0) { outTime = -1; fault(true, "U dönüşünde alanın dışına çıkıldı.", "Left the box during the U-turn."); }
                }
                if (ly < -1.5f && Math.cos(heading) < -0.5f && stageTime > 3) nextStage();
                if (stageTime > 60) { fault(true, "U dönüşü tamamlanamadı.", "The U-turn was not completed."); nextStage(); }
                break;
            }
            case ACCEL: {
                if (speedAt30 < 0 && ly >= 30) {
                    speedAt30 = kmh;
                    if (kmh < 37f) fault(true, "İlk 30 metrede 40 km/s hıza ulaşılamadı (" + Math.round(kmh) + " km/s).", "Did not reach 40 km/h within 30 m (" + Math.round(kmh) + " km/h).");
                    else say("Fren!", "Brake!", true);
                }
                if (speedAt30 >= 0 && v < 0.05f) {
                    if (ly > 60) fault(true, "60 metre çizgisinden önce durulamadı.", "Did not stop before the 60 m line.");
                    if (rearOnly && !frontUsed) fault(false, "Yalnız arka fren kullanıldı; ön ve arka fren birlikte kullanılmalı.", "Only the rear brake was used; use both brakes.");
                    nextStage();
                }
                if (ly > 75) { fault(true, "Durma alanı geçildi.", "Ran past the stopping area."); nextStage(); }
                break;
            }
            case OBSTACLE: {
                float[] ob = obstacle();
                if (ly > 6 && ly < 26.5f && Math.abs(lx) > 0.95f && !swervedEarly) { swervedEarly = true; fault(true, "Engele 3 metreden önce şeritten çıkıldı.", "Left the lane earlier than 3 m before the obstacle."); }
                if (speedAt30 < 0 && ly >= 26.5f) {
                    speedAt30 = kmh;
                    if (kmh < 17) fault(true, "Engele 20 km/s hızla yaklaşılmadı (" + Math.round(kmh) + " km/s).", "Did not approach at 20 km/h (" + Math.round(kmh) + " km/h).");
                }
                if (distRect(ob) < 0.3f && outTime >= 0) { outTime = -1; fault(true, "Engele çarpıldı.", "Hit the obstacle."); }
                if (ly > 29 && ly < 31 && lx > 0.45f) gapPassed = true;
                if (ly > 49) {
                    if (!gapPassed && outTime >= 0) fault(true, "Engelin yanındaki boşluktan geçilmedi.", "Did not pass through the gap.");
                    nextStage();
                }
                break;
            }
            case BRAKE: {
                if (!brakeLight && ly >= brakeTrigger && kmh > 15) {
                    brakeLight = true;
                    brakeAt = ly;
                    say("DUR!", "STOP!", true);
                }
                if (!brakeLight && ly >= 45) { fault(true, "20 km/s hıza ulaşılamadı.", "Did not reach 20 km/h."); nextStage(); break; }
                if (brakeLight && v < 0.05f) {
                    stopDistance = ly - brakeAt;
                    if (stopDistance > 10f) fault(true, "Durma mesafesi çok uzun (" + Math.round(stopDistance) + " m).", "Stopping distance too long (" + Math.round(stopDistance) + " m).");
                    else if (!frontUsed) fault(false, "Ani frende ön fren kullanılmadı.", "The front brake was not used.");
                    nextStage();
                }
                break;
            }
            default: break;
        }
        hint = hintFor(kmh);
    }

    private String hintFor(float kmh) {
        boolean en = T.en;
        if (!engineOn) return en ? "Start the engine (neutral)" : "Motoru çalıştırın (boş vites)";
        if (standDown) return en ? "Fold the side stand" : "Yan sehpayı kaldırın";
        if (gear == 0) return auto ? (en ? "Press ▲ to select D" : "▲ ile D konumunu seçin")
                : en ? "Pull the clutch, shift down (▼) to 1st" : "Debriyajı çekip ▼ ile 1. vitese alın";
        switch (stage) {
            case ACCEL: return speedAt30 < 0 ? (en ? "Full throttle: 40 km/h by the yellow line" : "Gaz: sarı çizgiye kadar 40 km/s") : (en ? "Both brakes: stop before the red line" : "İki fren: kırmızı çizgiden önce dur");
            case OBSTACLE: return y < 26.5f ? (en ? "Keep 20 km/h in the lane" : "Şeritte 20 km/s'yi koruyun") : (en ? "Now: swerve right through the gap" : "Şimdi: sağdaki boşluktan geçin");
            case BRAKE: return brakeLight ? (en ? "BRAKE!" : "FREN!") : (en ? "Reach 20 km/h and wait for the red light" : "20 km/s'ye çıkın, kırmızı ışığı bekleyin");
            case EIGHT: return (en ? "Circles: " : "Çember: ") + Math.min(100, Math.round(wind1 / (2 * Math.PI) * 100)) + "% · " + Math.min(100, Math.round(wind2 / (2 * Math.PI) * 100)) + "%";
            case SLALOM: return slalomNext < 9 ? (en ? "Next cone: pass on the " : "Sonraki koni: ") + (slalomNext % 2 == 0 ? (en ? "right" : "sağından geçin") : (en ? "left" : "solundan geçin")) : (en ? "Ride out of the slalom" : "Slalomdan çıkın");
            default: return "";
        }
    }

    private static float wrap(float a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }

    /** Distance from a point to the bike (segment between the tyre contact patches). */
    public float distToBike(float px, float py) {
        float ax = x - (float) Math.sin(heading) * 0.95f, ay = y - (float) Math.cos(heading) * 0.95f;
        float bx = x + (float) Math.sin(heading) * 0.95f, by = y + (float) Math.cos(heading) * 0.95f;
        float dx = bx - ax, dy = by - ay;
        float t = ((px - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));
        float qx = ax + dx * t, qy = ay + dy * t;
        return (float) Math.hypot(px - qx, py - qy);
    }

    private float distRect(float[] r) {
        float best = 99;
        for (int i = 0; i <= 8; i++) {
            float t = i / 8f - 0.5f;
            float px = x + (float) Math.sin(heading) * t * 1.9f, py = y + (float) Math.cos(heading) * t * 1.9f;
            float dx = Math.max(Math.max(r[0] - px, 0), px - r[1]);
            float dy = Math.max(Math.max(r[2] - py, 0), py - r[3]);
            best = Math.min(best, (float) Math.hypot(dx, dy));
        }
        return best;
    }

    public int failedCount() {
        int n = 0;
        for (boolean b : stageFailed) if (b) n++;
        return n;
    }
}
