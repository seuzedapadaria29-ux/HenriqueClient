package br.henrique.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(
    modid = HenriqueClient.MODID,
    name = HenriqueClient.NAME,
    version = HenriqueClient.VERSION,
    clientSideOnly = true,
    acceptedMinecraftVersions = "[1.8.9]"
)
public class HenriqueClient {
    public static final String MODID = "henriqueclient";
    public static final String NAME = "Henrique Client";
    public static final String VERSION = "1.3.0";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new HudRenderer());
        MinecraftForge.EVENT_BUS.register(new ClientControls());
    }
}
