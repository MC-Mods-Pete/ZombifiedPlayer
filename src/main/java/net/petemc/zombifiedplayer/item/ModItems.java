package net.petemc.zombifiedplayer.item;

import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.petemc.zombifiedplayer.ZombifiedPlayer;
import net.petemc.zombifiedplayer.entity.ModEntities;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ZombifiedPlayer.MOD_ID);

    // Since 1.21.5 spawn eggs have their own texture (textures/item/zombified_player_spawn_egg.png) instead of two colors.
    // Entity types are registered before items, so the entity type exists here.
    // Since 26.4 the dispenser behaviour is a data component (data/minecraft/dispense_behavior/spawn_egg.json), set like vanilla does
    public static final DeferredItem<SpawnEggItem> ZOMBIFIED_PLAYER_SPAWN_EGG = ITEMS.registerItem("zombified_player_spawn_egg",
            properties -> new SpawnEggItem(properties.spawns(ModEntities.ZOMBIFIED_PLAYER.get())
                    .dispensed(DispenseBehaviorIds.SPAWN_EGG)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
