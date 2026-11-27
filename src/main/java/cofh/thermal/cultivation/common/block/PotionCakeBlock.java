package cofh.thermal.cultivation.common.block;

import cofh.lib.common.block.CakeBlockCoFH;
import cofh.thermal.cultivation.common.block.entity.PotionCakeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PotionCakeBlock extends CakeBlockCoFH implements EntityBlock {

    public PotionCakeBlock(Properties properties, @Nonnull FoodProperties food) {

        super(properties, food);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {

        return new PotionCakeBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {

        BlockEntity tile = worldIn.getBlockEntity(pos);
        if (tile instanceof PotionCakeBlockEntity cake) {
            cake.setPotionContents(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader worldIn, BlockPos pos, BlockState state) {

        ItemStack stack = super.getCloneItemStack(worldIn, pos, state);
        BlockEntity tile = worldIn.getBlockEntity(pos);
        if (tile instanceof PotionCakeBlockEntity) {
            ((PotionCakeBlockEntity) tile).createItemStackTag(stack);
        }
        return stack;
    }

    @Override
    protected InteractionResult eatPiece(Level world, BlockPos pos, BlockState state, Player player) {

        if (!player.canEat(true)) {
            return InteractionResult.PASS;
        } else {
            player.awardStat(Stats.EAT_CAKE_SLICE);
            player.getFoodData().eat(food);
            if (!world.isClientSide()) {
                for (var effect : food.effects()) {
                    if (world.random.nextFloat() < effect.probability()) {
                        player.addEffect(new MobEffectInstance(effect.effect()));
                    }
                }
            }
            BlockEntity tile = world.getBlockEntity(pos);
            if (!world.isClientSide && tile instanceof PotionCakeBlockEntity) {
                ((PotionCakeBlockEntity) tile).applyEffects(player);
            }
            int i = state.getValue(BITES);
            if (i < 6) {
                world.setBlock(pos, state.setValue(BITES, i + 1), 3);
            } else {
                world.removeBlock(pos, false);
            }
            return InteractionResult.SUCCESS;
        }
    }

}
