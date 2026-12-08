package org.example.gdxcombat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AllyPreviewTest {
    @Test void displayedHpUsesInclusiveLowerExpressionAtEachBoundary() {
        assertEquals("Full", AllyPreview.expression(98.01f, 140));
        assertEquals("Serious", AllyPreview.expression(98, 140));
        assertEquals("Serious", AllyPreview.expression(56.01f, 140));
        assertEquals("Injured", AllyPreview.expression(56, 140));
        assertEquals("Injured", AllyPreview.expression(14.01f, 140));
        assertEquals("Weak", AllyPreview.expression(14, 140));
        assertEquals("Weak", AllyPreview.expression(0, 140));
    }
}
