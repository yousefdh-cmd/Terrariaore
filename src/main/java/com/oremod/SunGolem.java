package com.oremod;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * A desert husk wearing a full netherite armor set. The attribute system caps health at 1024, so the golem has
 * 1000 health and takes one tenth of all damage (see OreEvents), which makes it behave like a 10000 health mob.
 */
public class SunGolem extends Husk {
    public SunGolem(EntityType<? extends SunGolem> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder golemAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0)
                .add(Attributes.ATTACK_DAMAGE, 59.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ARMOR, 0.0);
    }

    public static boolean checkSpawn(EntityType<SunGolem> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                     BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random)
                && (spawnType == MobSpawnType.SPAWNER || level.canSeeSky(pos));
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        equip(EquipmentSlot.HEAD, Items.NETHERITE_HELMET);
        equip(EquipmentSlot.CHEST, Items.NETHERITE_CHESTPLATE);
        equip(EquipmentSlot.LEGS, Items.NETHERITE_LEGGINGS);
        equip(EquipmentSlot.FEET, Items.NETHERITE_BOOTS);
    }

    private void equip(EquipmentSlot slot, net.minecraft.world.item.Item item) {
        this.setItemSlot(slot, new ItemStack(item));
        this.setDropChance(slot, 0.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        this.setBaby(false);
        this.stopRiding();
        return data;
    }
}
