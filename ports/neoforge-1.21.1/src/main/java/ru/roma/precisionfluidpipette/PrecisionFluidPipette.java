package ru.roma.precisionfluidpipette;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.common.util.TriState;
import ru.roma.precisionfluidpipette.registry.ModDataComponents;
import ru.roma.precisionfluidpipette.registry.ModItems;

@Mod(PrecisionFluidPipette.MOD_ID)
public final class PrecisionFluidPipette {
    public static final String MOD_ID = "precision_fluid_pipette";

    public PrecisionFluidPipette(IEventBus modBus) {
        ModDataComponents.register(modBus);
        ModItems.register(modBus);

        modBus.addListener(this::registerCapabilities);
        modBus.addListener(this::addCreativeTabItems);
        NeoForge.EVENT_BUS.addListener(this::onLeftClickBlock);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, context) -> new FluidHandlerItemStack(ModDataComponents.STORED_FLUID, stack, FluidPipetteItem.CAPACITY),
                ModItems.FLUID_PIPETTE.get()
        );
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FLUID_PIPETTE.get());
        }
    }

    private void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (FluidPipetteItem.tryTransferOnLeftClick(event)) {
            event.setCanceled(true);
            event.setUseBlock(TriState.FALSE);
            event.setUseItem(TriState.FALSE);
        }
    }
}
