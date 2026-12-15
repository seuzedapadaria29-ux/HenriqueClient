
package br.henrique.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class GuiConfig extends GuiScreen {

    private static final int PURPLE = 0xFFB45CFF;
    private static final int WHITE = 0xFFF7F2FF;
    private static final int PANEL = 0xF20D0A14;
    private static final int BUTTON = 0xFF21172D;

    private int page = 0;
    private int selected = 0;

    private boolean dragging = false;
    private int dragOffsetX;
    private int dragOffsetY;

    private final String[] names = {
        "COORDENADAS", "PING", "BUSSOLA", "ITENS",
        "RELOGIO", "ARMADURA", "POCOES",
        "FPS", "CPS", "KEYSTROKES"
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

    private boolean isEnabled(int id) {
        switch (id) {
            case 0: return ClientState.coordinatesEnabled;
            case 1: return ClientState.pingEnabled;
            case 2: return ClientState.compassEnabled;
            case 3: return ClientState.itemCounterEnabled;
            case 4: return ClientState.clockEnabled;
            case 5: return ClientState.armorEnabled;
            case 6: return ClientState.potionsEnabled;
            case 7: return ClientState.fpsEnabled;
            case 8: return ClientState.cpsEnabled;
            default: return ClientState.keystrokesEnabled;
        }
    }

    private void toggle(int id) {
        switch (id) {
            case 0: ClientState.coordinatesEnabled = !ClientState.coordinatesEnabled; break;
            case 1: ClientState.pingEnabled = !ClientState.pingEnabled; break;
            case 2: ClientState.compassEnabled = !ClientState.compassEnabled; break;
            case 3: ClientState.itemCounterEnabled = !ClientState.itemCounterEnabled; break;
            case 4: ClientState.clockEnabled = !ClientState.clockEnabled; break;
            case 5: ClientState.armorEnabled = !ClientState.armorEnabled; break;
            case 6: ClientState.potionsEnabled = !ClientState.potionsEnabled; break;
            case 7: ClientState.fpsEnabled = !ClientState.fpsEnabled; break;
            case 8: ClientState.cpsEnabled = !ClientState.cpsEnabled; break;
            case 9: ClientState.keystrokesEnabled = !ClientState.keystrokesEnabled; break;
        }
    }

    @Override
    public void initGui() {
        buttonList.clear();

        int sx = 12;
        int sy = 35;

        addButton(100, sx, sy, 105, 22, "DASHBOARD");
        addButton(101, sx, sy + 27, 105, 22, "MODULOS");
        addButton(102, sx, sy + 54, 105, 22, "HUD EDITOR");
        addButton(103, sx, sy + 81, 105, 22, "PERFORMANCE");

        int x = 132;
        int y = 42;

        if (page == 1) {
            for (int i = 0; i < names.length; i++) {
                int col = i % 2;
                int row = i / 2;

                addButton(i, x + col * 145, y + row * 32,
                        137, 25, names[i] + "  "
                        + (isEnabled(i) ? "ON" : "OFF"));
            }
        }

        if (page == 2) {
            addButton(20, x, y + 5, 125, 22, "< ANTERIOR");
            addButton(21, x + 135, y + 5, 125, 22, "PROXIMO >");
            addButton(22, x, y + 34, 260, 22, "MUDAR COR");
            addButton(23, x, y + 63, 125, 22, "TAMANHO -");
            addButton(24, x + 135, y + 63, 125, 22, "TAMANHO +");
            addButton(25, x, y + 92, 125, 22, "OPACIDADE -");
            addButton(26, x + 135, y + 92, 125, 22, "OPACIDADE +");
            addButton(27, x, y + 121, 125, 22, "REINICIAR");
            addButton(28, x + 135, y + 121, 125, 22, "VOLTAR");
        }

        if (page == 0 || page == 3) {
            addButton(29, x, y + 145, 260, 22, "FECHAR MENU");
        }
    }

    private void addButton(int id, int x, int y,
                           int width, int height, String text) {
        buttonList.add(new NeonButton(
                id, x, y, width, height, text));
    }

    @Override
    protected void actionPerformed(GuiButton button)
            throws IOException {

        int id = button.id;

        if (id >= 100 && id <= 103) {
            page = id - 100;
            dragging = false;
            initGui();
            return;
        }

        if (page == 1 && id >= 0 && id <= 9) {
            toggle(id);
            ClientState.save();
            initGui();
            return;
        }

        ClientState.HudStyle s = getStyle();

        switch (id) {
            case 20:
                selected = (selected + 9) % 10;
                break;
            case 21:
                selected = (selected + 1) % 10;
                break;
            case 22:
                int[] colors = {
                    0xFFB56BFF, 0xFF42C8FF,
                    0xFF55FF99, 0xFFFFFFFF,
                    0xFFFF66AA, 0xFFFFD166
                };

                int next = 0;
                for (int i = 0; i < colors.length; i++) {
                    if (s.color == colors[i]) {
                        next = (i + 1) % colors.length;
                        break;
                    }
                }
                s.color = colors[next];
                break;
            case 23:
                s.scale = Math.max(0.5F, s.scale - 0.1F);
                break;
            case 24:
                s.scale = Math.min(2.0F, s.scale + 0.1F);
                break;
            case 25:
                s.opacity = Math.max(0.1F, s.opacity - 0.1F);
                break;
            case 26:
                s.opacity = Math.min(1.0F, s.opacity + 0.1F);
                break;
            case 27:
                s.x = 6;
                s.y = 30 + selected * 14;
                s.scale = 1.0F;
                s.opacity = 1.0F;
                s.color = PURPLE;
                break;
            case 28:
                page = 0;
                break;
            case 29:
                ClientState.save();
                mc.displayGuiScreen(null);
                return;
        }

        ClientState.save();
        initGui();
    }

    private boolean overButton(int mouseX, int mouseY) {
        for (GuiButton button : buttonList) {
            if (button.visible && button.enabled
                    && mouseX >= button.xPosition
                    && mouseX < button.xPosition + button.width
                    && mouseY >= button.yPosition
                    && mouseY < button.yPosition + button.height) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY,
                                int mouseButton) throws IOException {

        if (page == 2 && mouseButton == 0
                && !overButton(mouseX, mouseY)) {

            ClientState.HudStyle s = getStyle();

            int moduleWidth = HudRenderer.getModuleWidth(selected);
            int moduleHeight = HudRenderer.getModuleHeight(selected);

            if (mouseX >= s.x && mouseX <= s.x + moduleWidth
                    && mouseY >= s.y && mouseY <= s.y + moduleHeight) {

                dragging = true;
                dragOffsetX = mouseX - s.x;
                dragOffsetY = mouseY - s.y;
                return;
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY,
                                  int button, long time) {

        if (dragging && page == 2) {
            ClientState.HudStyle s = getStyle();

            int moduleWidth = HudRenderer.getModuleWidth(selected);
            int moduleHeight = HudRenderer.getModuleHeight(selected);

            s.x = Math.max(0, Math.min(width - moduleWidth,
                    mouseX - dragOffsetX));

            s.y = Math.max(0, Math.min(height - moduleHeight,
                    mouseY - dragOffsetY));
        }

        super.mouseClickMove(mouseX, mouseY, button, time);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        boolean wasDragging = dragging;
        dragging = false;

        if (wasDragging) {
            ClientState.save();
        }

        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void onGuiClosed() {
        ClientState.save();
        super.onGuiClosed();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY,
                           float partialTicks) {

        drawDefaultBackground();

        int left = 5;
        int top = 8;
        int right = width - 5;
        int bottom = height - 8;

        Gui.drawRect(left, top, right, bottom, PANEL);
        Gui.drawRect(left, top, right, top + 2, PURPLE);
        Gui.drawRect(5, 8, 122, bottom, 0xFF130E1B);
        Gui.drawRect(121, 8, 123, bottom, 0xFF7130A8);

        drawString(fontRendererObj, "HENRIQUE", 17, 17, PURPLE);
        drawString(fontRendererObj, "CLIENT 1.4.0", 17, 27, WHITE);

        drawCenteredString(fontRendererObj,
                getPageName(), width / 2 + 65, 17, WHITE);

        if (page == 0) {
            drawDashboard();
        } else if (page == 1) {
            drawCenteredString(fontRendererObj,
                    "ATIVE OU DESATIVE SEUS MODULOS",
                    width / 2 + 65, 30, PURPLE);
        } else if (page == 2) {
            drawEditor();
        } else if (page == 3) {
            drawPerformance();
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        if (page == 2) {
            HudRenderer.drawEditorPreview(selected);
        }
    }

    private String getPageName() {
        switch (page) {
            case 0: return "DASHBOARD";
            case 1: return "MODULOS";
            case 2: return "HUD EDITOR";
            default: return "PERFORMANCE";
        }
    }

    private void drawDashboard() {
        int x = 140;
        int y = 48;

        drawString(fontRendererObj, "BEM-VINDO AO HENRIQUE CLIENT", x, y, PURPLE);
        drawString(fontRendererObj, "Minecraft Java 1.8.9", x, y + 22, WHITE);
        drawString(fontRendererObj, "Interface PvP personalizada", x, y + 38, WHITE);
        drawString(fontRendererObj, "Tema: Neon Purple", x, y + 54, WHITE);
        drawString(fontRendererObj, "Status: ATIVO", x, y + 70, 0xFF55FF99);
        drawString(fontRendererObj,
                "Use as categorias ao lado para configurar.",
                x, y + 100, 0xFFB9A9C9);
    }

    private void drawEditor() {
        ClientState.HudStyle s = getStyle();

        drawString(fontRendererObj,
                "MODULO: " + names[selected], 135, 42, PURPLE);

        drawString(fontRendererObj,
                "TAMANHO: " + String.format("%.1f", s.scale),
                135, 170, WHITE);

        drawString(fontRendererObj,
                "OPACIDADE: " + (int)(s.opacity * 100) + "%",
                135, 181, WHITE);

        drawString(fontRendererObj,
                "POSICAO: X " + s.x + " / Y " + s.y,
                135, 192, WHITE);

        drawString(fontRendererObj,
                "Arraste o modulo na tela para reposicionar.",
                135, 215, 0xFFB9A9C9);
    }

    private void drawPerformance() {
        int x = 140;
        int y = 48;

        drawString(fontRendererObj, "PERFORMANCE", x, y, PURPLE);
        drawString(fontRendererObj,
                "Otimizações da HenriqueClient:",
                x, y + 22, WHITE);
        drawString(fontRendererObj,
                "- Atualização controlada do HUD",
                x, y + 42, WHITE);
        drawString(fontRendererObj,
                "- Reutilização de dados",
                x, y + 57, WHITE);
        drawString(fontRendererObj,
                "- Menos cálculos repetidos",
                x, y + 72, WHITE);
        drawString(fontRendererObj,
                "O desempenho final depende também",
                x, y + 102, 0xFFB9A9C9);
        drawString(fontRendererObj,
                "do aparelho e das configurações.",
                x, y + 115, 0xFFB9A9C9);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static class NeonButton extends GuiButton {

        NeonButton(int id, int x, int y, int width,
                   int height, String text) {
            super(id, x, y, width, height, text);
        }

        @Override
        public void drawButton(Minecraft mc,
                               int mouseX, int mouseY) {

            if (!visible) return;

            boolean hover = mouseX >= xPosition
                    && mouseY >= yPosition
                    && mouseX < xPosition + width
                    && mouseY < yPosition + height;

            int fill = hover ? 0xFF38204C : BUTTON;
            int edge = hover ? 0xFFE0A5FF : 0xFF7130A8;

            Gui.drawRect(xPosition, yPosition,
                    xPosition + width, yPosition + height, edge);

            Gui.drawRect(xPosition + 1, yPosition + 1,
                    xPosition + width - 1,
                    yPosition + height - 1, fill);

            mc.fontRendererObj.drawString(
                    displayString,
                    xPosition + 5,
                    yPosition + (height - 8) / 2,
                    enabled ? 0xFFF7F2FF : 0xFF9990A3,
                    false
            );

            hovered = hover;
        }
    }
                }
