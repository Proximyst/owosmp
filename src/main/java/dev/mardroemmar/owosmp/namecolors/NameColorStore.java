package dev.mardroemmar.owosmp.namecolors;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import dev.mardroemmar.owosmp.GsonHolder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Reads and writes the standalone Name Colors mod's UUID-to-RGB JSON file in place. */
final class NameColorStore {
  private static final Logger LOGGER = LoggerFactory.getLogger(NameColorStore.class);
  private static final TypeToken<Map<UUID, Integer>> FILE_TYPE = new TypeToken<>() {};
  private final Path path;
  private volatile Map<UUID, Integer> colors;

  NameColorStore(Path path) {
    this.path = path;
    this.colors = read(path);
  }

  @Nullable
  Integer get(UUID playerId) {
    return this.colors.get(playerId);
  }

  synchronized boolean set(UUID playerId, @Nullable Integer color) throws IOException {
    if (Objects.equals(this.colors.get(playerId), color)) {
      return false;
    }
    var updated = new HashMap<>(this.colors);
    if (color == null) {
      updated.remove(playerId);
    } else {
      updated.put(playerId, color);
    }

    var temp = Files.createTempFile(this.path.getParent(), "name_colors-", ".tmp");
    try {
      var gson = GsonHolder.gson();
      try (var writer = gson.newJsonWriter(Files.newBufferedWriter(temp))) {
        gson.getAdapter(FILE_TYPE).write(writer, updated);
      }
      Files.move(
          temp, this.path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(temp);
    }
    this.colors = updated;
    return true;
  }

  private static Map<UUID, Integer> read(Path path) {
    try (var reader = Files.newBufferedReader(path)) {
      var json = GsonHolder.gson().fromJson(reader, JsonObject.class);
      if (json == null) {
        throw new JsonParseException("Expected a UUID-to-RGB object");
      }
      var result = new HashMap<UUID, Integer>();
      for (var entry : json.entrySet()) {
        if (entry.getValue().isJsonPrimitive()) {
          try {
            var playerId = UUID.fromString(entry.getKey());
            int color = Integer.parseInt(entry.getValue().getAsString());
            if (color >= 0 && color <= 0xFFFFFF) {
              result.put(playerId, color);
              continue;
            }
          } catch (IllegalArgumentException ignored) {
            // Skip invalid entries without discarding other players' colors.
          }
        }
        LOGGER.warn("Ignoring invalid name color entry for {} in {}", entry.getKey(), path);
      }
      return result;
    } catch (NoSuchFileException e) {
      return Map.of();
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to read " + path, e);
    } catch (JsonParseException e) {
      throw new JsonParseException("Failed to parse " + path, e);
    }
  }
}
