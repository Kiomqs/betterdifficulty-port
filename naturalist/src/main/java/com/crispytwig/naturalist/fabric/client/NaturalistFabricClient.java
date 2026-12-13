package com.crispytwig.naturalist.fabric.client;

import com.crispytwig.naturalist.NaturalistClient;
import com.crispytwig.naturalist.NaturalistClientConfig;
import com.crispytwig.naturalist.fabric.config.FabricNaturalistClientConfig;
import com.crispytwig.naturalist.client.particle.CaptureNetSwingParticle;
import com.crispytwig.naturalist.common.registry.NaturalistParticleTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class NaturalistFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricNaturalistClientConfig.load();
        NaturalistClientConfig.setGlowGoopTooltip(FabricNaturalistClientConfig::isGlowGoopTooltipEnabled);

        NaturalistClient.registerLayerDefinitions((location, definition) ->
                ModelLayerRegistry.registerModelLayer(location, definition::get));
        NaturalistClient.registerRenderers(new NaturalistClient.RendererRegistrar() {
            @Override
            public <T extends net.minecraft.world.entity.Entity> void register(net.minecraft.world.entity.EntityType<? extends T> type, net.minecraft.client.renderer.entity.EntityRendererProvider<T> provider) {
                EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, provider);
            }
        });
        NaturalistClient.registerBlockEntityRenderers(new NaturalistClient.BlockEntityRendererRegistrar() {
            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public <T extends net.minecraft.world.level.block.entity.BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void register(net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type, net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<T, S> provider) {
                BlockEntityRenderers.register((WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, type, provider);
            }
        });
        NaturalistClient.registerBlockTints(BlockColorRegistry::register);

        NaturalistClient.registerMenuScreens(new NaturalistClient.MenuScreenRegistrar() {
            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public <M extends net.minecraft.world.inventory.AbstractContainerMenu, U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>> void register(net.minecraft.world.inventory.MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory) {
                MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, type, factory);
            }
        });

        NaturalistClient.registerConditionalItemModelProperties((id, codec) -> Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, id, codec));

        ParticleProviderRegistry.getInstance().register(NaturalistParticleTypes.CAPTURE_NET_SWING.get(), CaptureNetSwingParticle.Provider::new);

    }
}
