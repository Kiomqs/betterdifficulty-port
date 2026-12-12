package eyaculand;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** Instalador del modpack: Fabric + mods + texture pack + perfil del launcher + servidor. */
public final class Installer {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build();
   private static final String UA = "Eyaculand-Installer/1.0";
   private static final String MANAGED_FILE = ".eyaculand-instalado.txt";

   private Installer() {
   }

   public static void main(String[] args) {
      boolean noGui = GraphicsEnvironment.isHeadless();
      Path dir = defaultMinecraftDir();
      for (int i = 0; i < args.length; i++) {
         if (args[i].equals("--nogui")) {
            noGui = true;
         } else if (args[i].equals("--dir") && i + 1 < args.length) {
            dir = Paths.get(args[++i]);
         }
      }

      if (noGui) {
         try {
            install(dir, System.out::println);
         } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
         }
      } else {
         Path start = dir;
         SwingUtilities.invokeLater(() -> showWindow(start));
      }
   }

   // ---------------------------------------------------------------- ventana

   private static void showWindow(Path startDir) {
      Properties props = loadProps();
      String name = props.getProperty("name", "Modpack");
      javax.swing.JFrame frame = new javax.swing.JFrame("Instalador de " + name);
      frame.setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
      JTextField dirField = new JTextField(startDir.toString(), 34);
      JButton browse = new JButton("Cambiar...");
      browse.addActionListener(e -> {
         JFileChooser chooser = new JFileChooser(dirField.getText());
         chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
         if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            dirField.setText(chooser.getSelectedFile().getAbsolutePath());
         }
      });
      JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
      top.add(new JLabel("Carpeta de Minecraft:"));
      top.add(dirField);
      top.add(browse);
      JTextArea log = new JTextArea(12, 56);
      log.setEditable(false);
      JButton install = new JButton("Instalar " + name);
      JPanel bottom = new JPanel();
      bottom.add(install);
      install.addActionListener(e -> {
         install.setEnabled(false);
         log.setText("");
         new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
               install(Paths.get(dirField.getText().trim()), this::publishLine);
               return null;
            }

            void publishLine(String line) {
               publish(line);
            }

            @Override
            protected void process(List<String> lines) {
               lines.forEach(l -> log.append(l + "\n"));
            }

            @Override
            protected void done() {
               install.setEnabled(true);
               try {
                  get();
                  JOptionPane.showMessageDialog(frame, "Listo. Abre el launcher de Minecraft y elige el perfil \"" + name + "\".");
               } catch (Exception ex) {
                  Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                  log.append("\nERROR: " + cause.getMessage() + "\n");
                  JOptionPane.showMessageDialog(frame, "Fallo la instalacion:\n" + cause.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
               }
            }
         }.execute();
      });
      frame.add(top, BorderLayout.NORTH);
      frame.add(new JScrollPane(log), BorderLayout.CENTER);
      frame.add(bottom, BorderLayout.SOUTH);
      frame.pack();
      frame.setMinimumSize(new Dimension(640, 360));
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
   }

   // ------------------------------------------------------------ instalacion

   public static void install(Path mcDir, Consumer<String> log) throws Exception {
      Properties props = loadProps();
      String name = props.getProperty("name", "Modpack").trim();
      String mc = props.getProperty("minecraft_version").trim();
      String slug = name.toLowerCase().replaceAll("[^a-z0-9_-]", "");
      Path instance = mcDir.resolve(slug);
      log.accept("Instalando " + name + " (Minecraft " + mc + ") en " + instance);
      if (Runtime.version().feature() < 25) {
         log.accept("AVISO: Minecraft " + mc + " necesita Java 25 para jugar; el launcher oficial ya trae el suyo, asi que normalmente no hay que hacer nada. (Java de este instalador: " + Runtime.version().feature() + ")");
      }

      Files.createDirectories(mcDir);
      Files.createDirectories(instance);

      // 1. Fabric
      String loader = props.getProperty("fabric_loader", "auto").trim();
      if (loader.equals("auto") || loader.isEmpty()) {
         loader = latestStableLoader(mc);
      }
      log.accept("Fabric Loader " + loader);
      JsonObject profile = JsonParser.parseString(
         httpGet("https://meta.fabricmc.net/v2/versions/loader/" + mc + "/" + loader + "/profile/json")).getAsJsonObject();
      String versionId = profile.get("id").getAsString();
      Path versionDir = mcDir.resolve("versions").resolve(versionId);
      Files.createDirectories(versionDir);
      Files.writeString(versionDir.resolve(versionId + ".json"), GSON.toJson(profile));
      Path dummyJar = versionDir.resolve(versionId + ".jar");
      if (!Files.exists(dummyJar)) {
         Files.createFile(dummyJar);
      }

      // 2. Archivos del modpack
      removePreviouslyInstalled(instance, log);
      List<String> managed = new ArrayList<>();
      Path modsDir = Files.createDirectories(instance.resolve("mods"));
      List<String> packs = new ArrayList<>();
      try (ZipFile self = openSelf()) {
         var entries = self.entries();
         while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            String path = entry.getName();
            if (entry.isDirectory() || !path.startsWith("contenido/")) {
               continue;
            }
            String rel = path.substring("contenido/".length());
            if (rel.equals("icono.png")) {
               continue;
            }
            Path target = instance.resolve(rel).normalize();
            if (!target.startsWith(instance)) {
               continue;
            }
            Files.createDirectories(target.getParent());
            try (InputStream in = self.getInputStream(entry)) {
               if (rel.startsWith("config/") && Files.exists(target)) {
                  continue; // no pisar configuraciones que el jugador ya toco
               }
               Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            if (rel.startsWith("mods/") || rel.startsWith("resourcepacks/")) {
               managed.add(rel);
            }
            if (rel.startsWith("resourcepacks/") && rel.endsWith(".zip")) {
               packs.add(rel.substring("resourcepacks/".length()));
            }
            log.accept("  + " + rel);
         }
      }

      // 3. Mods descargados de Modrinth
      if (Boolean.parseBoolean(props.getProperty("install_fabric_api", "true").trim())) {
         downloadFromModrinth("fabric-api", mc, modsDir, managed, log);
      }
      for (String modSlug : props.getProperty("modrinth_mods", "").split(",")) {
         if (!modSlug.isBlank()) {
            downloadFromModrinth(modSlug.trim(), mc, modsDir, managed, log);
         }
      }

      // 4. Texture packs activados, config del boton y lista de servidores
      packs.sort(String::compareTo);
      if (!packs.isEmpty()) {
         enableResourcePacks(instance.resolve("options.txt"), packs);
         log.accept("Texture pack activado: " + String.join(", ", packs));
      }
      String serverName = props.getProperty("server_name", name).trim();
      String serverIp = props.getProperty("server_ip", "").trim();
      JsonObject eyaculand = new JsonObject();
      eyaculand.addProperty("server_name", serverName);
      eyaculand.addProperty("server_ip", serverIp);
      Files.createDirectories(instance.resolve("config"));
      Files.writeString(instance.resolve("config").resolve("eyaculand.json"), GSON.toJson(eyaculand));
      Path servers = instance.resolve("servers.dat");
      if (!serverIp.isEmpty() && !Files.exists(servers)) {
         Files.write(servers, serversDat(serverName, serverIp));
         log.accept("Servidor agregado a la lista multijugador: " + serverIp);
      } else if (serverIp.isEmpty()) {
         log.accept("Aun no hay IP de servidor: el boton del menu aparecera desactivado.");
      }
      Files.writeString(instance.resolve(MANAGED_FILE), String.join("\n", managed));

      // 5. Perfil en el launcher
      addLauncherProfile(mcDir, slug, name, versionId, instance);
      log.accept("Perfil \"" + name + "\" creado en el launcher.");
      log.accept("LISTO.");
   }

   private static void removePreviouslyInstalled(Path instance, Consumer<String> log) throws IOException {
      Path list = instance.resolve(MANAGED_FILE);
      if (Files.exists(list)) {
         for (String rel : Files.readAllLines(list)) {
            if (!rel.isBlank()) {
               Files.deleteIfExists(instance.resolve(rel).normalize());
            }
         }
         log.accept("Se reemplazan los mods y packs de la instalacion anterior.");
      }
   }

   private static String latestStableLoader(String mc) throws Exception {
      JsonArray list = JsonParser.parseString(httpGet("https://meta.fabricmc.net/v2/versions/loader/" + mc)).getAsJsonArray();
      if (list.isEmpty()) {
         throw new IOException("Fabric aun no soporta Minecraft " + mc);
      }
      for (JsonElement e : list) {
         JsonObject loader = e.getAsJsonObject().getAsJsonObject("loader");
         if (loader.get("stable").getAsBoolean()) {
            return loader.get("version").getAsString();
         }
      }
      return list.get(0).getAsJsonObject().getAsJsonObject("loader").get("version").getAsString();
   }

   private static void downloadFromModrinth(String slug, String mc, Path modsDir, List<String> managed, Consumer<String> log)
      throws Exception {
      String url = "https://api.modrinth.com/v2/project/" + slug + "/version?game_versions="
         + URLEncoder.encode("[\"" + mc + "\"]", StandardCharsets.UTF_8) + "&loaders="
         + URLEncoder.encode("[\"fabric\"]", StandardCharsets.UTF_8);
      JsonArray versions = JsonParser.parseString(httpGet(url)).getAsJsonArray();
      if (versions.isEmpty()) {
         throw new IOException("Modrinth no tiene \"" + slug + "\" para Fabric " + mc);
      }
      JsonObject chosen = versions.get(0).getAsJsonObject();
      for (JsonElement v : versions) {
         if (v.getAsJsonObject().get("version_type").getAsString().equals("release")) {
            chosen = v.getAsJsonObject();
            break;
         }
      }
      JsonObject file = chosen.getAsJsonArray("files").get(0).getAsJsonObject();
      for (JsonElement f : chosen.getAsJsonArray("files")) {
         if (f.getAsJsonObject().get("primary").getAsBoolean()) {
            file = f.getAsJsonObject();
         }
      }
      String fileName = file.get("filename").getAsString();
      byte[] data = httpGetBytes(file.get("url").getAsString());
      String expected = file.getAsJsonObject("hashes").get("sha512").getAsString();
      String actual = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-512").digest(data));
      if (!actual.equalsIgnoreCase(expected)) {
         throw new IOException("El archivo descargado de " + slug + " esta corrupto (hash distinto)");
      }
      Files.write(modsDir.resolve(fileName), data);
      managed.add("mods/" + fileName);
      log.accept("  + mods/" + fileName + " (Modrinth)");
   }

   private static void enableResourcePacks(Path options, List<String> packs) throws IOException {
      StringBuilder value = new StringBuilder("[\"vanilla\"");
      for (String pack : packs) {
         value.append(",\"file/").append(pack).append('"');
      }
      value.append(']');
      String line = "resourcePacks:" + value;
      List<String> lines = Files.exists(options) ? new ArrayList<>(Files.readAllLines(options)) : new ArrayList<>();
      boolean replaced = false;
      for (int i = 0; i < lines.size(); i++) {
         if (lines.get(i).startsWith("resourcePacks:")) {
            lines.set(i, line);
            replaced = true;
         }
      }
      if (!replaced) {
         lines.add(line);
      }
      Files.write(options, lines);
   }

   private static void addLauncherProfile(Path mcDir, String key, String name, String versionId, Path instance) throws IOException {
      Path file = mcDir.resolve("launcher_profiles.json");
      JsonObject root = new JsonObject();
      if (Files.exists(file)) {
         Files.copy(file, mcDir.resolve("launcher_profiles.json.bak"), StandardCopyOption.REPLACE_EXISTING);
         root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
      } else {
         root.addProperty("version", 3);
      }
      JsonObject profiles = root.has("profiles") ? root.getAsJsonObject("profiles") : new JsonObject();
      JsonObject profile = new JsonObject();
      profile.addProperty("name", name);
      profile.addProperty("type", "custom");
      profile.addProperty("created", Instant.now().toString());
      profile.addProperty("lastUsed", Instant.now().toString());
      profile.addProperty("lastVersionId", versionId);
      profile.addProperty("gameDir", instance.toAbsolutePath().toString());
      profile.addProperty("icon", icon());
      profiles.add(key, profile);
      root.add("profiles", profiles);
      Files.writeString(file, GSON.toJson(root));
   }

   private static String icon() throws IOException {
      try (InputStream in = Installer.class.getResourceAsStream("/contenido/icono.png")) {
         if (in != null) {
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(in.readAllBytes());
         }
      }
      return "Grass";
   }

   /** servers.dat: NBT sin comprimir con una lista de un servidor. */
   private static byte[] serversDat(String name, String ip) throws IOException {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      DataOutputStream out = new DataOutputStream(bytes);
      out.writeByte(10);
      out.writeUTF("");
      out.writeByte(9);
      out.writeUTF("servers");
      out.writeByte(10);
      out.writeInt(1);
      out.writeByte(8);
      out.writeUTF("ip");
      out.writeUTF(ip);
      out.writeByte(8);
      out.writeUTF("name");
      out.writeUTF(name);
      out.writeByte(0);
      out.writeByte(0);
      return bytes.toByteArray();
   }

   // ---------------------------------------------------------------- utilidades

   private static Properties loadProps() {
      Properties props = new Properties();
      try (InputStream in = Installer.class.getResourceAsStream("/modpack.properties")) {
         if (in == null) {
            throw new IllegalStateException("Falta modpack.properties dentro del instalador");
         }
         props.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
      } catch (IOException e) {
         throw new IllegalStateException(e);
      }
      return props;
   }

   private static ZipFile openSelf() throws Exception {
      Path self = Paths.get(Installer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      return new ZipFile(self.toFile());
   }

   private static Path defaultMinecraftDir() {
      String os = System.getProperty("os.name", "").toLowerCase();
      String home = System.getProperty("user.home");
      if (os.contains("win")) {
         String appData = System.getenv("APPDATA");
         return Paths.get(appData != null ? appData : home + "\\AppData\\Roaming", ".minecraft");
      }
      if (os.contains("mac")) {
         return Paths.get(home, "Library", "Application Support", "minecraft");
      }
      return Paths.get(home, ".minecraft");
   }

   private static String httpGet(String url) throws Exception {
      return new String(httpGetBytes(url), StandardCharsets.UTF_8);
   }

   private static byte[] httpGetBytes(String url) throws Exception {
      HttpResponse<byte[]> response = HTTP.send(
         HttpRequest.newBuilder(URI.create(url)).header("User-Agent", UA).build(), HttpResponse.BodyHandlers.ofByteArray());
      if (response.statusCode() != 200) {
         throw new IOException("Error " + response.statusCode() + " al pedir " + url);
      }
      return response.body();
   }
}
