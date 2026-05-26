package ru.roma.precisionfluidpipette;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import ru.roma.precisionfluidpipette.registry.ModItems;

public class FluidPipetteItem extends Item {
    public static final int CAPACITY = 1000;

    public FluidPipetteItem(Properties properties) {
        super(properties);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
        return new FluidHandlerItemStack(stack, CAPACITY);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        IFluidHandler blockHandler = getBlockHandler(level, context.getClickedPos(), context.getClickedFace());

        if (blockHandler == null) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        IFluidHandlerItem pipetteHandler = getPipetteHandler(context.getItemInHand());
        if (pipetteHandler == null) {
            return InteractionResult.PASS;
        }

        return extractFromBlock(context, blockHandler, pipetteHandler);
    }

    public static boolean tryTransferOnLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
            return false;
        }

        Player player = event.getEntity();
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(ModItems.FLUID_PIPETTE.get()) || getStoredAmount(stack) <= 0) {
            return false;
        }

        if (event.getLevel().isClientSide()) {
            return true;
        }

        IFluidHandler blockHandler = getBlockHandler(event.getLevel(), event.getPos(), event.getFace());

        if (blockHandler == null) {
            return false;
        }

        IFluidHandlerItem pipetteHandler = getPipetteHandler(stack);
        if (pipetteHandler == null) {
            return false;
        }

        UseOnContext context = new UseOnContext(
                event.getLevel(),
                player,
                InteractionHand.MAIN_HAND,
                stack,
                new BlockHitResult(Vec3.atCenterOf(event.getPos()), event.getFace(), event.getPos(), false)
        );
        return transferToBlock(context, blockHandler, pipetteHandler).consumesAction();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getStoredAmount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredAmount(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x3F8CFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        IFluidHandlerItem handler = getPipetteHandler(stack);
        if (handler == null || handler.getFluidInTank(0).isEmpty()) {
            tooltip.add(Component.translatable("item.precision_fluid_pipette.fluid_pipette.empty")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.precision_fluid_pipette.fluid_pipette.capacity", CAPACITY)
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        FluidStack fluid = handler.getFluidInTank(0);
        tooltip.add(Component.translatable(
                        "item.precision_fluid_pipette.fluid_pipette.contents",
                        fluid.getDisplayName(),
                        fluid.getAmount(),
                        CAPACITY
                ).withStyle(ChatFormatting.GRAY));
    }

    private static InteractionResult extractFromBlock(UseOnContext context, IFluidHandler blockHandler, IFluidHandlerItem pipetteHandler) {
        int freeSpace = CAPACITY - getStoredAmount(pipetteHandler);
        if (freeSpace <= 0) {
            sendStatus(context, Component.translatable("message.precision_fluid_pipette.full"));
            return InteractionResult.SUCCESS;
        }

        FluidStack simulatedDrain = blockHandler.drain(freeSpace, IFluidHandler.FluidAction.SIMULATE);
        if (simulatedDrain.isEmpty()) {
            sendStatus(context, Component.translatable("message.precision_fluid_pipette.no_fluid"));
            return InteractionResult.SUCCESS;
        }

        int fillable = pipetteHandler.fill(simulatedDrain.copy(), IFluidHandler.FluidAction.SIMULATE);
        if (fillable <= 0) {
            sendStatus(context, Component.translatable("message.precision_fluid_pipette.cannot_mix"));
            return InteractionResult.SUCCESS;
        }

        FluidStack toDrain = simulatedDrain.copy();
        toDrain.setAmount(fillable);
        FluidStack drained = blockHandler.drain(toDrain, IFluidHandler.FluidAction.EXECUTE);
        int filled = pipetteHandler.fill(drained, IFluidHandler.FluidAction.EXECUTE);

        if (filled <= 0) {
            return InteractionResult.PASS;
        }

        playTransferSound(context, SoundEvents.BUCKET_FILL);
        sendStatus(context, Component.translatable("message.precision_fluid_pipette.extracted", filled));
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult transferToBlock(UseOnContext context, IFluidHandler blockHandler, IFluidHandlerItem pipetteHandler) {
        FluidStack stored = pipetteHandler.drain(CAPACITY, IFluidHandler.FluidAction.SIMULATE);
        if (stored.isEmpty()) {
            sendStatus(context, Component.translatable("message.precision_fluid_pipette.empty"));
            return InteractionResult.SUCCESS;
        }

        int accepted = blockHandler.fill(stored.copy(), IFluidHandler.FluidAction.SIMULATE);
        if (accepted <= 0) {
            sendStatus(context, Component.translatable("message.precision_fluid_pipette.target_full"));
            return InteractionResult.SUCCESS;
        }

        FluidStack toTransfer = stored.copy();
        toTransfer.setAmount(accepted);
        int filled = blockHandler.fill(toTransfer, IFluidHandler.FluidAction.EXECUTE);
        FluidStack drained = pipetteHandler.drain(filled, IFluidHandler.FluidAction.EXECUTE);

        if (drained.isEmpty()) {
            return InteractionResult.PASS;
        }

        playTransferSound(context, SoundEvents.BUCKET_EMPTY);
        sendStatus(context, Component.translatable("message.precision_fluid_pipette.inserted", drained.getAmount()));
        return InteractionResult.SUCCESS;
    }

    private static IFluidHandlerItem getPipetteHandler(ItemStack stack) {
        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElse(null);
    }

    private static IFluidHandler getBlockHandler(Level level, BlockPos pos, Direction side) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) {
            return null;
        }
        return blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
    }

    private static int getStoredAmount(ItemStack stack) {
        IFluidHandlerItem handler = getPipetteHandler(stack);
        return handler == null ? 0 : getStoredAmount(handler);
    }

    private static int getStoredAmount(IFluidHandlerItem handler) {
        FluidStack stored = handler.getFluidInTank(0);
        return stored.isEmpty() ? 0 : stored.getAmount();
    }

    private static void sendStatus(UseOnContext context, Component message) {
        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(message, true);
        }
    }

    private static void playTransferSound(UseOnContext context, net.minecraft.sounds.SoundEvent sound) {
        context.getLevel().playSound(
                null,
                context.getClickedPos(),
                sound,
                SoundSource.PLAYERS,
                0.8F,
                1.1F
        );
    }
}
