package cofh.thermal.cultivation.client.event;

import cofh.thermal.cultivation.common.block.entity.PotionCakeBlockEntity;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import static cofh.lib.util.constants.ModIds.ID_THERMAL_CULTIVATION;
import static cofh.thermal.core.ThermalCore.BLOCKS;
import static cofh.thermal.cultivation.init.registries.TCulIDs.*;
import static cofh.thermal.lib.util.ThermalIDs.*;

@EventBusSubscriber(value = Dist.CLIENT, modid = ID_THERMAL_CULTIVATION)
public class TCulClientSetupEvents {

    private TCulClientSetupEvents() {

    }

    @SubscribeEvent
    public static void colorSetupBlock(final RegisterColorHandlersEvent.Block event) {

        BlockColors colors = event.getBlockColors();

        colors.register((state, reader, pos, tintIndex) -> 0x96DCF8, BLOCKS.get(ID_FROST_MELON_STEM_ATTACHED));
        colors.register((state, reader, pos, tintIndex) -> {
            int age = state.getValue(StemBlock.AGE);
            int r = 80 + age * 10;
            int g = 255 - age * 5;
            int b = 80 + age * 24;
            return r << 16 | g << 8 | b;
        }, BLOCKS.get(ID_FROST_MELON_STEM));

        colors.register((state, reader, pos, tintIndex) -> {
            if (reader != null && pos != null) {
                BlockEntity tile = reader.getBlockEntity(pos);
                if (tile instanceof PotionCakeBlockEntity) {
                    return ((PotionCakeBlockEntity) tile).getColor();
                }
            }
            return 0xF800F8;
        }, BLOCKS.get(ID_POTION_CAKE));
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {

        event.enqueueWork(TCulClientSetupEvents::registerRenderLayers);
    }

    private static void registerRenderLayers() {

        RenderType cutout = RenderType.cutout();

        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_AMARANTH), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_BARLEY), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_CORN), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_FLAX), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_ONION), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_RADISH), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_RICE), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_SADIROOT), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_SPINACH), cutout);

        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_BELL_PEPPER), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_EGGPLANT), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_GREEN_BEAN), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_PEANUT), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_STRAWBERRY), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_TOMATO), cutout);

        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_COFFEE), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_TEA), cutout);

        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_GLOWSTONE_MUSHROOM), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_GUNPOWDER_MUSHROOM), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_REDSTONE_MUSHROOM), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_SLIME_MUSHROOM), cutout);

        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_FROST_MELON_STEM), cutout);
        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_FROST_MELON_STEM_ATTACHED), cutout);

        ItemBlockRenderTypes.setRenderLayer(BLOCKS.get(ID_POTION_CAKE), cutout);
    }
}
