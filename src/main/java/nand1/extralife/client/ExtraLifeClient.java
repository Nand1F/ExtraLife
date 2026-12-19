package nand1.extralife.client;

import net.fabricmc.api.ClientModInitializer;

public class ExtraLifeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExtraLifeClientNetwork.register();
        LivesHudOverlay.register();
    }
}
