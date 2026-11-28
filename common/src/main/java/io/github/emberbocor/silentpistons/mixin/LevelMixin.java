package io.github.emberbocor.silentpistons.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.emberbocor.silentpistons.mark.PistonMarks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(Level.class)
abstract class LevelMixin {
    // PistonBaseBlock#triggerEvent plays its sounds here with a null player: the server sends them to every client nearby,
    // and a client running the same block event plays nothing itself.
    @Inject(method = "playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void silentpistons$silence(@Nullable Player player, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, CallbackInfo ci) {
        if ((Object) this instanceof ServerLevel level && PistonMarks.isSilenced(level, pos, sound)) {
            ci.cancel();
        }
    }
}
