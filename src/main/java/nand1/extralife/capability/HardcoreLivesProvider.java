package nand1.extralife.capability;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public class HardcoreLivesProvider implements ICapabilitySerializable<CompoundTag> {

    public static final Capability<IHardcoreLives> CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {});

    private final HardcoreLives backend = new HardcoreLives();
    private final LazyOptional<IHardcoreLives> optional = LazyOptional.of(() -> backend);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == CAPABILITY ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Lives", backend.getLives());
        tag.putBoolean("Initialized", backend.isInitialized());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        backend.setLives(tag.getIntOr("Lives", 0));
        // старі сейви без прапорця: якщо "Lives" вже збережено, гравець уже ініціалізований
        backend.setInitialized(tag.getBooleanOr("Initialized", false) || tag.contains("Lives"));
    }
}
