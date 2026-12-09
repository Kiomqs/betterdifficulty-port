package net.taczer.betterdifficulty.fabric;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Prediction;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item.TooltipContext;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class FabricTreasureBagItem extends Item {
   private final TreasureBagType bagType;

   public FabricTreasureBagItem(TreasureBagType bagType, ResourceKey<Item> key) {
      super(new Item.Properties().setId(key).stacksTo(16).rarity(Rarity.UNCOMMON));
      this.bagType = bagType;
   }

   public TreasureBagType bagType() {
      return this.bagType;
   }

   public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
      ItemStack stack = player.getItemInHand(usedHand);
      if (player instanceof ServerPlayer serverPlayer) {
         List<ItemStack> generatedLoot = FabricTreasureBagLoots.generate(serverPlayer, this.bagType);

         for (ItemStack reward : generatedLoot) {
            if (!player.addItem(reward)) {
               player.drop(reward, false, Prediction.SERVER_ONLY);
            }
         }

         List<String> generatedIds = generatedLoot.stream().map(itemStack -> BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString()).toList();
         FabricDifficultyRuntime.TREASURE_SERVICE.openBag(serverPlayer.getUUID(), this.bagType, generatedIds);
         level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
         stack.shrink(1);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         FabricDifficultyRuntime.ProgressSnapshot snapshot = FabricDifficultyRuntime.CLIENT_PROGRESS
            .getOrDefault(minecraft.player.getUUID(), Map.of())
            .get(this.bagType);
         if (snapshot != null) {
            tooltip.accept(
               Component.translatable("item.betterdifficulty.treasure_bag.progress", new Object[]{snapshot.unlocked(), snapshot.total()})
                  .withStyle(ChatFormatting.GRAY)
            );
         } else {
            tooltip.accept(Component.translatable("item.betterdifficulty.treasure_bag.progress_unknown").withStyle(ChatFormatting.DARK_GRAY));
         }
      }
   }
}
