package net.eyaculand.connect.test;

import java.nio.file.Files;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;

public final class TitleTest implements FabricClientGameTest {
   @Override
   public void runTest(ClientGameTestContext context) {
      try {
         context.waitTicks(20);
         context.takeScreenshot("1-sin-ip");
         Files.writeString(FabricLoader.getInstance().getConfigDir().resolve("eyaculand.json"),
            "{\"server_name\":\"Eyaculand\",\"server_ip\":\"play.ejemplo.com\"}");
         context.setScreen(() -> new TitleScreen());
         context.waitTicks(10);
         context.takeScreenshot("2-con-ip");
      } catch (java.io.IOException e) {
         throw new RuntimeException(e);
      }
   }
}
