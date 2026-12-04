package com.maximasoft.direksiyon.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;

/** Drives the simulator headless and checks the Turkish rule engine. */
public class RulesTest {
    static final float DT = 1 / 30f;

    static World world(String lesson) {
        World.DEBUG = true;
        World w = new World(Lesson.byId(lesson), CarSpec.HATCH, CarSpec.PLAYER_COLORS[0], false);
        w.praise = false;
        return w;
    }

    static ArrayList<Rule> rules(World w) {
        ArrayList<Rule> r = new ArrayList<>();
        for (World.Event e : w.logCopy()) r.add(e.rule);
        return r;
    }

    /** A careful driver that follows the examiner's route and the rules. */
    static final class Bot {
        final World w;
        boolean stoppedHere;
        int stopKey = -1;
        float waited;
        Bot(World w) { this.w = w; }

        void step() {
            Player p = w.player;
            if (p.atCurb) { w.update(DT); return; }
            Path path = p.path;
            float target = path.limit / 3.6f - 2.5f;
            World.Decision d = w.currentDecision();
            int turn = Path.STRAIGHT;
            if (path.kind == Path.LANE) {
                float toEnd = path.length - p.front();
                if (d != null && d.node == path.toArm.node) {
                    turn = d.turn;
                    if (toEnd < 50 && d.node.control != RoadNetwork.Control.ROUNDABOUT && d.node.arms.size() > 2) {
                        p.turnChoice = d.turn;
                        int sig = d.turn == Path.LEFT ? Vehicle.SIG_LEFT : d.turn == Path.RIGHT ? Vehicle.SIG_RIGHT : Vehicle.SIG_NONE;
                        if (sig != Vehicle.SIG_NONE && p.signal != sig && toEnd < 45) w.cmdSignal(sig);
                        if (toEnd < 40 && toEnd > 30 && p.sinceMirror > 3) w.cmdMirror();
                    }
                }
                if (turn != Path.STRAIGHT || (d != null && d.node == path.toArm.node && d.node.control == RoadNetwork.Control.ROUNDABOUT))
                    target = Math.min(target, (float) Math.sqrt(25 + 2 * 1.8f * Math.max(0, toEnd)));
                // stop line logic
                RoadNetwork.Node nd = path.toArm.node;
                float toLine = path.stopS - p.front();
                if (stopKey != path.id) { stopKey = path.id; stoppedHere = false; waited = 0; }
                boolean mustStop = false;
                if (nd.control == RoadNetwork.Control.SIGNAL) {
                    int st = nd.signal.state(path.toArm.group);
                    if (st == Signal.RED || st == Signal.RED_AMBER || (st == Signal.YELLOW && toLine > 8)) mustStop = true;
                    if (!mustStop && p.next != null && p.next.turn == Path.LEFT && toEnd < 22 && Priority.conflict(p, p.next, true) != null) {
                        target = Math.min(target, (float) Math.sqrt(2 * 2.5f * Math.max(0, Math.min(toLine, toEnd - 1.0f) - 0.5f)));
                    }
                } else if (nd.control == RoadNetwork.Control.STOP && !path.toArm.major) {
                    if (!stoppedHere) mustStop = true;
                    else if (p.next != null && Priority.conflict(p, p.next, true) != null && waited < 25) mustStop = true;
                } else if (nd.control != RoadNetwork.Control.NONE && p.next != null && toLine < 25) {
                    if (Priority.conflict(p, p.next, true) != null && waited < 25) mustStop = true;
                }
                if (path.railS >= 0 && path.rail.warning && p.front() < path.railS - 6) {
                    float d2 = path.railS - 6.5f - p.front();
                    target = Math.min(target, Math.max(0, (float) Math.sqrt(2 * 2.5f * Math.max(0, d2 - 1))));
                }
                for (Path.CwRef r : path.crosswalks) {
                    float dd = r.s - 3.5f - p.front();
                    if (dd > -1 && dd < 40 && Traffic.pedBlocking(r.cw)) target = Math.min(target, (float) Math.sqrt(2 * 2.5f * Math.max(0, dd - 0.5f)));
                }
                if (mustStop && toLine > -0.5f) {
                    target = Math.min(target, (float) Math.sqrt(2 * 2.5f * Math.max(0, toLine - 0.8f)));
                    if (toLine < 3 && p.v < 0.2f) { stoppedHere = true; waited += DT; }
                }
            } else {
                Path to = path.to;
                for (Path.CwRef r : to.crosswalks) {
                    if (r.s < 12 && Traffic.pedBlocking(r.cw)) target = Math.min(target, (float) Math.sqrt(2 * 2.5f * Math.max(0, path.length - p.front() + r.s - 4)));
                }
                target = Math.min(target, path.turn == Path.STRAIGHT && path.ringStart < 0 ? target : 6.5f);
                if (path.ringStart >= 0 && p.s > path.ringEnd - 20 && p.signal != Vehicle.SIG_RIGHT) w.cmdSignal(Vehicle.SIG_RIGHT);
            }
            if (path.kind == Path.LANE && path.seg.parkFrom >= 0 && path.forward) target = Math.min(target, 4.5f);
            if (path.kind == Path.LANE && path.toArm.node.arms.size() == 2) target = Math.min(target, (float) Math.sqrt(36 + 2 * 1.8f * Math.max(0, path.length - p.front())));
            // slow down near crosswalks where someone is waiting (careful driver)
            if (path.kind == Path.LANE) for (Path.CwRef r : path.crosswalks) {
                float dd = r.s - p.front();
                if (dd > 0 && dd < 45 && !r.cw.peds.isEmpty()) target = Math.min(target, 6f);
            }
            float gap = w.gapAhead();
            if (gap < 60) target = Math.min(target, Math.max(0, (gap - 4) / 1.6f));
            if (p.v < target - 0.3f) { p.throttle = 0.7f; p.brake = 0; }
            else if (p.v > target + 0.3f) { p.throttle = 0; p.brake = Math.min(1f, (p.v - target) / 3f + 0.2f); }
            else { p.throttle = 0.1f; p.brake = 0; }
            w.update(DT);
        }
    }

