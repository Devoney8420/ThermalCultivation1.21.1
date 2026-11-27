package cofh.thermal.cultivation.common.event;

import cofh.thermal.core.common.config.ThermalCoreConfig;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.List;

import static cofh.core.util.helpers.ItemHelper.cloneStack;
import static cofh.lib.util.constants.ModIds.ID_THERMAL_CULTIVATION;
import static cofh.thermal.core.ThermalCore.CONFIG_MANAGER;
import static cofh.thermal.core.ThermalCore.ITEMS;
import static cofh.thermal.core.util.RegistrationHelper.seeds;
import static cofh.thermal.cultivation.init.registries.TCulIDs.*;

@EventBusSubscriber(modid = ID_THERMAL_CULTIVATION)
public class TCulCommonSetupEvents {

    private TCulCommonSetupEvents() {

    }

    @SubscribeEvent
    public static void setupVillagerTrades(final VillagerTradesEvent event) {

        if (event.getType() == VillagerProfession.FARMER) {
            Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();

            List<VillagerTrades.ItemListing> noviceTrades = trades.get(1);
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_AMARANTH), 20), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_BARLEY), 20), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_CORN), 22), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_ONION), 24), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_RADISH), 22), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_RICE), 20), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_SADIROOT), 12), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_SPINACH), 15), cloneStack(Items.EMERALD), 16, 2, 0.05F));

            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_BELL_PEPPER), 23), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_EGGPLANT), 20), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_GREEN_BEAN), 22), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_PEANUT), 18), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_STRAWBERRY), 24), cloneStack(Items.EMERALD), 16, 2, 0.05F));
            addFarmerTrade(noviceTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_TOMATO), 22), cloneStack(Items.EMERALD), 16, 2, 0.05F));

            List<VillagerTrades.ItemListing> apprenticeTrades = trades.get(2);
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_AMARANTH)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_BARLEY)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_CORN)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_FLAX)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_ONION)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_RADISH)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_RICE)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_SADIROOT)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_SPINACH)), 2), 12, 5, 0.05F));

            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_BELL_PEPPER)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_EGGPLANT)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_GREEN_BEAN)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_PEANUT)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_STRAWBERRY)), 2), 12, 5, 0.05F));
            addFarmerTrade(apprenticeTrades, new BasicItemListing(cloneStack(Items.EMERALD), cloneStack(ITEMS.get(seeds(ID_TOMATO)), 2), 12, 5, 0.05F));

            List<VillagerTrades.ItemListing> journeymanTrades = trades.get(3);
            addFarmerTrade(journeymanTrades, new BasicItemListing(cloneStack(ITEMS.get(ID_FROST_MELON), 3), cloneStack(Items.EMERALD, 1), 12, 20, 0.05F));

            List<VillagerTrades.ItemListing> expertTrades = trades.get(4);
            addFarmerTrade(expertTrades, new BasicItemListing(cloneStack(Items.MELON_SEEDS, 2), cloneStack(Items.EMERALD, 4), cloneStack(ITEMS.get(seeds(ID_FROST_MELON)), 2), 8, 15, 0.05F));
        }
    }

    @SubscribeEvent
    public static void setupWandererTrades(final WandererTradesEvent event) {

        var otherRareTrades = List.copyOf(event.getRareTrades());
        var frostMelonTrade = new BasicItemListing(cloneStack(Items.EMERALD, 4), cloneStack(ITEMS.get(seeds(ID_FROST_MELON))), 8, 1, 0.05F);
        event.getRareTrades().add((trader, random) -> {
            if (CONFIG_MANAGER.getServerSpec().isLoaded() && ThermalCoreConfig.enableWandererTrades.get()) {
                return frostMelonTrade.getOffer(trader, random);
            }
            return otherRareTrades.isEmpty() ? null : otherRareTrades.get(random.nextInt(otherRareTrades.size())).getOffer(trader, random);
        });
    }

    private static void addFarmerTrade(List<VillagerTrades.ItemListing> trades, VillagerTrades.ItemListing listing) {

        // The trade registration event can fire before the world's server config loads.
        trades.add((trader, random) -> CONFIG_MANAGER.getServerSpec().isLoaded() && ThermalCoreConfig.enableVillagerTrades.get()
                ? listing.getOffer(trader, random)
                : null);
    }

}
