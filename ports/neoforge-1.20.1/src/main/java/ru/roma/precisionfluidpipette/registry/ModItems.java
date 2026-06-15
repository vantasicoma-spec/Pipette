package ru.roma.precisionfluidpipette.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.roma.precisionfluidpipette.FluidPipetteItem;
import ru.roma.precisionfluidpipette.PrecisionFluidPipette;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrecisionFluidPipette.MOD_ID);

    public static final RegistryObject<FluidPipetteItem> FLUID_PIPETTE = ITEMS.register(
            "fluid_pipette",
            () -> new FluidPipetteItem(new Item.Properties().stacksTo(64))
    );

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
