package net.eyaculand.connect.mixin;

import net.eyaculand.connect.EyaculandConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MixinTitleScreen extends Screen {
   protected MixinTitleScreen(Component title) {
      super(title);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void eyaculand$addServerButton(CallbackInfo ci) {
      EyaculandConfig config = EyaculandConfig.load();
      Button button = Button.builder(Component.literal("Jugar en " + config.serverName()), b -> {
         ServerData data = new ServerData(config.serverName(), config.serverIp(), ServerData.Type.OTHER);
         ConnectScreen.startConnecting(this, Minecraft.getInstance(), ServerAddress.parseString(config.serverIp()), data, false, null);
      }).bounds(this.width / 2 - 100, this.height / 4 + 24, 200, 20).build();
      if (!config.hasServer()) {
         button.active = false;
         button.setTooltip(Tooltip.create(Component.literal("El servidor aun no esta configurado")));
      }

      this.addRenderableWidget(button);
   }
}
