
package br.henrique.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.item.ItemStack;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;

public class HudRenderer {

    private final Minecraft mc = Minecraft.getMinecraft();

    private static final SimpleDateFormat CLOCK_FORMAT =
            new SimpleDateFormat("HH:mm");

    private static final String[] DIRECTIONS = {"S", "W", "N", "E"};

    private static final ClientState.HudStyle HEADER_STYLE =
            new ClientState.HudStyle(6, 6);

    private static final HudRenderer PREVIEW = new HudRenderer();

    private long lastUpdate;
    private long lastClockUpdate;

    private String fpsText = "FPS 0";
    private String cpsText = "CPS 0";
    private String coordinatesText = "XYZ 0 0 0";
    private String pingText = "PING 0 ms";
    private String compassText = "DIRECAO N";
    private String itemText = "ITEM 0";
    private String clockText = "HORA 00:00";
    private String armorText = "ARMADURA --";
    private String potionText = "POCOES none";

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!ClientState.hudEnabled) return;
        if (mc.currentScreen instanceof GuiConfig) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;

        update();

        drawModule("HENRIQUE CLIENT 1.4.0", HEADER_STYLE, false);

        if (ClientState.fpsEnabled)
            drawModule(fpsText, ClientState.fpsStyle, false);
        if (ClientState.cpsEnabled)
            drawModule(cpsText, ClientState.cpsStyle, false);
        if (ClientState.coordinatesEnabled)
            drawModule(coordinatesText, ClientState.coordinatesStyle, false);
        if (ClientState.pingEnabled)
            drawModule(pingText, ClientState.pingStyle, false);
        if (ClientState.compassEnabled)
            drawModule(compassText, ClientState.compassStyle, false);
        if (ClientState.itemCounterEnabled)
            drawModule(itemText, ClientState.itemCounterStyle, false);
        if (ClientState.clockEnabled)
            drawModule(clockText, ClientState.clockStyle, false);
        if (ClientState.armorEnabled)
            drawModule(armorText, ClientState.armorStyle, false);
        if (ClientState.potionsEnabled)
            drawModule(potionText, ClientState.potionsStyle, false);
        if (ClientState.keystrokesEnabled)
            drawKeys(mc.fontRendererObj, ClientState.keystrokesStyle, false);
    }

    private void update() {
        long now = System.currentTimeMillis();
        if (now - lastUpdate < 250L) return;

        lastUpdate = now;

        fpsText = "FPS  " + Minecraft.getDebugFPS();
        cpsText = "CPS  " + ClientState.getCps();

        coordinatesText = "XYZ  "
                + (int) mc.thePlayer.posX + "  "
                + (int) mc.thePlayer.posY + "  "
                + (int) mc.thePlayer.posZ;

        pingText = "PING  " + getPing() + " ms";
        compassText = "DIRECAO  " + getDirection();

        ItemStack held = mc.thePlayer.getHeldItem();
        itemText = "ITEM  " + (held == null ? 0 : held.stackSize);

        armorText = "ARMADURA  " + getArmorStatus();
        potionText = "POCOES  " + getPotionStatus();

        if (now - lastClockUpdate >= 1000L) {
            clockText = "HORA  " + CLOCK_FORMAT.format(new Date(now));
            lastClockUpdate = now;
        }
    }

    public static void drawEditorPreview(int selected) {
        if (PREVIEW.mc.thePlayer == null || PREVIEW.mc.theWorld == null) return;

        PREVIEW.update();

        PREVIEW.preview(0, PREVIEW.coordinatesText,
                ClientState.coordinatesStyle, ClientState.coordinatesEnabled, selected);
        PREVIEW.preview(1, PREVIEW.pingText,
                ClientState.pingStyle, ClientState.pingEnabled, selected);
        PREVIEW.preview(2, PREVIEW.compassText,
                ClientState.compassStyle, ClientState.compassEnabled, selected);
        PREVIEW.preview(3, PREVIEW.itemText,
                ClientState.itemCounterStyle, ClientState.itemCounterEnabled, selected);
        PREVIEW.preview(4, PREVIEW.clockText,
                ClientState.clockStyle, ClientState.clockEnabled, selected);
        PREVIEW.preview(5, PREVIEW.armorText,
                ClientState.armorStyle, ClientState.armorEnabled, selected);
        PREVIEW.preview(6, PREVIEW.potionText,
                ClientState.potionsStyle, ClientState.potionsEnabled, selected);
        PREVIEW.preview(7, PREVIEW.fpsText,
                ClientState.fpsStyle, ClientState.fpsEnabled, selected);
        PREVIEW.preview(8, PREVIEW.cpsText,
                ClientState.cpsStyle, ClientState.cpsEnabled, selected);

        if (ClientState.keystrokesEnabled || selected == 9) {
            PREVIEW.drawKeys(PREVIEW.mc.fontRendererObj,
                    ClientState.keystrokesStyle, selected == 9);
        }
    }

    private void preview(int id, String text, ClientState.HudStyle style,
                         boolean enabled, int selected) {
        if (enabled || selected == id) {
            drawModule(text, style, selected == id);
        }
    }

    public static int getModuleWidth(int id) {
        ClientState.HudStyle style = getStyle(id);
        if (id == 9) return (int) Math.ceil(45 * style.scale);

        String text = PREVIEW.getText(id);
        return (int) Math.ceil(
                PREVIEW.mc.fontRendererObj.getStringWidth(text) * style.scale);
    }

    public static int getModuleHeight(int id) {
        ClientState.HudStyle style = getStyle(id);
        if (id == 9) return (int) Math.ceil(45 * style.scale);

        return (int) Math.ceil(
                PREVIEW.mc.fontRendererObj.FONT_HEIGHT * style.scale);
    }

    private String getText(int id) {
        switch (id) {
            case 0: return coordinatesText;
            case 1: return pingText;
            case 2: return compassText;
            case 3: return itemText;
            case 4: return clockText;
            case 5: return armorText;
            case 6: return potionText;
            case 7: return fpsText;
            case 8: return cpsText;
            default: return "";
        }
    }

    private static ClientState.HudStyle getStyle(int id) {
        switch (id) {
            case 0: return ClientState.coordinatesStyle;
            case 1: return ClientState.pingStyle;
            case 2: return ClientState.compassStyle;
            case 3: return ClientState.itemCounterStyle;
            case 4: return ClientState.clockStyle;
            case 5: return ClientState.armorStyle;
            case 6: return ClientState.potionsStyle;
            case 7: return ClientState.fpsStyle;
            case 8: return ClientState.cpsStyle;
            default: return ClientState.keystrokesStyle;
        }
    }

    private void drawModule(String text, ClientState.HudStyle style,
                            boolean highlight) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(style.x, style.y, 0);
        GlStateManager.scale(style.scale, style.scale, 1);

        int textWidth = mc.fontRendererObj.getStringWidth(text);

        if (highlight) {
            Gui.drawRect(-3, -3, textWidth + 3, 11,
                    applyOpacity(0xAA7130A8, style.opacity));
        }

        mc.fontRendererObj.drawString(text, 0, 0,
                applyOpacity(style.color, style.opacity), false);

        GlStateManager.popMatrix();
    }

    private int applyOpacity(int color, float opacity) {
        opacity = Math.max(0F, Math.min(1F, opacity));
        int alpha = (color >>> 24) & 255;
        alpha = (int) (alpha * opacity);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private int getPing() {
        if (mc.getNetHandler() == null) return 0;

        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(
                mc.thePlayer.getUniqueID());

        return info == null ? 0 : info.getResponseTime();
    }

    private String getDirection() {
        int direction = (int) Math.floor(
                (mc.thePlayer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        return DIRECTIONS[direction];
    }

    private String getArmorStatus() {
        StringBuilder result = new StringBuilder();

        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.thePlayer.getCurrentArmor(i);
            if (result.length() > 0) result.append(" ");

            if (stack == null) result.append("--");
            else if (stack.isItemStackDamageable()) {
                result.append(Math.max(0,
                        stack.getMaxDamage() - stack.getItemDamage()));
            } else result.append("OK");
        }

        return result.toString();
    }

    private String getPotionStatus() {
        Collection<PotionEffect> effects =
                mc.thePlayer.getActivePotionEffects();

        if (effects == null || effects.isEmpty()) return "none";

        StringBuilder result = new StringBuilder();

        for (PotionEffect effect : effects) {
            if (result.length() > 0) result.append(", ");
            result.append(effect.getEffectName());
        }

        return result.toString();
    }

    private void drawKeys(FontRenderer font, ClientState.HudStyle style,
                          boolean highlight) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(style.x, style.y, 0);
        GlStateManager.scale(style.scale, style.scale, 1);

        int cell = 15;

        if (highlight) {
            Gui.drawRect(-3, -3, cell * 3 + 3, cell * 3 + 3,
                    applyOpacity(0xAA7130A8, style.opacity));
        }

        int bg = applyOpacity(0x990D0B12, style.opacity);
        int pressed = applyOpacity(0xCC7136A8, style.opacity);
        int textColor = applyOpacity(style.color, style.opacity);

        drawKey(font, cell, 0, "W", Keyboard.isKeyDown(Keyboard.KEY_W),
                bg, pressed, textColor);
        drawKey(font, 0, cell, "A", Keyboard.isKeyDown(Keyboard.KEY_A),
                bg, pressed, textColor);
        drawKey(font, cell, cell, "S", Keyboard.isKeyDown(Keyboard.KEY_S),
                bg, pressed, textColor);
        drawKey(font, cell * 2, cell, "D", Keyboard.isKeyDown(Keyboard.KEY_D),
                bg, pressed, textColor);
        drawKey(font, cell, cell * 2, "SP",
                Keyboard.isKeyDown(Keyboard.KEY_SPACE),
                bg, pressed, textColor);

        GlStateManager.popMatrix();
    }

    private void drawKey(FontRenderer font, int x, int y, String label,
                         boolean down, int bg, int pressed, int textColor) {
        Gui.drawRect(x, y, x + 13, y + 13, down ? pressed : bg);
        font.drawString(label, x + (label.length() == 1 ? 4 : 2),
                y + 3, textColor, false);
    }
}
