package than;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

// Thanh mau/giap xep lop: moi 20 diem doi mot mau, kem so
public class ThanHud implements ClientModInitializer {
    private static final String[] HEARTS = {"", "absorbing_", "frozen_", "poisoned_", "withered_"};
    private static final int[] ARMOR_COLORS = {0xFFFFFFFF, 0xFFFFD43B, 0xFF4DE1FF};

    @Override
    public void onInitializeClient() {
        HudElementRegistry.replaceElement(VanillaHudElements.HEALTH_BAR, old -> (g, delta) -> health(g));
        HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR, old -> (g, delta) -> armor(g));
    }

    private static void icon(GuiGraphics g, String path, int x, int y, int color) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(path), x, y, 9, 9, color);
    }

    private static void number(GuiGraphics g, String text, int right, int y, int color) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, text, right - font.width(text) - 3, y + 1, color);
    }

    private static void health(GuiGraphics g) {
        Player p = Minecraft.getInstance().player;
        if (p == null) return;
        int hp = Mth.ceil(p.getHealth());
        int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 39;
        int layer = Math.max(0, (hp - 1) / 20);
        for (int i = 0; i < 10; i++) {
            int hx = x + i * 8;
            int v = hp - layer * 20 - i * 2;
            icon(g, "hud/heart/container", hx, y, -1);
            if (layer > 0) icon(g, "hud/heart/" + HEARTS[(layer - 1) % 5] + "full", hx, y, -1);
            if (v > 0) icon(g, "hud/heart/" + HEARTS[layer % 5] + (v == 1 ? "half" : "full"), hx, y, -1);
        }
        int extra = Mth.ceil(p.getAbsorptionAmount());
        String text = hp + "/" + Mth.ceil(p.getMaxHealth()) + (extra > 0 ? " +" + extra : "");
        number(g, text, x, y, 0xFFFF6B6B);
    }

    private static void armor(GuiGraphics g) {
        Player p = Minecraft.getInstance().player;
        if (p == null || p.getArmorValue() <= 0) return;
        int armor = p.getArmorValue();
        int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 49;
        int layer = Math.min(2, (armor - 1) / 20);
        for (int i = 0; i < 10; i++) {
            int ax = x + i * 8;
            int v = armor - layer * 20 - i * 2;
            if (layer > 0) icon(g, "hud/armor_full", ax, y, ARMOR_COLORS[layer - 1]);
            else icon(g, "hud/armor_empty", ax, y, -1);
            if (v > 0) icon(g, v == 1 && layer == 0 ? "hud/armor_half" : "hud/armor_full", ax, y, ARMOR_COLORS[layer]);
        }
        number(g, String.valueOf(armor), x, y, ARMOR_COLORS[layer]);
    }
}
