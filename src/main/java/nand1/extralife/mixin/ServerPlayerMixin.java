package nand1.extralife.mixin;

import nand1.extralife.events.HardcoreLivesEvents;
import nand1.extralife.player.LivesHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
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

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void extralife$save(CompoundTag tag, CallbackInfo ci) {
        CompoundTag data = new CompoundTag();
        data.putInt("Lives", extralife$lives);
        data.putBoolean("Initialized", extralife$initialized);
        tag.put(TAG, data);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void extralife$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(TAG)) {
            CompoundTag data = tag.getCompound(TAG);
            extralife$lives = data.getInt("Lives");
            extralife$initialized = data.getBoolean("Initialized") || data.contains("Lives");
        }
    }

    // Як LivingDeathEvent у Forge: до того, як клієнту піде пакет смерті,
    // щоб екран смерті вже знав нову кількість життів.
    @Inject(method = "die", at = @At("HEAD"))
    private void extralife$onDeath(DamageSource source, CallbackInfo ci) {
        HardcoreLivesEvents.onDeath((ServerPlayer) (Object) this);
    }
}
