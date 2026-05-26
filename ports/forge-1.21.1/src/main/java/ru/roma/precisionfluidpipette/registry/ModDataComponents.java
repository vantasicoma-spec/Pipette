package ru.roma.precisionfluidpipette.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.roma.precisionfluidpipette.PrecisionFluidPipette;

public final class ModDataComponents {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, PrecisionFluidPipette.MOD_ID);

    public static final RegistryObject<DataComponentType<FluidStack>> STORED_FLUID = COMPONENTS.register(
            "stored_fluid",
            () -> DataComponentType.<FluidStack>builder()
                    .persistent(FluidStack.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(FluidStack.CODEC))
                    .build()
    );

    private ModDataComponents() {
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
    }
}
