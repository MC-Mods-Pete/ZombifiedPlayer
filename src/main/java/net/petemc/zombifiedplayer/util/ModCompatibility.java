package net.petemc.zombifiedplayer.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.petemc.contagion.casts.InfectedEntity;
import net.petemc.undeadnights.entity.EliteZombieEntity;
import net.petemc.undeadnights.entity.HordeZombieEntity;
import net.petemc.zombifiedplayer.ZombifiedPlayer;

public class ModCompatibility {
    public static void init() {
        if (isContagionLoaded()) {
            ZombifiedPlayer.LOGGER.info("Contagion mod detected. Death by Infection can spawn Zombified Players.");
        }
        if (isUndeadNightsLoaded()) {
            ZombifiedPlayer.LOGGER.info("Undead Nights mod detected. Death by a Horde Zombie will spawn a Zombified Player.");
        }
        if (CuriosUtil.isCuriosLoaded()) {
            ZombifiedPlayer.LOGGER.info("Curios API detected. If enabled curios items will be transferred to the Zombified Player.");
            try {
                CuriosDeathDrops.register();
            } catch (LinkageError e) {
                CuriosUtil.disable(e);
            }
        }
        if (isCorpseLoaded()) {
            ZombifiedPlayer.LOGGER.info("Corpse mod detected. No corpse will spawn when a Zombified Player is created.");
        }
        if (isGravestoneLoaded()) {
            ZombifiedPlayer.LOGGER.info("Gravestone mod detected. No gravestone will spawn when a Zombified Player is created.");
        }
        if (HardcoreRevivalUtil.isHardcoreRevivalLoaded()) {
            // event hooks are registered in common setup (ZombifiedPlayer#commonSetup)
            ZombifiedPlayer.LOGGER.info("Hardcore Revival detected. Timeout deaths inherit the original knockout death cause for Zombified Player checks.");
        }
    }

    public static boolean isGravestoneLoaded() {
        return ModList.get().isLoaded("gravestone");
    }

    public static boolean isCorpseLoaded() {
        return ModList.get().isLoaded("corpse");
    }

    public static boolean isContagionLoaded() {
        return ModList.get().isLoaded("contagion");
    }

    /** Set when the installed Contagion does not have the classes this version uses (e.g. Contagion 1.5.x). */
    private static boolean contagionIncompatible = false;

    public static boolean diedFromInfection(ServerPlayer serverPlayer) {
        if (!isContagionLoaded() || contagionIncompatible) {
            return false;
        }
        try {
            return serverPlayer instanceof InfectedEntity infectedEntity && infectedEntity.contagion_playerDiedFromInfection();
        } catch (LinkageError e) {
            // an old (1.5.x) or a second Contagion jar: only the detection of the death by infection is missing then
            contagionIncompatible = true;
            ZombifiedPlayer.LOGGER.warn("Contagion is installed, but not in a version this Zombified Player works with (needs Contagion 2.0 or newer). Death by infection is not detected. ({})", e.toString());
            return false;
        }
    }

    private static final Identifier CONTAGION_INFECTION = Identifier.fromNamespaceAndPath("contagion", "infection");

    /** True if the player has Contagion's infection effect, e.g. at the moment of a death by fall damage. */
    public static boolean isInfected(ServerPlayer serverPlayer) {
        if (!isContagionLoaded()) {
            return false;
        }
        return BuiltInRegistries.MOB_EFFECT.get(CONTAGION_INFECTION)
                .map(serverPlayer::hasEffect)
                .orElse(false);
    }

    public static boolean isUndeadNightsLoaded() {
        return ModList.get().isLoaded("undeadnights");
    }

    public static boolean wasKilledByHordeZombie(Entity pAttacker) {
        if (isUndeadNightsLoaded()) {
            return (pAttacker instanceof HordeZombieEntity) || (pAttacker instanceof EliteZombieEntity);
        }
        return false;
    }
}
