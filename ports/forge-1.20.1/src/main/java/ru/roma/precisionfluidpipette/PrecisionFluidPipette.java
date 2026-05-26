package ru.roma.precisionfluidpipette;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.roma.precisionfluidpipette.registry.ModItems;

@Mod(PrecisionFluidPipette.MOD_ID)
public final class PrecisionFluidPipette {
    public static final String MOD_ID = "precision_fluid_pipette";

    public PrecisionFluidPipette() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);

        modBus.addListener(this::addCreativeTabItems);
        MinecraftForge.EVENT_BUS.addListener(this::onLeftClickBlock);
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FLUID_PIPETTE.get());
        }
    }

    private void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (FluidPipetteItem.tryTransferOnLeftClick(event)) {
            event.setCanceled(true);
            event.setUseBlock(Event.Result.DENY);
            event.setUseItem(Event.Result.DENY);
        }
    }
}
