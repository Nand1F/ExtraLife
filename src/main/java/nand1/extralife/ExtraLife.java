package nand1.extralife;

import nand1.extralife.commands.RegisterCommands;
import nand1.extralife.config.ModConfigs;
import nand1.extralife.events.HardcoreLivesEvents;
import nand1.extralife.network.ExtraLifeNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class ExtraLife implements ModInitializer {

    public static final String MOD_ID = "extralife";

    @Override
    public void onInitialize() {
        ModConfigs.load();
        ExtraLifeNetwork.registerCommon();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                HardcoreLivesEvents.onJoin(handler.player));
        ServerPlayerEvents.COPY_FROM.register(HardcoreLivesEvents::onCopy);
        // Смерть обробляється в ServerPlayerMixin (на початку ServerPlayer.die, як LivingDeathEvent у Forge)

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                RegisterCommands.register(dispatcher));
    }
}
