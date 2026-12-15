
package br.henrique.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

public class GuiConfig extends GuiScreen {

    private static final int PURPLE = 0xFFB45CFF;
    private static final int WHITE = 0xFFF7F2FF;

    private int page = 0;
    private int selected = 0;

    private final String[] names = {
        "COORDENADAS", "PING", "BUSSOLA", "ITENS",
        "RELOGIO", "ARMADURA", "POCOES", "FPS", "CPS", "KEYSTROKES"
    };

    private ClientState.HudStyle getStyle() {
        switch (selected) {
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

    @Override
    public void initGui() {
        buttonList.clear();

        int w = 210;
        int x = (width - w) / 2;
        int y = height / 2 - 78;

        if (page == 0) {
            addToggle(0, x, y, "COORDENADAS", ClientState.coordinatesEnabled);
            addToggle(1, x, y + 21, "PING", ClientState.pingEnabled);
            addToggle(2, x, y + 42, "BUSSOLA", ClientState.compassEnabled);
            addToggle(3, x, y + 63, "CONTADOR DE ITENS", ClientState.itemCounterEnabled);
            addToggle(4, x, y + 84, "RELOGIO", ClientState.clockEnabled);
            addToggle(5, x, y + 105, "ARMADURA", ClientState.armorEnabled);
            addToggle(6, x, y + 126, "POCOES", ClientState.potionsEnabled);

            buttonList.add(new NeonButton(15, x, y + 150, w, 19, "ABRIR HUD EDITOR"));
            buttonList.add(new NeonButton(7, x, y + 172, w, 19, "PROXIMA PAGINA >"));

        } else if (page == 1) {
            addToggle(10, x, y, "HUD COMPLETO", ClientState.hudEnabled);
            addToggle(11, x, y + 24, "FPS", ClientState.fpsEnabled);
            addToggle(12, x, y + 48, "CPS", ClientState.cpsEnabled);
            addToggle(13, x, y + 72, "KEYSTROKES", ClientState.keystrokesEnabled);
            buttonList.add(new NeonButton(14, x, y + 105, w, 20, "< VOLTAR"));

        } else {
            int bx = width / 2 - 105;
            int by = height / 2 - 65;

            buttonList.add(new NeonButton(20, bx, by, 100, 20, "< MODULO"));
            buttonList.add(new NeonButton(21, bx + 110, by, 100, 20, "MODULO >"));

            buttonList.add(new NeonButton(22, bx, by + 25, 210, 20, "MUDAR COR"));

            buttonList.add(new NeonButton(23, bx, by + 50, 100, 20, "TAMANHO -"));
            buttonList.add(new NeonButton(24, bx + 110, by + 50, 100, 20, "TAMANHO +"));

            buttonList.add(new NeonButton(25, bx, by + 75, 100, 20, "OPACIDADE -"));
            buttonList.add(new NeonButton(26, bx + 110, by + 75, 100, 20, "OPACIDADE +"));

            buttonList.add(new NeonButton(27, bx, by + 100, 100, 20, "ESQUERDA"));
            buttonList.add(new NeonButton(28, bx + 110, by + 100, 100, 20, "DIREITA"));

            buttonList.add(new NeonButton(29, bx, by + 125, 100, 20, "SUBIR"));
            buttonList.add(new NeonButton(30, bx + 110, by + 125, 100, 20, "DESCER"));

            buttonList.add(new NeonButton(31, bx, by + 150, 100, 20, "REINICIAR"));
            buttonList.add(new NeonButton(32, bx + 110, by + 150, 100, 20, "VOLTAR"));
        }

        if (page != 2) {
            buttonList.add(new NeonButton(9, x, height / 2 + 112, w, 20, "FECHAR"));
        }
    }

    private void addToggle(int id, int x, int y, String name, boolean enabled) {
        buttonList.add(new NeonButton(id, x, y, 210, 19,
                name + "  |  " + (enabled ? "ON" : "OFF")));
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        ClientState.HudStyle s = getStyle();

        switch (b.id) {
            case 0: ClientState.coordinatesEnabled = !ClientState.coordinatesEnabled; break;
            case 1: ClientState.pingEnabled = !ClientState.pingEnabled; break;
            case 2: ClientState.compassEnabled = !ClientState.compassEnabled; break;
            case 3: ClientState.itemCounterEnabled = !ClientState.itemCounterEnabled; break;
            case 4: ClientState.clockEnabled = !ClientState.clockEnabled; break;
            case 5: ClientState.armorEnabled = !ClientState.armorEnabled; break;
            case 6: ClientState.potionsEnabled = !ClientState.potionsEnabled; break;
            case 7: page = 1; break;
            case 10: ClientState.hudEnabled = !ClientState.hudEnabled; break;
            case 11: ClientState.fpsEnabled = !ClientState.fpsEnabled; break;
            case 12: ClientState.cpsEnabled = !ClientState.cpsEnabled; break;
            case 13: ClientState.keystrokesEnabled = !ClientState.keystrokesEnabled; break;
            case 14: page = 0; break;
            case 15: page = 2; break;

            case 20: selected = (selected + names.length - 1) % names.length; break;
            case 21: selected = (selected + 1) % names.length; break;

            case 22:
                int[] colors = {
                    0xFFB56BFF, 0xFF42C8FF,
                    0xFF55FF99, 0xFFFFFFFF,
                    0xFFFF66AA, 0xFFFFD166
                };
                int next = 0;
                for (int i = 0; i < colors.length; i++) {
                    if (s.color == colors[i]) next = (i + 1) % colors.length;
                }
                s.color = colors[next];
                break;

            case 23: s.scale = Math.max(0.5F, s.scale - 0.1F); break;
            case 24: s.scale = Math.min(2.0F, s.scale + 0.1F); break;
            case 25: s.opacity = Math.max(0.1F, s.opacity - 0.1F); break;
            case 26: s.opacity = Math.min(1.0F, s.opacity + 0.1F); break;
            case 27: s.x = Math.max(0, s.x - 5); break;
            case 28: s.x = Math.min(width - 30, s.x + 5); break;
            case 29: s.y = Math.max(0, s.y - 5); break;
            case 30: s.y = Math.min(height - 15, s.y + 5); break;

            case 31:
                s.x = 6;
                s.y = 30 + selected * 14;
                s.scale = 1.0F;
                s.opacity = 1.0F;
                s.color = 0xFFB56BFF;
                break;

            case 32: page = 0; break;
            case 9: mc.displayGuiScreen(null); return;
        }

        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int left = width / 2 - 119;
        int top = height / 2 - 105;

        Gui.drawRect(left, top, left + 238, top + 235, 0xF20A0712);
        Gui.drawRect(left, top, left + 238, top + 2, PURPLE);
        Gui.drawRect(left, top + 2, left + 2, top + 235, 0xFF7130A8);
        Gui.drawRect(left + 236, top + 2, left + 238, top + 235, 0xFF7130A8);

        drawCenteredString(fontRendererObj, "HENRIQUE CLIENT", width / 2, top + 10, PURPLE);

        if (page == 2) {
            ClientState.HudStyle s = getStyle();

            drawCenteredString(fontRendererObj, "HUD EDITOR", width / 2, top + 25, WHITE);
            drawCenteredString(fontRendererObj, names[selected], width / 2, top + 43, PURPLE);

            drawCenteredString(fontRendererObj,
                    "SIZE: " + String.format("%.1f", s.scale)
                    + "  OPACITY: " + (int)(s.opacity * 100) + "%",
                    width / 2, top + 62, WHITE);

            drawCenteredString(fontRendererObj,
                    "COLOR: #" + Integer.toHexString(s.color).toUpperCase(),
                    width / 2, top + 75, WHITE);

            drawCenteredString(fontRendererObj,
                    "POSITION: X " + s.x + " / Y " + s.y,
                    width / 2, top + 88, WHITE);
        } else {
            drawCenteredString(fontRendererObj,
                    page == 0 ? "ULTIMATE PURPLE / HUD" : "ULTIMATE PURPLE / GERAL",
                    width / 2, top + 27, WHITE);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static class NeonButton extends GuiButton {
        NeonButton(int id, int x, int y, int width, int height, String text) {
            super(id, x, y, width, height, text);
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!visible) return;

            boolean hover = mouseX >= xPosition && mouseY >= yPosition
                    && mouseX < xPosition + width
                    && mouseY < yPosition + height;

            int fill = hover ? 0xFF35134D : 0xFF171020;
            int edge = hover ? 0xFFE0A5FF : 0xFF963DCE;

            Gui.drawRect(xPosition, yPosition,
                    xPosition + width, yPosition + height, edge);

            Gui.drawRect(xPosition + 1, yPosition + 1,
                    xPosition + width - 1, yPosition + height - 1, fill);

            int color = enabled ? 0xFFF7F2FF : 0xFF9990A3;

            mc.fontRendererObj.drawString(displayString,
                    xPosition + (width - mc.fontRendererObj.getStringWidth(displayString)) / 2,
                    yPosition + (height - 8) / 2, color, false);

            hovered = hover;
        }
    }
}
