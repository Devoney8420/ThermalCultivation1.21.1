package cofh.thermal.cultivation.test;

import cofh.lib.common.block.CropBlockTall;
import cofh.thermal.cultivation.common.block.PotionCakeBlock;
import cofh.thermal.cultivation.common.block.entity.PotionCakeBlockEntity;
import cofh.thermal.cultivation.common.item.WateringCanItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static cofh.lib.util.constants.BlockStatePropertiesCoFH.TOP;
import static cofh.lib.util.constants.NBTTags.TAG_POTION;
import static cofh.thermal.cultivation.init.registries.TCulIDs.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

@GameTestHolder("thermal_cultivation_tests")
@PrefixGameTestTemplate(false)
public final class CultivationGameTests {

    private static final BlockPos GROUND = new BlockPos(1, 0, 1);
    private static final BlockPos PLANT = GROUND.above();

    @GameTest(template = "cultivation", skyAccess = true)
    public static void cropsRegisterAndTallCropsGrow(GameTestHelper test) {
        var crops = List.of(ID_AMARANTH, ID_BARLEY, ID_CORN, ID_FLAX, ID_ONION, ID_RADISH, ID_RICE, ID_SADIROOT,
                ID_SPINACH, ID_BELL_PEPPER, ID_EGGPLANT, ID_GREEN_BEAN, ID_PEANUT, ID_STRAWBERRY, ID_TOMATO,
                ID_COFFEE, ID_TEA, ID_GLOWSTONE_MUSHROOM, ID_GUNPOWDER_MUSHROOM, ID_REDSTONE_MUSHROOM,
                ID_SLIME_MUSHROOM, ID_FROST_MELON, ID_FROST_MELON_STEM, ID_FROST_MELON_STEM_ATTACHED);
        var level = test.getLevel();
        int stateCount = 0;
        for (String crop : crops) {
            var block = block(crop);
            var states = block.getStateDefinition().getPossibleStates();
            var age = block.getStateDefinition().getProperty("age");
            if (block instanceof CropBlock) {
                test.assertTrue(age != null && states.size() > 1, crop + " is missing growth stages");
            }
            var loot = block.getLootTable().location().withPrefix("loot_table/").withSuffix(".json");
            test.assertTrue(level.getServer().getResourceManager().getResource(loot).isPresent(), "Missing loot table for " + crop);
            stateCount += states.size();
        }
        test.setBlock(GROUND, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
        var flax = (CropBlockTall) block(ID_FLAX);
        test.setBlock(PLANT, flax.getStateForAge(1));
        var pos = test.absolutePos(PLANT);
        test.assertTrue(flax.canSurvive(level.getBlockState(pos), level, pos), "The flax seedling cannot survive in the fixture");
        flax.performBonemeal(level, level.random, pos, level.getBlockState(pos));
        test.assertBlockPresent(flax, PLANT.above());
        test.assertBlockProperty(PLANT.above(), TOP, true);
        for (int i = 0; i < flax.getMaxAge() && !flax.isMaxAge(level.getBlockState(pos)); ++i) {
            flax.performBonemeal(level, level.random, pos, level.getBlockState(pos));
        }
        test.assertTrue(level.getBlockState(pos).equals(flax.getStateForAge(flax.getMaxAge())), "Flax did not mature");
        test.assertTrue(level.getBlockState(pos.above()).equals(flax.getStateForAge(flax.getMaxAge()).setValue(TOP, true)),
                "The upper half did not mature with the base");
        System.out.println("Verified " + crops.size() + " Cultivation crop and melon blocks, " + stateCount + " states, and their loot tables.");
        test.succeed();
    }

    @GameTest(template = "cultivation")
    public static void wateringCanHydratesFarmland(GameTestHelper test) {
        var level = test.getLevel();
        test.setBlock(GROUND, Blocks.FARMLAND);
        var stack = item(ID_WATERING_CAN);
        var can = (WateringCanItem) stack.getItem();
        var tank = stack.getCapability(Capabilities.FluidHandler.ITEM);
        test.assertTrue(tank != null, "No item fluid capability on watering can");
        test.assertValueEqual(tank.fill(new FluidStack(Fluids.LAVA, 1000), EXECUTE), 0, "watering can rejects lava");
        test.assertValueEqual(tank.fill(new FluidStack(Fluids.WATER, 1000), EXECUTE), 1000, "water accepted");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var pos = test.absolutePos(GROUND);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos).add(0, 1, 0), Direction.UP, pos, false);
        can.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        test.assertBlockProperty(GROUND, FarmBlock.MOISTURE, 7);
        test.assertValueEqual(can.getFluidAmount(stack), 900, "water remaining after irrigation");
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(0x3355AA, true));
        test.assertValueEqual(can.getColor(stack, 0), 0xFF3355AA, "dyed can color and opacity");
        test.assertTrue(level.getRecipeManager().byKey(thermal(ID_WATERING_CAN)).isPresent(), "Watering can crafting recipe is missing");
        test.succeed();
    }

    @GameTest(template = "cultivation")
    public static void potionCakeKeepsEffectsAfterSaveAndRecovery(GameTestHelper test) {
        var level = test.getLevel();
        var cake = (PotionCakeBlock) block(ID_POTION_CAKE);
        test.setBlock(GROUND, Blocks.STONE);
        test.setBlock(PLANT, cake);
        var pos = test.absolutePos(PLANT);
        var tile = (PotionCakeBlockEntity) level.getBlockEntity(pos);
        var potion = PotionContents.createItemStack(Items.POTION, Potions.NIGHT_VISION);
        var input = CraftingInput.of(3, 3, List.of(
                new ItemStack(Items.MILK_BUCKET), potion, new ItemStack(Items.MILK_BUCKET),
                new ItemStack(Items.SUGAR), new ItemStack(Items.EGG), new ItemStack(Items.SUGAR),
                item(ID_AMARANTH), item(ID_AMARANTH), item(ID_AMARANTH)));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
        test.assertValueEqual(recipe.id(), thermal(ID_POTION_CAKE), "potion cake recipe");
        var stack = recipe.value().assemble(input, level.registryAccess());
        test.assertTrue(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.NIGHT_VISION),
                "Crafting did not transfer the potion to the cake");
        cake.setPlacedBy(level, pos, level.getBlockState(pos), null, stack);

        var reloaded = (PotionCakeBlockEntity) cake.newBlockEntity(pos, cake.defaultBlockState());
        reloaded.loadWithComponents(tile.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
        var recovered = reloaded.createItemStackTag(item(ID_POTION_CAKE));
        test.assertTrue(recovered.get(DataComponents.POTION_CONTENTS).is(Potions.NIGHT_VISION), "Potion was lost on save");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        reloaded.applyEffects(player);
        test.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "Cake did not apply Night Vision");

        CompoundTag oldTag = new CompoundTag();
        CompoundTag legacyPotion = new CompoundTag();
        legacyPotion.putString("Potion", "minecraft:night_vision");
        oldTag.put(TAG_POTION, legacyPotion);
        reloaded.loadWithComponents(oldTag, level.registryAccess());
        var legacyItem = reloaded.createItemStackTag(item(ID_POTION_CAKE));
        test.assertTrue(legacyItem.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.NIGHT_VISION),
                "Legacy cake potion did not migrate");
        test.succeed();
    }

    @GameTest(template = "cultivation")
    public static void grassCanDropCultivationSeeds(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(PLANT);
        boolean found = false;
        for (int i = 0; i < 256 && !found; ++i) {
            found = Block.getDrops(Blocks.SHORT_GRASS.defaultBlockState(), level, pos, null).stream()
                    .filter(stack -> !stack.is(Items.WHEAT_SEEDS))
                    .map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()))
                    .anyMatch(id -> id.getNamespace().equals("thermal") && id.getPath().endsWith("_seeds"));
        }
        test.assertTrue(found, "Short grass never used the Cultivation seed loot modifier");
        test.succeed();
    }

    private static Block block(String name) {
        return BuiltInRegistries.BLOCK.getOptional(thermal(name)).orElseThrow();
    }

    private static ItemStack item(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(thermal(name)).orElseThrow());
    }

    private static ResourceLocation thermal(String name) {
        return ResourceLocation.fromNamespaceAndPath("thermal", name);
    }
}
