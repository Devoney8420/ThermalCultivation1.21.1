package cofh.thermal.cultivation.common.item;

import cofh.core.common.item.IMultiModeItem;
import cofh.core.util.ProxyUtils;
import cofh.lib.util.Utils;
import cofh.lib.util.raytracer.RayTracer;
import cofh.thermal.core.common.config.ThermalCoreConfig;
import cofh.thermal.lib.common.item.FluidContainerItemAugmentable;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import static cofh.core.util.helpers.AugmentableHelper.getPropertyWithDefault;
import static cofh.core.util.helpers.AugmentableHelper.setAttributeFromAugmentAdd;
import static cofh.core.util.helpers.FluidHelper.IS_WATER;
import static cofh.core.util.helpers.FluidHelper.isWater;
import static cofh.lib.util.Constants.BUCKET_VOLUME;
import static cofh.lib.util.Constants.RGB_DURABILITY_WATER;
import static cofh.lib.util.constants.NBTTags.*;
import static cofh.thermal.lib.util.ThermalAugmentRules.createAllowValidator;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

public class WateringCanItem extends FluidContainerItemAugmentable implements IMultiModeItem {

    private static final Map<ServerLevel, Map<BlockPos, Block>> WATERED_BLOCKS = new WeakHashMap<>();

    protected static final int MB_PER_USE = 50;

    public static boolean allowFakePlayers = false;
    public static boolean removeSourceBlocks = true;

    protected static final Set<Block> EFFECTIVE_BLOCKS = new ObjectOpenHashSet<>();

    static {
        EFFECTIVE_BLOCKS.add(Blocks.MYCELIUM);
        EFFECTIVE_BLOCKS.add(Blocks.CHORUS_FLOWER);
    }

    public WateringCanItem(Properties builder, int fluidCapacity) {

        super(builder, fluidCapacity, IS_WATER);

        ProxyUtils.registerItemModelProperty(this, ResourceLocation.parse("color"), (stack, world, entity, seed) -> stack.has(DataComponents.DYED_COLOR) ? 1.0F : 0);
        ProxyUtils.registerItemModelProperty(this, ResourceLocation.parse("state"), (stack, world, entity, seed) -> (getFluidAmount(stack) > 0 ? 0.5F : 0) + (hasActiveTag(stack) ? 0.25F : 0));
        ProxyUtils.registerColorable(this);

        numSlots = () -> ThermalCoreConfig.toolAugments;
        augValidator = createAllowValidator(TAG_AUGMENT_TYPE_UPGRADE, TAG_AUGMENT_TYPE_FLUID, TAG_AUGMENT_TYPE_AREA_EFFECT);
    }

