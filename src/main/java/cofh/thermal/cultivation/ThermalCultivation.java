package cofh.thermal.cultivation;

import cofh.lib.common.fluid.FluidContainerItemWrapper;
import cofh.thermal.cultivation.common.config.TCulToolConfig;
import cofh.thermal.cultivation.common.config.ThermalCropConfig;
import cofh.thermal.cultivation.common.config.ThermalFoodConfig;
import cofh.thermal.cultivation.common.loot.GrassLootModifier;
import cofh.thermal.cultivation.common.item.WateringCanItem;
import cofh.thermal.cultivation.init.registries.TCulBlockEntities;
import cofh.thermal.cultivation.init.registries.TCulBlocks;
import cofh.thermal.cultivation.init.registries.TCulEffects;
import cofh.thermal.cultivation.init.registries.TCulItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import static cofh.lib.util.FlagManager.setFlag;
import static cofh.lib.util.constants.ModIds.ID_THERMAL_CULTIVATION;
import static cofh.thermal.core.ThermalCore.*;
import static cofh.thermal.cultivation.init.registries.TCulIDs.*;
import static cofh.thermal.lib.util.ThermalFlags.*;
import static cofh.thermal.lib.util.ThermalIDs.*;

@Mod (ID_THERMAL_CULTIVATION)
public class ThermalCultivation {

    public ThermalCultivation(ModContainer modContainer, IEventBus modEventBus) {

        setFeatureFlags();

        CONFIG_MANAGER.register(modEventBus)
                .addServerConfig(new ThermalCropConfig())
                .addServerConfig(new ThermalFoodConfig())
                .addServerConfig(new TCulToolConfig());

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);

        TCulBlocks.register();
        TCulItems.register();

        TCulBlockEntities.register();
        TCulEffects.register();

        LOOT_SERIALIZERS.register("seeds_from_grass", () -> GrassLootModifier.CODEC);
    }

    private void setFeatureFlags() {

        setFlag(FLAG_RESOURCE_APATITE, true);

        setFlag(FLAG_AREA_AUGMENTS, true);

        setFlag(FLAG_BEEKEEPER_ARMOR, true);

        setFlag(FLAG_PHYTOGRO_EXPLOSIVES, true);

        setFlag(ID_DEVICE_HIVE_EXTRACTOR, true);
        setFlag(ID_DEVICE_TREE_EXTRACTOR, true);
        setFlag(ID_DEVICE_FISHER, true);
        setFlag(ID_DEVICE_COMPOSTER, true);
        setFlag(ID_DEVICE_SOIL_INFUSER, true);
    }

    // region INITIALIZATION
    private void commonSetup(final FMLCommonSetupEvent event) {

        event.enqueueWork(TCulBlocks::setup);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {

        var can = (WateringCanItem) ITEMS.get(ID_WATERING_CAN);
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> new FluidContainerItemWrapper(stack, can), can);
    }

}
