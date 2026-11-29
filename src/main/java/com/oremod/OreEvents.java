package com.oremod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class OreEvents {
    private OreEvents() {}

    // ------------------------------------------------------------------ chest loot

    private record ChestRule(Predicate<String> match, String item, float chance) {}

    private static Predicate<String> any(String... parts) {
        return path -> {
            for (String part : parts) {
                if (path.contains(part)) return true;
            }
            return false;
        };
    }

    /** Overworld structure chests only (no nether or end structures). */
    private static boolean overworldChest(String path) {
        return path.startsWith("chests/") && !any("bastion", "nether_bridge", "end_city", "ruined_portal",
                "spawn_bonus_chest").test(path);
    }

    private static final List<ChestRule> RULES = new ArrayList<>();

    static {
        RULES.add(new ChestRule(p -> p.startsWith("chests/"), "ectoplasm", 0.01F));
        RULES.add(new ChestRule(OreEvents::overworldChest, "hallowed_bar", 0.01F));
        RULES.add(new ChestRule(OreEvents::overworldChest, "vortex_fragment", 0.015F));
        RULES.add(new ChestRule(any("bastion", "nether_bridge"), "solar_fragment", 0.03F));
        RULES.add(new ChestRule(p -> p.startsWith("chests/trial_chambers"), "nebula_fragment", 0.04F));
        RULES.add(new ChestRule(any("end_city"), "stardust_fragment", 0.015F));
        RULES.add(new ChestRule(any("stronghold", "abandoned_mineshaft"), "bone_pickaxe", 0.04F));
        RULES.add(new ChestRule(any("village_snowy"), "candy_cane_pickaxe", 0.10F));
        RULES.add(new ChestRule(any("shipwreck", "underwater_ruin"), "reaver_shark", 0.03F));
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        String path = event.getName().getPath();
        if (!path.startsWith("chests/")) return;
        for (ChestRule rule : RULES) {
            if (!rule.match().test(path)) continue;
            LootPool.Builder pool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .when(LootItemRandomChanceCondition.randomChance(rule.chance()))
                    .add(LootItem.lootTableItem(ModContent.ITEM_MAP.get(rule.item()).get()));
            event.getTable().addPool(pool.build());
        }
    }

    // ------------------------------------------------------------------ mob drops

    private static void drop(LivingDropsEvent event, String id, int count) {
        LivingEntity victim = event.getEntity();
        ItemStack stack = new ItemStack(ModContent.ITEM_MAP.get(id).get(), count);
        event.getDrops().add(new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(), stack));
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        RandomSource random = victim.getRandom();

        if (victim instanceof EnderDragon) {
            drop(event, "luminite_bar", 2);
        } else if (victim instanceof WitherBoss) {
            drop(event, "soul_of_fright", 1);
        } else if (victim instanceof ElderGuardian) {
            drop(event, "soul_of_might", 1);
        } else if (victim instanceof WitherSkeleton) {
            if (random.nextFloat() < 0.005F) drop(event, "soul_of_fright", 1); // rarer than the skull (2.5%)
        } else if (victim instanceof EnderMan) {
            if (random.nextFloat() < 0.003F) drop(event, "soul_of_sight", 1);
        }
        if (victim instanceof Enemy && random.nextFloat() < 0.004F) {
            drop(event, "ectoplasm", 1);
        }
    }

    // ------------------------------------------------------------------ sun golem

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof SunGolem) {
            event.setAmount(event.getAmount() * 0.1F);
        }
    }
}
