package dev.mardroemmar.owosmp.namecolors.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mardroemmar.owosmp.namecolors.NameColors;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class PlayerMixin {
  @ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"))
  private Component colorDisplayName(Component original) {
    if ((Object) this instanceof ServerPlayer player) {
      var color = NameColors.getColor(player);
      if (color != null) {
        return original.copy().withColor(color);
      }
    }
    return original;
  }
}
