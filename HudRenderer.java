
package br.henrique.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Collection;

public class HudRenderer {

    private static final int WHITE = 0xFFF2F0F7;
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL
                || !ClientState.hudEnabled) return;

        if (mc.thePlayer == null || mc.theWorld == null) return;

        FontRenderer font = mc.fontRendererObj;

        drawModule("HENRIQUE CLIENT 1.3.0",
                6, 6, new ClientState.HudStyle(6, 6));

        if (ClientState.fpsEnabled) {
            drawModule("FPS  " + Minecraft.getDebugFPS(),
                    ClientState.fpsStyle);
        }

        if (ClientState.cpsEnabled) {
            drawModule("CPS  " + ClientState.getCps(),
                    ClientState.cpsStyle);
        }

        if (ClientState.coordinatesEnabled) {
            drawModule("XYZ  " + (int)mc.thePlayer.posX + "  "
                    + (int)mc.thePlayer.posY + "  "
                    + (int)mc.thePlayer.posZ,
                    ClientState.coordinatesStyle);
        }

        if (ClientState.pingEnabled) {
            drawModule("PING  " + getPing() + " ms",
                    ClientState.pingStyle);
        }

        if (ClientState.compassEnabled) {
            drawModule("DIRECAO  " + getDirection(),
                    ClientState.compassStyle);
        }

        if (ClientState.itemCounterEnabled) {
            drawModule("ITEM  " + getHeldItemCount(),
                    ClientState.itemCounterStyle);
        }

        if (ClientState.clockEnabled) {
            drawModule("HORA  "
                    + new SimpleDateFormat("HH:mm").format(new Date()),
                    ClientState.clockStyle);
        }

        if (ClientState.armorEnabled) {
            drawModule("ARMADURA  " + getArmorStatus(),
                    ClientState.armorStyle);
        }

        if (ClientState.potionsEnabled) {
            drawModule("POCOES  " + getPotionStatus(),
                    ClientState.potionsStyle);
        }

        if (ClientState.keystrokesEnabled) {
            drawKeys(font, ClientState.keystrokesStyle);
        }
    }

    private void drawModule(String text, ClientState.HudStyle style) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(style.x, style.y, 0);
        GlStateManager.scale(style.scale, style.scale, 1);

        mc.fontRendererObj.drawString(
                text, 0, 0, applyOpacity(style.color, style.opacity), false);

        GlStateManager.popMatrix();
    }

    private void drawModule(String text, int x, int y,
                            ClientState.HudStyle style) {
        drawModule(text, style);
    }

    private int applyOpacity(int color, float opacity) {
        opacity = Math.max(0F, Math.min(1F, opacity));
        int alpha = (color >>> 24) & 255;
        alpha = (int)(alpha * opacity);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private int getPing() {
        if (mc.getNetHandler() == null || mc.thePlayer == null) return 0;

        net.minecraft.client.network.NetworkPlayerInfo info =
                mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());

        return info == null ? 0 : info.getResponseTime();
    }

    private String getDirection() {
        float yaw = mc.thePlayer.rotationYaw;
        int d = (int)Math.floor((yaw * 4.0F / 360.0F) + 0.5D) & 3;
        return new String[]{"S", "W", "N", "E"}[d];
    }

    private int getHeldItemCount() {
        ItemStack stack = mc.thePlayer.getHeldItem();
        return stack == null ? 0 : stack.stackSize;
    }

    private String getArmorStatus() {
        StringBuilder b = new StringBuilder();

        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.thePlayer.getCurrentArmor(i);

            if (b.length() > 0) b.append(" ");

            if (stack == null) b.append("--");
            else if (stack.isItemStackDamageable()) {
                b.append(Math.max(0,
                        stack.getMaxDamage() - stack.getItemDamage()));
            } else b.append("OK");
        }

        return b.toString();
    }

    private String getPotionStatus() {
        Collection effects = mc.thePlayer.getActivePotionEffects();

        if (effects == null || effects.isEmpty()) return "none";

        StringBuilder b = new StringBuilder();

        for (Object obj : effects) {
            PotionEffect effect = (PotionEffect)obj;

            if (b.length() > 0) b.append(", ");

            b.append(effect.getEffectName());
        }

        return b.toString();
    }

    private void drawKeys(FontRenderer font, ClientState.HudStyle style) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(style.x, style.y, 0);
        GlStateManager.scale(style.scale, style.scale, 1);

        int cell = 15;
        int bg = applyOpacity(0x990D0B12, style.opacity);
        int pressed = applyOpacity(0xCC7136A8, style.opacity);
        int textColor = applyOpacity(style.color, style.opacity);

        drawKey(font, cell, 0, "W",
                Keyboard.isKeyDown(Keyboard.KEY_W), bg, pressed, textColor);

        drawKey(font, 0, cell, "A",
                Keyboard.isKeyDown(Keyboard.KEY_A), bg, pressed, textColor);

        drawKey(font, cell, cell, "S",
                Keyboard.isKeyDown(Keyboard.KEY_S), bg, pressed, textColor);

        drawKey(font, cell * 2, cell, "D",
                Keyboard.isKeyDown(Keyboard.KEY_D), bg, pressed, textColor);

        drawKey(font, cell, cell * 2, "J",
                Keyboard.isKeyDown(Keyboard.KEY_SPACE), bg, pressed, textColor);

        GlStateManager.popMatrix();
    }

    private void drawKey(FontRenderer font, int x, int y, String label,
                         boolean isPressed, int bg, int pressed,
                         int textColor) {
        Gui.drawRect(x, y, x + 13, y + 13,
                isPressed ? pressed : bg);

        font.drawString(label, x + 4, y + 3, textColor, false);
    }
}
