package ru.roma.precisionfluidpipette.registry;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.roma.precisionfluidpipette.FluidPipetteItem;
import ru.roma.precisionfluidpipette.PrecisionFluidPipette;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PrecisionFluidPipette.MOD_ID);

    public static final DeferredItem<FluidPipetteItem> FLUID_PIPETTE = ITEMS.registerItem(
            "fluid_pipette",
            FluidPipetteItem::new,
            new Item.Properties()
                    .stacksTo(64)
    );

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