    static void run(World w, Bot b, float seconds) {
        for (int i = 0; i < seconds / DT && !w.finished; i++) b.step();
    }

    @Test
    public void networkIsConsistent() {
        RoadNetwork n = RoadNetwork.build();
        assertEquals(25, n.nodes.size());
        assertEquals(40, n.segments.size());
        for (Path l : n.lanes) {
            assertTrue("lane without exits " + l.id, !l.nexts.isEmpty());
            boolean legal = false;
            for (Path c : l.nexts) legal |= c.legal;
            assertTrue("lane without legal exit", legal);
        }
    }

    @Test
    public void carefulDriverPassesStopLesson() {
        World w = world("dur");
        Bot b = new Bot(w);
        run(w, b, 120);
        ArrayList<Rule> r = rules(w);
        assertTrue("finished", w.finished);
        assertFalse("stop sign violated: " + r, r.contains(Rule.STOP_SIGN));
        assertEquals("violations: " + r, 0, w.reds);
    }

    @Test
    public void rollingThroughStopSignIsRed() {
        World w = world("dur");
        Player p = w.player;
        for (int i = 0; i < 30 * 40 && !w.finished; i++) {
            p.throttle = p.kmh() < 30 ? 0.6f : 0f;
            w.update(DT);
            if (p.path.kind == Path.CONNECTOR) break;
        }
        assertTrue(rules(w).toString(), rules(w).contains(Rule.STOP_SIGN));
    }

    @Test
    public void curbLessonDoesNotFinishWithoutDriving() {
        World w = world("kalkis");
        for (int i = 0; i < 30 * 20; i++) w.update(DT);
        assertFalse(w.finished);
    }

    @Test
    public void speedingIsDetected() {
        World w = world("serbest");
        Player p = w.player;
        for (int i = 0; i < 30 * 12; i++) {
            p.throttle = 1;
            w.update(DT);
        }
        assertTrue(rules(w).toString(), rules(w).contains(Rule.SPEEDING));
    }

