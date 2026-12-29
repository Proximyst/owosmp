package dev.mardroemmar.owosmp.namecolors;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.util.HexFormat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NameColors {
  private static final Logger LOGGER = LoggerFactory.getLogger(NameColors.class);
  private static final NameColorStore COLORS =
      new NameColorStore(FabricLoader.getInstance().getConfigDir().resolve("name_colors.json"));

  private NameColors() {}

  public static @Nullable Integer getColor(ServerPlayer player) {
    return COLORS.get(player.getUUID());
  }

  public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(
        Commands.literal("color")
            .then(
                Commands.argument("color", StringArgument.greedyString())
                    .executes(
                        context ->
                            setColor(
                                context.getSource(), StringArgument.getString(context, "color"))))
            .then(
                Commands.literal("clear")
                    .executes(context -> updateColor(context.getSource(), null))));
  }

  private static int setColor(CommandSourceStack source, String hex) throws CommandSyntaxException {
    int start = hex.startsWith("#") ? 1 : 0;
    int length = hex.length() - start;
    if (length >= 1 && length <= 6) {
      int color;
      try {
        color = HexFormat.fromHexDigits(hex, start, hex.length());
      } catch (NumberFormatException e) {
        source.sendFailure(Component.literal("Invalid color"));
        return 0;
      }
      return updateColor(source, color);
    }
    source.sendFailure(Component.literal("Invalid color"));
    return 0;
  }

  private static int updateColor(CommandSourceStack source, @Nullable Integer color)
      throws CommandSyntaxException {
    var player = source.getPlayerOrException();
    boolean changed;
    try {
      changed = COLORS.set(player.getUUID(), color);
    } catch (IOException e) {
      LOGGER.error("Failed to save name color for {}", player.getGameProfile().name(), e);
      source.sendFailure(Component.literal("Failed to save chat color"));
      return 0;
    }

    if (changed) {
      var packet =
          new ClientboundPlayerInfoUpdatePacket(
              ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, player);
      source.getServer().getPlayerList().broadcastAll(packet);

      var waypoints = player.level().getWaypointManager();
      if (waypoints.transmitters().contains(player)) {
        waypoints.untrackWaypoint(player);
        waypoints.trackWaypoint(player);
      }
    }

    if (color == null) {
      source.sendSuccess(() -> Component.literal("Cleared chat color"), false);
    } else {
      source.sendSuccess(
          () ->
              Component.literal("Changed chat color to ")
                  .append(
                      Component.literal("#" + HexFormat.of().toHexDigits(color, 6))
                          .withColor(color)),
          false);
    }
    return Command.SINGLE_SUCCESS;
  }
}
