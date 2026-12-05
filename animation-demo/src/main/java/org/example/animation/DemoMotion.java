package org.example.animation;

/** Sample choreography in reference units. Only one finite motion can own the timeline. */
final class DemoMotion {
    enum Cue {
        ATTACK(0.55), HIT(0.28), DEFEND(0.65), HP(0.60), MENU(0.38);

        final double seconds;
        Cue(double seconds) { this.seconds = seconds; }
    }

    private static final double IDLE_PERIOD = 1.8;
    private Cue cue;
    private double elapsed;
    private double idleTime;
    private boolean idle = true;
    private boolean panelOpen = true;
    private int hp = 100;
    private int nextHp;

    void start(Cue next) {
        if (cue != null || (next == Cue.HP && hp == 0)) return;
        cue = next;
        elapsed = 0;
        nextHp = Math.max(0, hp - 25);
    }

    void advance(double seconds) {
        if (idle) idleTime = (idleTime + seconds) % IDLE_PERIOD;
        if (cue == null) return;
        elapsed += seconds;
        if (elapsed >= cue.seconds) {
            if (cue == Cue.MENU) panelOpen = !panelOpen;
            if (cue == Cue.HP) hp = nextHp;
            cue = null;
            elapsed = 0;
        }
    }

    void reset() {
        cue = null;
        elapsed = 0;
        idle = true;
        idleTime = 0;
        panelOpen = true;
        hp = 100;
        nextHp = hp;
    }

    void toggleIdle() {
        idle = !idle;
        idleTime = 0;
    }

    boolean idleEnabled() { return idle; }
    Cue active() { return cue; }

    private double easedProgress() {
        double t = elapsed / cue.seconds;
        return t * t * (3 - 2 * t);
    }

    // Smooth excursion with zero displacement and velocity at either endpoint.
    private float pulse(Cue motion) {
        if (cue != motion) return 0;
        return (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * elapsed / motion.seconds));
    }

    float idleY(double phase) {
        return idle ? (float) (7 * Math.sin(2 * Math.PI * idleTime / IDLE_PERIOD + phase)) : 0;
    }
    float attackX() { return 420 * pulse(Cue.ATTACK); }
    float recoilX() { return 48 * pulse(Cue.HIT); }
    float defenceBorder() { return 4 + 14 * pulse(Cue.DEFEND); }
    float hpShown() { return cue == Cue.HP ? (float) (hp + (nextHp - hp) * easedProgress()) : hp; }
    float panelVisible() {
        double progress = cue == Cue.MENU ? easedProgress() : 0;
        return (float) (panelOpen ? 1 - progress : progress);
    }
}
