package dev.arena.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;

/** Deliberately conservative client-side melee loop, not a pathfinder. */
final class CombatController {
    boolean active, forward;
    String action = "Stopped", targetName = "None", reason = "Press Start in a world";
    InventoryScan inventory = new InventoryScan();
    private Object world, playerIdentity;
    private Player target;
    private long ticks;

    void start(Minecraft c) {
        if (c.player == null || c.level == null || c.gameMode == null || !c.player.isAlive() || c.player.isSpectator()) {
            stop(c, "Cannot start: enter a world as a living non-spectator player"); return;
        }
        world = c.level; playerIdentity = c.player; target = null; ticks = 0;
        inventory = InventoryScan.read(c.player.getInventory(), ticks);
        active = true; action = "Starting"; reason = "Inventory scanned; seeking visible players";
    }
    void stop(Minecraft c, String why) {
        active = false; release(c); target = null; targetName = "None";
        world = null; playerIdentity = null; action = "Stopped"; reason = why;
    }
    void release(Minecraft c) {
        if (forward) c.options.keyUp.setDown(false);
        forward = false;
    }
    void rescan(Minecraft c) {
        if (c.player != null && c.level != null) { inventory = InventoryScan.read(c.player.getInventory(), ticks); reason = "Inventory scanned"; }
        else reason = "Scan unavailable: not in a world";
    }
    void tick(Minecraft c) {
        if (!active) return;
        if (c.player == null || c.level == null || c.gameMode == null || c.level != world || c.player != playerIdentity || !c.player.isAlive() || c.player.isSpectator()) {
            stop(c, "Stopped: world or player changed, died, or became unavailable"); return;
        }
        if (c.gui.screen() != null) { release(c); action = "Paused"; reason = "Screen open"; return; }
        LocalPlayer p = c.player;
        if (++ticks % 20 == 0) inventory = InventoryScan.read(p.getInventory(), ticks);
        if (inventory.weaponSlot >= 0 && !(InventoryScan.isWeapon(p.getInventory().getItem(inventory.weaponSlot)))) inventory = InventoryScan.read(p.getInventory(), ticks);
        if (inventory.weaponSlot < 0) { release(c); action = "Waiting"; reason = "Put a sword or axe in the hotbar"; return; }
        if (!valid(p, target)) {
            target = c.level.players().stream().filter(t -> valid(p, t)).min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        }
        if (target == null) { release(c); targetName = "None"; action = "Observing"; reason = "No visible player within 12 blocks"; return; }
        targetName = target.getName().getString();
        if (p.getInventory().getSelectedSlot() != inventory.weaponSlot) p.getInventory().setSelectedSlot(inventory.weaponSlot);
        Vec3 delta = target.getEyePosition().subtract(p.getEyePosition());
        float yaw = (float)(Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90);
        float pitch = (float)-Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
        p.setYRot(p.getYRot() + CombatRules.aimStep(Mth.wrapDegrees(yaw - p.getYRot()), 6f));
        p.setXRot(p.getXRot() + CombatRules.aimStep(pitch - p.getXRot(), 4f));
        double distance = p.distanceTo(target);
        if (CombatRules.shouldApproach(distance)) {
            if (Math.abs(Mth.wrapDegrees(yaw - p.getYRot())) < 25 && safeAhead(c, p)) {
                c.options.keyUp.setDown(true); forward = true; action = "Approaching"; reason = "Target outside melee range";
            } else { release(c); action = "Waiting"; reason = "Turning or unsafe terrain ahead"; }
            return;
        }
        release(c);
        if (!CombatRules.cooldownReady(p.getAttackStrengthScale(0.5f))) { action = "Waiting"; reason = "Attack cooldown"; return; }
        if (!(c.hitResult instanceof EntityHitResult hit) || hit.getEntity() != target) { action = "Aiming"; reason = "Waiting for crosshair to reach target"; return; }
        c.gameMode.attack(p, target);
        p.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        action = "Attack attempted"; reason = "Server determines whether the hit succeeds";
    }
    private boolean valid(LocalPlayer p, Player t) {
        return t != null && t != p && t.isAlive() && !t.isSpectator() && !t.isCreative() && !t.isRemoved() && !p.isAlliedTo(t) && CombatRules.targetInRange(p.distanceToSqr(t)) && p.hasLineOfSight(t);
    }
    private boolean safeAhead(Minecraft c, LocalPlayer p) {
        Vec3 direction = p.getLookAngle().multiply(1, 0, 1).normalize();
        BlockPos ahead = BlockPos.containing(p.position().add(direction.scale(0.8)));
        // Reject liquids, holes, and occupied feet/head positions. This is not a complete hazard detector.
        return c.level.getBlockState(ahead).isAir() && c.level.getBlockState(ahead.above()).isAir()
            && c.level.getBlockState(ahead.below()).isSolidRender()
            && c.level.getFluidState(ahead).isEmpty() && c.level.getFluidState(ahead.below()).isEmpty();
    }
}
