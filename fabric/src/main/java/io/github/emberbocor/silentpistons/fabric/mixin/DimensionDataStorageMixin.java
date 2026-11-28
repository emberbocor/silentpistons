package io.github.emberbocor.silentpistons.fabric.mixin;

import java.io.File;
import java.io.IOException;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.emberbocor.silentpistons.SilentPistons;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.storage.DimensionDataStorage;

@Mixin(DimensionDataStorage.class)
abstract class DimensionDataStorageMixin {
    @Shadow
    private File getDataFile(String name) {
        throw new AssertionError();
    }

    // NeoForge and Forge read saved data without a data fix type as it is; vanilla fails on it and the marks would start empty.
    @Inject(method = "readTagFromDisk", at = @At("HEAD"), cancellable = true)
    private void silentpistons$readWithoutDataFix(String filename, @Nullable DataFixTypes dataFixType, int version, CallbackInfoReturnable<CompoundTag> cir) throws IOException {
        if (dataFixType == null && SilentPistons.MODID.equals(filename)) {
            cir.setReturnValue(NbtIo.readCompressed(getDataFile(filename).toPath(), NbtAccounter.unlimitedHeap()));
        }
    }
}
