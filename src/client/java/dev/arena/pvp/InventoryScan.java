package dev.arena.pvp;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

/** Snapshot of actual inventory; combat only selects hotbar slots. */
final class InventoryScan {
    int weaponSlot = -1, weapons, healing, blocks, shields, ranged, ammo, empty;
    String weapon = "None in hotbar", summary = "Not scanned";
    long tick;
    static boolean isWeapon(ItemStack stack) { return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES); }
    static InventoryScan read(Inventory inv, long tick) {
        InventoryScan result = new InventoryScan(); result.tick = tick;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) { if (i < 36) result.empty++; continue; }
            Item item = stack.getItem();
            if (isWeapon(stack)) {
                result.weapons += stack.getCount();
                // First usable hotbar weapon; attribute-based ranking is not yet ported.
                if (i < 9 && result.weaponSlot < 0) { result.weaponSlot = i; result.weapon = stack.getHoverName().getString(); }
            }
            if (item == Items.GOLDEN_APPLE || item == Items.ENCHANTED_GOLDEN_APPLE || item == Items.POTION || item == Items.SPLASH_POTION) result.healing += stack.getCount();
            if (item instanceof BlockItem) result.blocks += stack.getCount();
            if (item == Items.SHIELD) result.shields += stack.getCount();
            if (item == Items.BOW || item == Items.CROSSBOW) result.ranged += stack.getCount();
            if (stack.is(ItemTags.ARROWS)) result.ammo += stack.getCount();
        }
        result.summary = "Weapons " + result.weapons + " | recovery candidates " + result.healing + " | blocks " + result.blocks;
        return result;
    }
}
