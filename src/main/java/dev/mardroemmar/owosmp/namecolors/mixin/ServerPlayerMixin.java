package dev.mardroemmar.owosmp.namecolors.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mardroemmar.owosmp.namecolors.NameColors;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
  @ModifyReturnValue(method = "getTabListDisplayName", at = @At("RETURN"))
  private @Nullable Component colorTabListName(@Nullable Component original) {
    var player = (ServerPlayer) (Object) this;
    var color = NameColors.getColor(player);
    if (color == null) {
      return original;
    }
    return original == null ? player.getDisplayName() : original.copy().withColor(color);
  }
}
