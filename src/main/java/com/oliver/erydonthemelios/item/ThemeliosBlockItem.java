package com.oliver.erydonthemelios.item;

import com.oliver.erydonthemelios.ErydonThemelios;
import com.oliver.erydonthemelios.client.migration.IdAliasSearchVocabulary;
import net.minecraft.block.Block;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Keeps player placement help separate from the vocabulary used to index creative search. */
public final class ThemeliosBlockItem extends BlockItem {
    public ThemeliosBlockItem(Block block, Item.Settings settings) {
        super(block, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Identifier itemId = Registries.ITEM.getId(stack.getItem());
        if (itemId == null || !ErydonThemelios.MOD_ID.equals(itemId.getNamespace())) {
            return;
        }
        if (world != null || !context.isCreative()) {
            addPlacementHelp(itemId.getPath(), tooltip);
            return;
        }
        for (String term : IdAliasSearchVocabulary.terms(itemId)) {
            tooltip.add(Text.literal(term));
        }
    }

    private static void addPlacementHelp(String path, List<Text> tooltip) {
        if (path.endsWith("_block")) hint(tooltip, "block");
        else if (path.endsWith("_slab")) hint(tooltip, "slab");
        else if (path.endsWith("_stairs")) hint(tooltip, "stairs");
        else if (path.endsWith("_wall")) hint(tooltip, "wall");
        else if (path.endsWith("_cylinder_small")) hint(tooltip, "cylinder_small");
        else if (path.endsWith("_cylinder_large")) hint(tooltip, "cylinder_large");
        else if (path.endsWith("_cornice_small") || path.endsWith("_cornice_large")) {
            hint(tooltip, "cornice");
            hint(tooltip, "corner");
        } else {
            if (path.endsWith("_layer")) hint(tooltip, "layer");
            else if (path.endsWith("_layer_vertical")) hint(tooltip, "layer_vertical");
            else if (path.endsWith("_slice_horizontal")) hint(tooltip, "slice_horizontal");
            else if (path.endsWith("_slice_vertical")) hint(tooltip, "slice_vertical");
            else if (path.endsWith("_post")) hint(tooltip, "post");
            else return;
            hint(tooltip, "thicken");
            hint(tooltip, "sneak");
        }
    }

    private static void hint(List<Text> tooltip, String key) {
        tooltip.add(Text.translatable("tooltip.themelios." + key).formatted(Formatting.GRAY));
    }
}
