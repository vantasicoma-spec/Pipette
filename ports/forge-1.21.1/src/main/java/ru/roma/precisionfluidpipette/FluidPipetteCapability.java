package ru.roma.precisionfluidpipette;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.roma.precisionfluidpipette.registry.ModDataComponents;

public final class FluidPipetteCapability implements ICapabilityProvider, IFluidHandlerItem {
    private final ItemStack container;
    private final LazyOptional<IFluidHandlerItem> holder = LazyOptional.of(() -> this);

    public FluidPipetteCapability(ItemStack container) {
        this.container = container;
    }

    @Override
    @NotNull
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    @NotNull
    public FluidStack getFluidInTank(int tank) {
        FluidStack stored = container.get(ModDataComponents.STORED_FLUID.get());
        return stored == null ? FluidStack.EMPTY : stored.copy();
    }

    @Override
    public int getTankCapacity(int tank) {
        return FluidPipetteItem.CAPACITY;
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return true;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return 0;
        }
        FluidStack current = getFluidInTank(0);
        if (!current.isEmpty() && !current.isFluidEqual(resource)) {
            return 0;
        }
        int space = FluidPipetteItem.CAPACITY - current.getAmount();
        int filled = Math.min(space, resource.getAmount());
        if (filled <= 0) {
            return 0;
        }
        if (action.execute()) {
            FluidStack updated = current.isEmpty() ? new FluidStack(resource, filled) : current.copy();
            if (!current.isEmpty()) {
                updated.setAmount(current.getAmount() + filled);
            }
            container.set(ModDataComponents.STORED_FLUID.get(), updated);
            container.set(DataComponents.MAX_STACK_SIZE, 1);
        }
        return filled;
    }

    @Override
    @NotNull
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        FluidStack current = getFluidInTank(0);
        if (current.isEmpty() || !current.isFluidEqual(resource)) {
            return FluidStack.EMPTY;
        }
        return drain(resource.getAmount(), action);
    }

    @Override
    @NotNull
    public FluidStack drain(int maxDrain, FluidAction action) {
        FluidStack current = getFluidInTank(0);
        if (current.isEmpty() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        int drained = Math.min(current.getAmount(), maxDrain);
        FluidStack result = new FluidStack(current, drained);
        if (action.execute()) {
            int remaining = current.getAmount() - drained;
            if (remaining <= 0) {
                container.remove(ModDataComponents.STORED_FLUID.get());
                container.remove(DataComponents.MAX_STACK_SIZE);
            } else {
                FluidStack updated = current.copy();
                updated.setAmount(remaining);
                container.set(ModDataComponents.STORED_FLUID.get(), updated);
            }
        }
        return result;
    }

    @Override
    @NotNull
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == ForgeCapabilities.FLUID_HANDLER_ITEM ? holder.cast() : LazyOptional.empty();
    }
}
