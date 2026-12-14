package dev.arena.pvp;

/** Pure thresholds shared by the client controller and tests. Distances are blocks. */
public final class CombatRules {
    private CombatRules() { }
    public static boolean shouldApproach(double distance) { return distance > 2.7; }
    public static boolean cooldownReady(float progress) { return progress >= 0.95f; }
    /** Ease towards the current aim rather than jumping directly to it. */
    public static float aimStep(float angularError, float maxStep) {
        return Math.max(-maxStep, Math.min(maxStep, angularError * 0.22f));
    }
    public static boolean targetInRange(double squaredDistance) { return squaredDistance <= 144; }
}
