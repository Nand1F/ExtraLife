package nand1.extralife;

import nand1.extralife.client.LivesHudOverlay;
import net.minecraftforge.fml.loading.FMLEnvironment;

import nand1.extralife.capability.HardcoreLivesEvents;
import nand1.extralife.commands.RegisterCommands;
import nand1.extralife.config.ModConfigs;
import nand1.extralife.network.ExtraLifeNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ExtraLife.MOD_ID)
public class ExtraLife {

    public static final String MOD_ID = "extralife";

    public ExtraLife(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, ModConfigs.COMMON_SPEC);

        MinecraftForge.EVENT_BUS.register(HardcoreLivesEvents.class);
        MinecraftForge.EVENT_BUS.register(RegisterCommands.class);
        ExtraLifeNetwork.register();
        // HUD (серце + "x<життя>" біля рядка здоров'я) - тільки на клієнті
        if (FMLEnvironment.dist.isClient()) LivesHudOverlay.register(context.getModEventBus());
    }
}
