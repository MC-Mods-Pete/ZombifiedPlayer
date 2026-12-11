package net.petemc.zombifiedplayer;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.petemc.zombifiedplayer.client.BuiltinPacks;
import net.petemc.zombifiedplayer.client.render.ModModelLayers;
import net.petemc.zombifiedplayer.config.ClientConfig;
import net.petemc.zombifiedplayer.client.render.ZombifiedPlayerRenderer;
import net.petemc.zombifiedplayer.entity.ModEntities;

public class ZombifiedPlayerClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ClientConfig.init();
		BuiltinPacks.register();
		ModModelLayers.register();
		registerRenderer(ModEntities.ZOMBIFIED_PLAYER, ZombifiedPlayerRenderer::new);
	}

	// since 26.4 the entity renderers are a client registry, keyed by the id of the entity type
	private static <T extends Entity> void registerRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
	}
}
