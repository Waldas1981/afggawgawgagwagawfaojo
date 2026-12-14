package dev.arena.pvp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** All displayed controls perform their labelled action; opening a screen pauses the loop. */
final class Dashboard extends Screen {
    private final CombatController ai;
    private int left, top, panelWidth;
    Dashboard(CombatController ai) { super(Component.literal("Auto PvP")); this.ai = ai; }

    @Override protected void init() {
        panelWidth = Math.min(360, width - 20);
        left = (width - panelWidth) / 2; top = Math.max(8, (height - 230) / 2);
        int buttonWidth = (panelWidth - 30) / 2;
        addRenderableWidget(Button.builder(Component.literal("Start AI"), b -> {
            ai.start(minecraft);
            if (ai.active) minecraft.gui.setScreen(null);
        }).bounds(left + 10, top + 166, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Stop AI"), b -> ai.stop(minecraft, "Stopped from dashboard"))
            .bounds(left + 20 + buttonWidth, top + 166, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Rescan inventory"), b -> ai.rescan(minecraft))
            .bounds(left + 10, top + 190, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Emergency stop"), b -> ai.stop(minecraft, "Emergency stop"))
            .bounds(left + 20 + buttonWidth, top + 190, buttonWidth, 20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
        super.extractRenderState(ctx, mouseX, mouseY, delta);
        ctx.fill(left, top, left + panelWidth, top + 220, 0xEE101927);
        ctx.fill(left, top, left + panelWidth, top + 2, 0xFF5BE1BE);
        ctx.text(font, "AUTO PVP  /  EXPERIMENTAL", left + 10, top + 12, 0xFF72E5C4);
        line(ctx, "STATUS", ai.active ? "ACTIVE (paused in menu)" : "STOPPED", 32);
        line(ctx, "ACTION", ai.action, 46);
        line(ctx, "TARGET", ai.targetName, 60);
        line(ctx, "WEAPON", ai.inventory.weapon, 74);
        line(ctx, "INVENTORY", ai.inventory.summary, 88);
        line(ctx, "DETAIL", "Shields " + ai.inventory.shields + " | ranged " + ai.inventory.ranged + " | ammo " + ai.inventory.ammo, 102);
        line(ctx, "SCAN", ai.inventory.tick == 0 && ai.inventory.summary.equals("Not scanned") ? "Not scanned" : "Last scan tick " + ai.inventory.tick, 116);
        line(ctx, "WHY", ai.reason, 130);
        ctx.text(font, "[ menu   |   \\ emergency stop   |   Esc close", left + 10, top + 148, 0xFF9FAFC1);
    }
    private void line(GuiGraphicsExtractor ctx, String label, String value, int y) {
        String text = label + "  " + value;
        ctx.text(font, font.plainSubstrByWidth(text, panelWidth - 20), left + 10, top + y, 0xFFE2E9F2);
    }
    @Override public boolean isPauseScreen() { return false; }
}
