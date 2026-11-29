package com.oremod;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

/** Pickaxes, drills, Reaver Shark and Picksaw. */
public class ColoredPickaxe extends PickaxeItem {
    private final ChatFormatting color;
    private final Defs.ToolDef def;

    public ColoredPickaxe(Tier tier, Properties properties, ChatFormatting color, Defs.ToolDef def) {
        super(tier, properties);
        this.color = color;
        this.def = def;
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(color);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.literal("Mining speed: " + def.speed()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Mining tier: " + def.tier()).withStyle(ChatFormatting.GRAY));
    }
}
