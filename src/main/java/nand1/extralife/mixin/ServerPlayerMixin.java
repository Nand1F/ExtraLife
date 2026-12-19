package nand1.extralife.mixin;

import nand1.extralife.events.HardcoreLivesEvents;
import nand1.extralife.player.LivesHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements LivesHolder {

    @Unique private static final String TAG = "ExtraLife";
    @Unique private int extralife$lives = 0;
    @Unique private boolean extralife$initialized = false;

    @Override public int extralife$getLives() { return extralife$lives; }
    @Override public void extralife$setLives(int lives) { extralife$lives = lives; }
    @Override public boolean extralife$isInitialized() { return extralife$initialized; }
    @Override public void extralife$setInitialized(boolean initialized) { extralife$initialized = initialized; }

    // З 1.21.6 дані гравця зберігаються через ValueOutput/ValueInput замість CompoundTag
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void extralife$save(ValueOutput output, CallbackInfo ci) {
        ValueOutput data = output.child(TAG);
        data.putInt("Lives", extralife$lives);
        data.putBoolean("Initialized", extralife$initialized);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void extralife$load(ValueInput input, CallbackInfo ci) {
        input.child(TAG).ifPresent(data -> {
            extralife$lives = data.getIntOr("Lives", 0);
            extralife$initialized = data.getBooleanOr("Initialized", false) || data.getInt("Lives").isPresent();
        });
    }

    // Як LivingDeathEvent у Forge: до того, як клієнту піде пакет смерті,
    // щоб екран смерті вже знав нову кількість життів.
    @Inject(method = "die", at = @At("HEAD"))
    private void extralife$onDeath(DamageSource source, CallbackInfo ci) {
        HardcoreLivesEvents.onDeath((ServerPlayer) (Object) this);
    }
}