    @Test
    public void turningWithoutSignalIsRed() {
        World w = world("sag");   // route has a turn? use free drive and force a right turn instead
        w = world("serbest");
        Player p = w.player;
        for (int i = 0; i < 30 * 60; i++) {
            if (p.path.kind == Path.LANE) {
                p.turnChoice = Path.RIGHT;
                float toLine = p.path.stopS - p.front();
                p.throttle = p.kmh() < 20 ? 0.5f : 0;
                p.brake = (toLine < 12 && p.v > 2) ? 0.6f : 0;
            } else { p.throttle = 0.3f; p.brake = 0; }
            w.update(DT);
            if (p.path.kind == Path.CONNECTOR && p.path.turn == Path.RIGHT) break;
        }
        assertTrue(rules(w).toString(), rules(w).contains(Rule.TURN_NO_SIGNAL));
    }

    @Test
    public void carefulDriverCompletesLessons() {
        String[] ids = {"hiz", "isik", "yaya", "yolver", "sag", "donel", "serit", "solisik", "tren", "park"};
        StringBuilder report = new StringBuilder();
        for (String id : ids) {
            World w = world(id);
            Bot b = new Bot(w);
            if (id.equals("serit")) {
                // the lesson asks for a lane change to the left before turning left
                w.player.sinceMirror = 0;
            }
            for (int i = 0; i < 30 * 150 && !w.finished; i++) {
                if (id.equals("serit") && w.player.path.kind == Path.LANE && w.player.path.laneIdx == 1 && w.player.s > 15) {
                    if (w.player.signal != Vehicle.SIG_LEFT) w.cmdSignal(Vehicle.SIG_LEFT);
                    w.cmdMirror();
                    if (w.player.signalOnTime > 1.2f) w.player.pendingSteer = -1;
                }
                if (id.equals("park")) parkAssist(w);
                b.step();
            }
            Player pp = w.player;
            for (World.Event e : w.logCopy()) if (!e.detail.isEmpty()) report.append("   ").append(e.rule).append(": ").append(e.detail).append(" ;; ");
            report.append(id).append(": finished=").append(w.finished).append(" score=").append(w.score).append(' ').append(rules(w))
                    .append(String.format(" | path=%s seg=%s fwd=%b s=%.1f/%.1f v=%.1f gap=%.1f route=%d/%d wp=%d/%d node=%s t=%.0f", pp.path.kind == 0 ? "lane" : "conn",
                            pp.path.seg != null ? pp.path.seg.a.gi + "," + pp.path.seg.a.gj + "-" + pp.path.seg.b.gi + "," + pp.path.seg.b.gj : "-",
                            pp.path.forward, pp.s, pp.path.length, pp.v, w.gapAhead(), w.routeIdx, w.route.size(), w.wpIdx, w.lesson.waypoints.length,
                            pp.path.kind == 0 ? pp.path.toArm.node.control.toString() : pp.path.node.control.toString(), w.time)).append('\n');
        }
        System.out.println(report);
        assertFalse(report.toString(), report.toString().contains("finished=false"));
    }

    static void parkAssist(World w) {
        Player p = w.player;
        RoadNetwork.Segment s = p.path.seg;
        if (p.path.kind != Path.LANE || s.parkFrom < 0 || !p.path.forward) return;
        float mid = (s.parkFrom + s.parkTo) / 2;
        if (!p.atCurb && p.s > mid - 25) {
            if (p.signal != Vehicle.SIG_RIGHT) w.cmdSignal(Vehicle.SIG_RIGHT);
            if (p.kmh() < 20 && p.signalOnTime > 1.5f) { w.cmdMirror(); p.pendingSteer = 1; }
        }
        if (p.atCurb) {
            p.throttle = 0;
            p.brake = p.s > mid - 2 ? 1 : 0;
            if (p.s < mid - 2) p.throttle = 0.2f;
            if (p.v < 0.05f && p.s > mid - 3) {
                if (!p.handbrake) w.cmdHandbrake();
                if (p.gear != 0) w.cmdGear(0);
                if (p.engineOn) w.cmdEngine();
            }
        }
    }
}
