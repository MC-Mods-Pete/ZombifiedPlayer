package net.petemc.zombifiedplayer.util;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.petemc.zombifiedplayer.ZombifiedPlayer;
import net.petemc.zombifiedplayer.entity.ZombifiedPlayerEntity;

import java.util.Map;
import java.util.UUID;

/**
 * Version 1.3.0 for Fabric 1.21.9 to 1.21.11 did not save the player profile in the entity but for all zombified players
 * in data/zombifiedplayer_data.dat (entity UUID -> "player UUID:player name"). Only read here, so zombified players from
 * such a world keep the skin of the player. From then on the profile is saved with the entity.
 */
public class OldProfileData extends SavedData {
    private static final Codec<OldProfileData> CODEC = Codec.unboundedMap(UUIDUtil.AUTHLIB_CODEC, Codec.STRING)
            .fieldOf("gameProfiles").xmap(OldProfileData::new, data -> data.gameProfiles).codec();
    private static final SavedDataType<OldProfileData> TYPE = new SavedDataType<>(
            ZombifiedPlayer.MOD_ID + "_data", () -> new OldProfileData(Map.of()), CODEC, null);

    private final Map<UUID, String> gameProfiles;

    private OldProfileData(Map<UUID, String> gameProfiles) {
        this.gameProfiles = gameProfiles;
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof ZombifiedPlayerEntity zombifiedPlayer && zombifiedPlayer.getGameProfile() == null) {
                GameProfile profile = find(level, zombifiedPlayer.getUUID());
                if (profile != null) {
                    zombifiedPlayer.setGameProfile(profile);
                }
            }
        });
    }

    private static GameProfile find(ServerLevel level, UUID entityId) {
        // null if the world has no such file
        OldProfileData data = level.getServer().overworld().getDataStorage().get(TYPE);
        String saved = data == null ? null : data.gameProfiles.get(entityId);
        int separator = saved == null ? -1 : saved.indexOf(':');
        if (separator < 0) {
            return null;
        }
        try {
            return new GameProfile(UUID.fromString(saved.substring(0, separator)), saved.substring(separator + 1));
        } catch (IllegalArgumentException e) {
            ZombifiedPlayer.LOGGER.warn("Invalid saved player profile for zombified player {}: {}", entityId, saved);
            return null;
        }
    }
}
