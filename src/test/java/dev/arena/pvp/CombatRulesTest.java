package dev.arena.pvp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CombatRulesTest {
    @Test void approachThreshold() {
        assertFalse(CombatRules.shouldApproach(2.7));
        assertTrue(CombatRules.shouldApproach(2.71));
    }
    @Test void cooldownThreshold() {
        assertFalse(CombatRules.cooldownReady(0.94f));
        assertTrue(CombatRules.cooldownReady(0.95f));
    }
    @Test void aimEasesAndIsBounded() {
        assertEquals(6f, CombatRules.aimStep(90f, 6f), 0.001f);
        assertEquals(-6f, CombatRules.aimStep(-90f, 6f), 0.001f);
        assertEquals(0.22f, CombatRules.aimStep(1f, 6f), 0.001f);
        assertEquals(0f, CombatRules.aimStep(0f, 6f), 0.001f);
    }
    @Test void acquisitionRange() {
        assertTrue(CombatRules.targetInRange(144));
        assertFalse(CombatRules.targetInRange(144.01));
    }
}