    @Override
    protected void tooltipDelegate(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {

        int radius = getMode(stack) * 2 + 1;
        if (radius <= 1) {
            tooltip.add(Component.translatable("info.cofh.single_block").withStyle(ChatFormatting.ITALIC));
        } else {
            tooltip.add(Component.translatable("info.cofh.area").append(": " + radius + "x" + radius).withStyle(ChatFormatting.ITALIC));
        }
        if (getNumModes(stack) > 1) {
            addModeChangeTooltip(this, stack, worldIn, tooltip, flagIn);
        }
        super.tooltipDelegate(stack, worldIn, tooltip, flagIn);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {

        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) && (slotChanged || getFluidAmount(oldStack) > 0 != getFluidAmount(newStack) > 0 || getFluidAmount(newStack) > 0 && hasActiveTag(oldStack) != hasActiveTag(newStack));
    }

    @Override
    public int getBarColor(ItemStack stack) {

        return RGB_DURABILITY_WATER;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (player == null || Utils.isFakePlayer(player) && !allowFakePlayers) {
            return InteractionResult.FAIL;
        }
        if (player.isSecondaryUseActive()) {
            BlockHitResult traceResult = RayTracer.retrace(player, ClipContext.Fluid.SOURCE_ONLY);
            if (traceResult.getType() != HitResult.Type.MISS) {
                if (isWater(world.getBlockState(traceResult.getBlockPos()))) {
                    return InteractionResult.PASS;
                }
            }
        }
        ItemStack stack = player.getItemInHand(context.getHand());
        BlockPos offsetPos = world.getBlockState(pos).canOcclude() ? pos.relative(context.getClickedFace()) : pos;

        if (getFluidAmount(stack) < getWaterPerUse(stack)) {
            return InteractionResult.FAIL;
        }
        setActive(stack, player);

        int radius = getMode(stack);
        int x = offsetPos.getX();
        int y = offsetPos.getY();
        int z = offsetPos.getZ();

        for (int i = x - radius; i <= x + radius; ++i) {
            for (int k = z - radius; k <= z + radius; ++k) {
                Utils.spawnParticles(world, ParticleTypes.FALLING_WATER, i + world.random.nextDouble(), y - 1 + world.random.nextDouble(), k + world.random.nextDouble(), 1, 0, 0, 0, 0);
            }
        }
        if (world instanceof ServerLevel serverLevel) {
            boolean stimulateGrowth = world.random.nextFloat() < Math.max(getEffectiveness(stack), 0.05);
            var area = BlockPos.betweenClosed(offsetPos.offset(-radius, -2, -radius), offsetPos.offset(radius, 1, radius));
            for (BlockPos scan : area) {
                BlockState state = world.getBlockState(scan);
                if (state.getBlock() instanceof FarmBlock && state.getValue(FarmBlock.MOISTURE) < 7) {
                    world.setBlockAndUpdate(scan, state.setValue(FarmBlock.MOISTURE, 7));
                }
                Block plant = state.getBlock();
                if (stimulateGrowth && (state.is(BlockTags.CROPS) || plant instanceof BonemealableBlock
                        || plant instanceof BushBlock || plant instanceof CactusBlock || plant instanceof SugarCaneBlock
                        || EFFECTIVE_BLOCKS.contains(plant))) {
                    WATERED_BLOCKS.computeIfAbsent(serverLevel, ignored -> new HashMap<>()).put(scan.immutable(), plant);
                }
            }
            if (!player.getAbilities().instabuild) {
                drain(stack, getWaterPerUse(stack) * (getMode(stack) + 1) * 2, EXECUTE);
            }
        }
        return InteractionResult.FAIL;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {

        BlockHitResult traceResult = RayTracer.retrace(player, ClipContext.Fluid.SOURCE_ONLY);
        ItemStack stack = player.getItemInHand(hand);

        if (traceResult.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos tracePos = traceResult.getBlockPos();

        if (!player.isSecondaryUseActive() || !world.mayInteract(player, tracePos) || Utils.isFakePlayer(player) && !allowFakePlayers) {
            return InteractionResultHolder.fail(stack);
        }
        if (isWater(world.getBlockState(tracePos)) && getSpace(stack) > 0) {
            if (!world.isClientSide()) {
                int filled = fill(stack, new FluidStack(Fluids.WATER, BUCKET_VOLUME), EXECUTE);
                if (filled > 0 && removeSourceBlocks) {
                    world.setBlock(tracePos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
                }
                player.playSound(SoundEvents.BUCKET_FILL, 1.0F, 1.0F);
            }
            return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {

        if (!hasActiveTag(stack)) {
            return;
        }
        long activeTime = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLong(TAG_ACTIVE);

        if (worldIn.getGameTime() > activeTime) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_ACTIVE));
        }
    }

    // region HELPERS
    @Override
    protected void setAttributesFromAugment(ItemStack container, CompoundTag augmentData) {

        CustomData.update(DataComponents.CUSTOM_DATA, container, tag -> {
            CompoundTag properties = tag.getCompound(TAG_PROPERTIES);
            setAttributeFromAugmentAdd(properties, augmentData, TAG_AUGMENT_RADIUS);
            tag.put(TAG_PROPERTIES, properties);
        });
        super.setAttributesFromAugment(container, augmentData);
    }

    protected float getEffectiveness(ItemStack stack) {

        return 0.40F * getBaseMod(stack) - 0.05F * getMode(stack);
    }

    protected int getRadius(ItemStack stack) {

        return (int) getPropertyWithDefault(stack, TAG_AUGMENT_RADIUS, 0.0F) + 1;
    }

    protected int getWaterPerUse(ItemStack stack) {

        return MB_PER_USE;
    }
    // endregion

    // region IAugmentableItem
    @Override
    public void updateAugmentState(ItemStack container, List<ItemStack> augments) {

        super.updateAugmentState(container, augments);

        if (getMode(container) >= getNumModes(container)) {
            setMode(container, getNumModes(container) - 1);
        }
    }
    // endregion

    // region IColorableItem
    @Override
    public int getColor(ItemStack item, int colorIndex) {

        return colorIndex == 0 ? FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(item, 0xFFFFFF)) : 0xFFFFFFFF;
    }
    // endregion

    // region IMultiModeItem
    @Override
    public int getNumModes(ItemStack stack) {

        return 1 + getRadius(stack);
    }

    @Override
    public void onModeChange(Player player, ItemStack stack) {

        player.level().playSound(null, player.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.6F, 1.0F - 0.1F * getMode(stack));
        int radius = getMode(stack) * 2 + 1;
        if (radius <= 1) {
            ProxyUtils.setOverlayMessage(player, Component.translatable("info.cofh.single_block"));
        } else {
            ProxyUtils.setOverlayMessage(player, Component.translatable("info.cofh.area").append(": " + radius + "x" + radius));
        }
    }
    // endregion

    public static void growPlants(ServerLevel world) {

        var watered = WATERED_BLOCKS.remove(world);
        if (watered == null) {
            return;
        }
        for (var entry : watered.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() != entry.getValue()) {
                continue;
            }
            if (state.isRandomlyTicking()) {
                state.randomTick(world, pos, world.random);
            } else {
                world.scheduleTick(pos, state.getBlock(), 0);
            }
        }
    }

}
