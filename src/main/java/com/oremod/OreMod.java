package com.oremod;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@Mod(OreMod.MODID)
public class OreMod {
    public static final String MODID = "oremod";

    public OreMod(IEventBus modBus) {
        ModContent.BLOCKS.register(modBus);
        ModContent.ITEMS.register(modBus);
        ModContent.ENTITIES.register(modBus);
        ModContent.TABS.register(modBus);
        modBus.addListener(OreMod::onAttributes);
        modBus.addListener(OreMod::onSpawnPlacements);
        NeoForge.EVENT_BUS.register(OreEvents.class);
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModContent.SUN_GOLEM.get(), SunGolem.golemAttributes().build());
    }

    private static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModContent.SUN_GOLEM.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SunGolem::checkSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
