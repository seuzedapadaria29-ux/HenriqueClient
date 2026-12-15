package br.henrique.client;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import net.minecraft.client.Minecraft;

public class ClientControls {
    private boolean shiftWasDown = false;
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        boolean down = Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        if (down && !shiftWasDown && mc.thePlayer != null && mc.currentScreen == null) {
            mc.displayGuiScreen(new GuiConfig());
        }
        shiftWasDown = down;
    }
    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButtonState() && Mouse.getEventButton() == 0) {
            if (Minecraft.getMinecraft().thePlayer != null) ClientState.recordClick();
        }
    }
}
