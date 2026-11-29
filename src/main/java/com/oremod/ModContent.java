package com.oremod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModContent {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OreMod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OreMod.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, OreMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OreMod.MODID);

    /** Every item of the mod (blocks items, materials, tools), by id, in creative tab order. */
    public static final Map<String, Supplier<? extends Item>> ITEM_MAP = new LinkedHashMap<>();

    public static final DeferredHolder<EntityType<?>, EntityType<SunGolem>> SUN_GOLEM =
            ENTITIES.register("sun_golem", () -> EntityType.Builder.of(SunGolem::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("sun_golem"));

    static {
        for (Defs.Ore o : Defs.ORES) {
            String id = o.id() + "_ore";
            DeferredBlock<Block> block = BLOCKS.register(id, () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(o.hardness(), o.hardness())
                    .sound(SoundType.STONE)
                    .lightLevel(state -> o.light())));
            ITEM_MAP.put(id, ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties())));
        }
        for (Defs.Simple s : Defs.ITEMS) {
            ITEM_MAP.put(s.id(), ITEMS.register(s.id(),
                    () -> new ColoredItem(new Item.Properties(), colorOf(s.color()))));
        }
        for (Defs.ToolDef t : Defs.TOOLS) {
            ITEM_MAP.put(t.id(), ITEMS.register(t.id(), () -> makeTool(t)));
        }
    }

    public static final Supplier<Item> SUN_GOLEM_EGG = ITEMS.register("sun_golem_spawn_egg",
            () -> new DeferredSpawnEggItem(SUN_GOLEM, 0xC2B280, 0x4A4A55, new Item.Properties()));

    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.oremod"))
            .icon(() -> new ItemStack(ITEM_MAP.get("stardust_pickaxe").get()))
            .displayItems((params, output) -> {
                ITEM_MAP.values().forEach(i -> output.accept(i.get()));
                output.accept(SUN_GOLEM_EGG.get());
            })
            .build());

    private ModContent() {}

    public static ChatFormatting colorOf(char c) {
        return switch (c) {
            case 'g' -> ChatFormatting.GREEN;
            case 'b' -> ChatFormatting.BLUE;
            case 'p' -> ChatFormatting.DARK_PURPLE;
            case 'y' -> ChatFormatting.GOLD;
            case 'c' -> ChatFormatting.AQUA;
            default -> ChatFormatting.WHITE;
        };
    }

    private static Item makeTool(Defs.ToolDef t) {
        TagKey<Block> incorrect = TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(OreMod.MODID, "incorrect_for_tier_" + t.tier()));
        Supplier<Ingredient> repair = () -> t.repair().isEmpty()
                ? Ingredient.EMPTY
                : Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(t.repair())));
        int uses = (int) Math.round(Math.max(t.speed(), t.axeSpeed()) * 40.0);
        Tier tier = new SimpleTier(incorrect, uses, (float) t.speed(), 0.0F, 15, repair);
        ChatFormatting color = colorOf(t.color());
        float damage = (float) (t.damage() - 1.0); // the hand adds 1, so the total matches the listed damage

        Item.Properties props = new Item.Properties()
                .durability(uses)
                .attributes(DiggerItem.createAttributes(tier, damage, -2.8F));

        if (t.kind().equals("multi")) {
            Tier axeTier = new SimpleTier(incorrect, uses, (float) t.axeSpeed(), 0.0F, 15, repair);
            List<Tool.Rule> rules = new ArrayList<>(tier.createToolProperties(BlockTags.MINEABLE_WITH_PICKAXE).rules());
            rules.addAll(axeTier.createToolProperties(BlockTags.MINEABLE_WITH_AXE).rules());
            props.component(DataComponents.TOOL, new Tool(rules, 1.0F, 1));
            return new ColoredTiered(tier, props, color, t);
        }
        return new ColoredPickaxe(tier, props, color, t);
    }
}
