package dev.alatic.visuals.discord;

import com.google.gson.*;
import dev.alatic.visuals.config.VisualConfig.ModuleState;

import java.nio.charset.StandardCharsets;


/** Pure activity builder. Fixed branding; only server-name disclosure is configurable. */
public final class PresenceActivity {
  public record Game(
      String mode,
      String dimension,
      String gameMode,
      String server,
      String world,
      String player,
      String version,
      long sessionStart,
      long worldStart) {}

  public static final String APPLICATION_ID = "1550472284362252348";
  public static final String ICON_URL = "https://cdn.discordapp.com/app-icons/1550472284362252348/8b22f820f00fb54a458c213753a3607e.png";

  public static JsonObject build(ModuleState s, Game game) {
    JsonObject activity = new JsonObject();
    activity.addProperty("type", 0);
    String details = switch (game.mode) {
      case "Singleplayer" -> "Exploring a world";
      case "Multiplayer" -> s.flag("server") ? "Playing on " + game.server : "Playing multiplayer";
      default -> "Crafting a better view";
    };
    activity.addProperty("details", fallback(details, "MyVisuals"));
    activity.addProperty("state", fallback(join(game.mode, game.dimension, game.gameMode), game.mode));
    JsonObject timestamps = new JsonObject();
    timestamps.addProperty("start", game.sessionStart);
    activity.add("timestamps", timestamps);
    JsonObject assets = new JsonObject();
    assets.addProperty("large_image", ICON_URL);
    assets.addProperty("large_text", "MyVisuals");
    activity.add("assets", assets);
    return activity;
  }
  public static boolean validApplicationId(String id) {
    return id != null && id.matches("[1-9][0-9]{16,19}");
  }

  public static String clean(String value, int maxBytes) {
    if (value == null) return "";
    StringBuilder out = new StringBuilder();
    int bytes = 0;
    for (int cp : value.strip().codePoints().toArray()) {
      if (Character.isISOControl(cp) || cp == 0x7f) continue;
      String part = new String(Character.toChars(cp));
      int count = part.getBytes(StandardCharsets.UTF_8).length;
      if (bytes + count > maxBytes) break;
      out.append(part);
      bytes += count;
    }
    return out.toString().strip();
  }

  private static String fallback(String value, String backup) {
    String clean = clean(value, 128);
    return clean.length() < 2 ? clean(backup, 128) : clean;
  }

  private static String join(String... values) {
    return String.join(" · ", java.util.Arrays.stream(values).filter(s -> !s.isBlank()).toList());
  }

  private PresenceActivity() {}
}


