package net.eyaculand.connect;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Lee config/eyaculand.json (lo escribe el instalador). */
public record EyaculandConfig(String serverName, String serverIp) {
   public static EyaculandConfig load() {
      Path file = FabricLoader.getInstance().getConfigDir().resolve("eyaculand.json");
      String name = "Eyaculand";
      String ip = "";
      try {
         if (Files.isRegularFile(file)) {
            JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            if (json.has("server_name")) {
               name = json.get("server_name").getAsString();
            }
            if (json.has("server_ip")) {
               ip = json.get("server_ip").getAsString().trim();
            }
         }
      } catch (Exception ignored) {
         // archivo mal escrito: se queda sin servidor
      }
      return new EyaculandConfig(name, ip);
   }

   public boolean hasServer() {
      return !this.serverIp.isBlank();
   }
}
