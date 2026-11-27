package cofh.thermal.cultivation.common.item;

import cofh.core.common.item.BlockItemCoFH;
import cofh.core.util.ProxyUtils;
import cofh.lib.api.item.IColorableItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class PotionCakeBlockItem extends BlockItemCoFH implements IColorableItem {

    public PotionCakeBlockItem(Block blockIn, Properties builder) {

        super(blockIn, builder);

        ProxyUtils.registerColorable(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {

        contents(stack).addPotionTooltip(tooltip::add, 0.25F, context.tickRate());
    }

    @Override
    public boolean isFoil(ItemStack stack) {

        return super.isFoil(stack) || contents(stack).hasEffects();
    }

    // region IColorableItem
    @Override
    public int getColor(ItemStack item, int colorIndex) {

        if (colorIndex == 1) {
            var contents = contents(item);
            return FastColor.ARGB32.opaque(contents.hasEffects() || contents.customColor().isPresent() ? contents.getColor() : 0xF800F8);
        }
        return 0xFFFFFFFF;
    }

    private static PotionContents contents(ItemStack stack) {

        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }
    // endregion
}
