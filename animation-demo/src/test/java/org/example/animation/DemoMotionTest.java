package org.example.animation;

import org.junit.jupiter.api.Test;

import static org.example.animation.DemoMotion.Cue.*;
import static org.junit.jupiter.api.Assertions.*;

class DemoMotionTest {
    @Test void partitioningElapsedTimeGivesSamePoseAndRepeatedAttacksReturnHome() {
        DemoMotion largeStep = new DemoMotion();
        DemoMotion smallSteps = new DemoMotion();
        for (int repeat = 0; repeat < 5; repeat++) {
            largeStep.start(ATTACK);
            smallSteps.start(ATTACK);
            largeStep.advance(ATTACK.seconds / 2);
            for (int i = 0; i < 10; i++) smallSteps.advance(ATTACK.seconds / 20);
            assertTrue(largeStep.attackX() > 0);
            assertEquals(largeStep.attackX(), smallSteps.attackX(), 0.001);
            assertEquals(largeStep.idleY(0), smallSteps.idleY(0), 0.001);
            largeStep.advance(1);
            smallSteps.advance(1);
            assertEquals(0, largeStep.attackX());
            assertEquals(0, smallSteps.attackX());
        }
    }

    @Test void busyInputCannotRestartOrQueueAnotherCue() {
        DemoMotion demo = new DemoMotion();
        demo.start(HIT);
        demo.advance(HIT.seconds / 2);
        float peak = demo.recoilX();
        assertTrue(peak > 0);
        demo.start(HIT);
        demo.start(HP);
        assertEquals(peak, demo.recoilX());
        demo.advance(HIT.seconds / 2);
        assertNull(demo.active());
        assertEquals(0, demo.recoilX());
        assertEquals(100, demo.hpShown());
    }

    @Test void barEasesDownToZeroAndPanelCanReturnFromHidden() {
        DemoMotion demo = new DemoMotion();
        for (int start = 100; start > 0; start -= 25) {
            demo.start(HP);
            demo.advance(HP.seconds / 2);
            assertEquals(start - 12.5, demo.hpShown(), 0.001);
            demo.advance(HP.seconds);
            assertEquals(start - 25, demo.hpShown());
        }
        demo.start(HP);
        assertNull(demo.active());
        for (int endpoint : new int[]{0, 1}) {
            demo.start(MENU);
            demo.advance(MENU.seconds / 2);
            assertEquals(0.5, demo.panelVisible(), 0.001);
            demo.advance(10);
            assertEquals(endpoint, demo.panelVisible());
        }
    }

    @Test void resetDuringAnyCueCancelsItAndRestoresTheInitialScene() {
        DemoMotion demo = new DemoMotion();
        for (var cue : DemoMotion.Cue.values()) {
            demo.start(HP);
            demo.advance(1);
            demo.start(MENU);
            demo.advance(1);
            demo.toggleIdle();
            demo.start(cue);
            demo.advance(cue.seconds / 2);
            if (cue == DEFEND) assertTrue(demo.defenceBorder() > 4);
            demo.reset();
            demo.reset();
            assertTrue(demo.idleEnabled());
            assertEquals(0, demo.idleY(0));
            demo.advance(2);
            assertNull(demo.active());
            assertEquals(0, demo.attackX());
            assertEquals(0, demo.recoilX());
            assertEquals(4, demo.defenceBorder());
            assertEquals(100, demo.hpShown());
            assertEquals(1, demo.panelVisible());
        }
    }
}
