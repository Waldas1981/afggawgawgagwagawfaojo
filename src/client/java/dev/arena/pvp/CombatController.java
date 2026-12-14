package dev.arena.pvp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.Comparator;

/** Deliberately conservative client-side melee loop, not a pathfinder. */
final class CombatController {
    boolean active, forward;
    String action = "Stopped", targetName = "None", reason = "Press Start in a world";
    InventoryScan inventory = new InventoryScan();
    private Object world, playerIdentity;
    private PlayerEntity target;
    private long ticks;

    void start(MinecraftClient c) {
        if (c.player == null || c.world == null || c.interactionManager == null || !c.player.isAlive() || c.player.isSpectator()) {
            stop(c, "Cannot start: enter a world as a living non-spectator player"); return;
        }
        world = c.world; playerIdentity = c.player; target = null; ticks = 0;
        inventory = InventoryScan.read(c.player.getInventory(), ticks);
        active = true; action = "Starting"; reason = "Inventory scanned; seeking visible players";
    }
    void stop(MinecraftClient c, String why) {
        active = false; release(c); target = null; targetName = "None";
        world = null; playerIdentity = null; action = "Stopped"; reason = why;
    }
    void release(MinecraftClient c) {
        if (forward) c.options.forwardKey.setPressed(false);
        forward = false;
    }
    void rescan(MinecraftClient c) {
        if (c.player != null && c.world != null) { inventory = InventoryScan.read(c.player.getInventory(), ticks); reason = "Inventory scanned"; }
        else reason = "Scan unavailable: not in a world";
    }
    void tick(MinecraftClient c) {
        if (!active) return;
        if (c.player == null || c.world == null || c.interactionManager == null || c.world != world || c.player != playerIdentity || !c.player.isAlive() || c.player.isSpectator()) {
            stop(c, "Stopped: world or player changed, died, or became unavailable"); return;
        }
        if (c.currentScreen != null) { release(c); action = "Paused"; reason = "Screen open"; return; }
        ClientPlayerEntity p = c.player;
        if (++ticks % 20 == 0) inventory = InventoryScan.read(p.getInventory(), ticks);
        if (inventory.weaponSlot >= 0 && !(p.getInventory().getStack(inventory.weaponSlot).getItem() instanceof net.minecraft.item.SwordItem) && !(p.getInventory().getStack(inventory.weaponSlot).getItem() instanceof net.minecraft.item.AxeItem)) inventory = InventoryScan.read(p.getInventory(), ticks);
        if (inventory.weaponSlot < 0) { release(c); action = "Waiting"; reason = "Put a sword or axe in the hotbar"; return; }
        if (!valid(p, target)) {
            target = c.world.getPlayers().stream().filter(t -> valid(p, t)).min(Comparator.comparingDouble(p::squaredDistanceTo)).orElse(null);
        }
        if (target == null) { release(c); targetName = "None"; action = "Observing"; reason = "No visible player within 12 blocks"; return; }
        targetName = target.getName().getString();
        if (p.getInventory().selectedSlot != inventory.weaponSlot) p.getInventory().selectedSlot = inventory.weaponSlot;
        Vec3d delta = target.getEyePos().subtract(p.getEyePos());
        float yaw = (float)(Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90);
        float pitch = (float)-Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
        p.setYaw(p.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - p.getYaw()), -12f, 12f));
        p.setPitch(p.getPitch() + MathHelper.clamp(pitch - p.getPitch(), -8f, 8f));
        double distance = p.distanceTo(target);
        if (CombatRules.shouldApproach(distance)) {
            if (Math.abs(MathHelper.wrapDegrees(yaw - p.getYaw())) < 25 && safeAhead(c, p)) {
                c.options.forwardKey.setPressed(true); forward = true; action = "Approaching"; reason = "Target outside melee range";
            } else { release(c); action = "Waiting"; reason = "Turning or unsafe terrain ahead"; }
            return;
        }
        release(c);
        if (!CombatRules.cooldownReady(p.getAttackCooldownProgress(0.5f))) { action = "Waiting"; reason = "Attack cooldown"; return; }
        if (!(c.crosshairTarget instanceof EntityHitResult hit) || hit.getEntity() != target) { action = "Aiming"; reason = "Waiting for crosshair to reach target"; return; }
        c.interactionManager.attackEntity(p, target);
        p.swingHand(Hand.MAIN_HAND);
        action = "Attack attempted"; reason = "Server determines whether the hit succeeds";
    }
    private boolean valid(ClientPlayerEntity p, PlayerEntity t) {
        return t != null && t != p && t.isAlive() && !t.isSpectator() && !t.isCreative() && !t.isRemoved() && !p.isTeammate(t) && CombatRules.targetInRange(p.squaredDistanceTo(t)) && p.canSee(t);
    }
    private boolean safeAhead(MinecraftClient c, ClientPlayerEntity p) {
        Vec3d direction = p.getRotationVec(1).multiply(1, 0, 1).normalize();
        BlockPos ahead = BlockPos.ofFloored(p.getPos().add(direction.multiply(0.8)));
        // Reject liquids, holes, and occupied feet/head positions. This is not a complete hazard detector.
        return c.world.getBlockState(ahead).isAir() && c.world.getBlockState(ahead.up()).isAir()
            && c.world.getBlockState(ahead.down()).isSolidBlock(c.world, ahead.down())
            && c.world.getFluidState(ahead).isEmpty() && c.world.getFluidState(ahead.down()).isEmpty();
    }
}
