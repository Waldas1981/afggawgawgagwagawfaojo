package dev.arena.pvp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** All displayed controls perform their labelled action; opening a screen pauses the loop. */
final class Dashboard extends Screen {
    private final CombatController ai;
    private int left, top, panelWidth;
    Dashboard(CombatController ai) { super(Text.literal("Auto PvP")); this.ai = ai; }

    @Override protected void init() {
        panelWidth = Math.min(360, width - 20);
        left = (width - panelWidth) / 2; top = Math.max(8, (height - 230) / 2);
        int buttonWidth = (panelWidth - 30) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Start AI"), b -> {
            ai.start(client);
            if (ai.active) client.setScreen(null);
        }).dimensions(left + 10, top + 166, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop AI"), b -> ai.stop(client, "Stopped from dashboard"))
            .dimensions(left + 20 + buttonWidth, top + 166, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Rescan inventory"), b -> ai.rescan(client))
            .dimensions(left + 10, top + 190, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Emergency stop"), b -> ai.stop(client, "Emergency stop"))
            .dimensions(left + 20 + buttonWidth, top + 190, buttonWidth, 20).build());
    }
    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        ctx.fill(left, top, left + panelWidth, top + 220, 0xEE101927);
        ctx.fill(left, top, left + panelWidth, top + 2, 0xFF5BE1BE);
        ctx.drawTextWithShadow(textRenderer, "AUTO PVP  /  EXPERIMENTAL", left + 10, top + 12, 0xFF72E5C4);
        line(ctx, "STATUS", ai.active ? "ACTIVE (paused in menu)" : "STOPPED", 32);
        line(ctx, "ACTION", ai.action, 46);
        line(ctx, "TARGET", ai.targetName, 60);
        line(ctx, "WEAPON", ai.inventory.weapon, 74);
        line(ctx, "INVENTORY", ai.inventory.summary, 88);
        line(ctx, "DETAIL", "Shields " + ai.inventory.shields + " | ranged " + ai.inventory.ranged + " | ammo " + ai.inventory.ammo, 102);
        line(ctx, "SCAN", ai.inventory.tick == 0 && ai.inventory.summary.equals("Not scanned") ? "Not scanned" : "Last scan tick " + ai.inventory.tick, 116);
        line(ctx, "WHY", ai.reason, 130);
        ctx.drawTextWithShadow(textRenderer, "[ menu   |   \\ emergency stop   |   Esc close", left + 10, top + 148, 0xFF9FAFC1);
        super.render(ctx, mouseX, mouseY, delta);
    }
    private void line(DrawContext ctx, String label, String value, int y) {
        String text = label + "  " + value;
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(text, panelWidth - 20), left + 10, top + y, 0xFFE2E9F2);
    }
    @Override public boolean shouldPause() { return false; }
}
