package dev.arena.pvp;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.*;

/** Snapshot of actual inventory; combat only selects hotbar slots. */
final class InventoryScan {
    int weaponSlot = -1, weapons, healing, blocks, shields, ranged, ammo, empty;
    String weapon = "None in hotbar", summary = "Not scanned";
    long tick;

    static InventoryScan read(PlayerInventory inv, long tick) {
        InventoryScan result = new InventoryScan();
        result.tick = tick;
        float best = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) { if (i < 36) result.empty++; continue; }
            Item item = stack.getItem();
            if (item instanceof SwordItem || item instanceof AxeItem) {
                result.weapons += stack.getCount();
                float score = item instanceof SwordItem s ? s.getAttackDamage() : ((AxeItem)item).getAttackDamage();
                if (i < 9 && score > best) { best = score; result.weaponSlot = i; result.weapon = stack.getName().getString(); }
            }
            if (item == Items.GOLDEN_APPLE || item == Items.ENCHANTED_GOLDEN_APPLE || item == Items.POTION || item == Items.SPLASH_POTION) result.healing += stack.getCount();
            if (item instanceof BlockItem) result.blocks += stack.getCount();
            if (item == Items.SHIELD) result.shields += stack.getCount();
            if (item instanceof BowItem || item instanceof CrossbowItem) result.ranged += stack.getCount();
            if (item instanceof ArrowItem) result.ammo += stack.getCount();
        }
        result.summary = "Weapons " + result.weapons + " | recovery candidates " + result.healing + " | blocks " + result.blocks;
        return result;
    }
}
