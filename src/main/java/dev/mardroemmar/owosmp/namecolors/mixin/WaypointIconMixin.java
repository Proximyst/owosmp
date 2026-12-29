package dev.mardroemmar.owosmp.namecolors.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.mardroemmar.owosmp.namecolors.NameColors;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.waypoints.Waypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Waypoint.Icon.class)
abstract class WaypointIconMixin {
  @ModifyExpressionValue(
      method = "cloneAndAssignStyle",
      at =
          @At(
              value = "INVOKE",
              target = "Ljava/util/Optional;or(Ljava/util/function/Supplier;)Ljava/util/Optional;"))
  private Optional<Integer> colorWaypoint(Optional<Integer> original, LivingEntity source) {
    if (source instanceof ServerPlayer player) {
      var color = NameColors.getColor(player);
      if (color != null) {
        return Optional.of(color);
      }
    }
    return original;
  }
}
