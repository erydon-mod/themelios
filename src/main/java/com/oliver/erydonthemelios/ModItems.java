package com.oliver.erydonthemelios;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ModItems {
    public static final Item EMBLEM = Registry.register(
            Registries.ITEM,
            new Identifier(ErydonThemelios.MOD_ID, "emblem"),
            new Item(new Item.Settings()) {
                @Override
                public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
                    if (world != null || !context.isCreative()) {
                        tooltip.add(Text.translatable("tooltip.themelios.emblem").formatted(Formatting.GRAY));
                    }
                }
            }
    );

    private ModItems() {
    }

    public static void register() {
        ErydonThemelios.LOGGER.info("[{}] Items registered", ErydonThemelios.MOD_ID);
    }
}
