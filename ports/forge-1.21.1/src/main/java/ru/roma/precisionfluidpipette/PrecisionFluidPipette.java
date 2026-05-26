package ru.roma.precisionfluidpipette;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.roma.precisionfluidpipette.registry.ModDataComponents;
import ru.roma.precisionfluidpipette.registry.ModItems;

@Mod(PrecisionFluidPipette.MOD_ID)
public final class PrecisionFluidPipette {
    public static final String MOD_ID = "precision_fluid_pipette";
    private static final ResourceLocation CAPABILITY_KEY = ResourceLocation.fromNamespaceAndPath(MOD_ID, "fluid_handler");

    public PrecisionFluidPipette() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModDataComponents.register(modBus);
        ModItems.register(modBus);

        modBus.addListener(this::addCreativeTabItems);
        MinecraftForge.EVENT_BUS.addListener(this::attachItemCapabilities);
        MinecraftForge.EVENT_BUS.addListener(this::onLeftClickBlock);
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FLUID_PIPETTE.get());
        }
    }

    private void attachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (stack.is(ModItems.FLUID_PIPETTE.get())) {
            event.addCapability(CAPABILITY_KEY, new FluidPipetteCapability(stack));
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
