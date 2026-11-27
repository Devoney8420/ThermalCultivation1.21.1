package cofh.thermal.cultivation.common.event;

import cofh.thermal.cultivation.common.item.WateringCanItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import static cofh.lib.util.constants.ModIds.ID_THERMAL_CULTIVATION;

@EventBusSubscriber(modid = ID_THERMAL_CULTIVATION)
public class TCulCommonEvents {

    @SubscribeEvent
    public static void handleTickEndEvent(LevelTickEvent.Post event) {

        if (event.getLevel() instanceof ServerLevel level) {
            WateringCanItem.growPlants(level);
        }
    }

}
