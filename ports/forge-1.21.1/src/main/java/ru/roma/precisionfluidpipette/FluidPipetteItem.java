package ru.roma.precisionfluidpipette;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import ru.roma.precisionfluidpipette.registry.ModItems;

public class FluidPipetteItem extends Item {
    public static final int CAPACITY = 1000;

    public FluidPipetteItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide()) {
            return;
        }
        int stored = getStoredAmount(stack);
        if (stored > 0) {
            Integer current = stack.get(DataComponents.MAX_STACK_SIZE);
            if (current == null || current != 1) {
                stack.set(DataComponents.MAX_STACK_SIZE, 1);
            }
        } else if (stack.has(DataComponents.MAX_STACK_SIZE)) {
            stack.remove(DataComponents.MAX_STACK_SIZE);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }

        UseOnContext context = new UseOnContext(player, hand, hit);
        InteractionResult result = withSplitOnFill(context, h -> tryPickupFluidBlock(context, h));
        if (result.consumesAction()) {
            return new InteractionResultHolder<>(result, player.getItemInHand(hand));
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        IFluidHandler blockHandler = getBlockHandler(level, context.getClickedPos(), context.getClickedFace());

        if (blockHandler != null) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            return withSplitOnFill(context, h -> extractFromBlock(context, blockHandler, h));
        }

        IFluidHandlerItem heldHandler = getPipetteHandler(context.getItemInHand());
        if (heldHandler == null) {
            return InteractionResult.PASS;
        }

        InteractionResult pickupResult = withSplitOnFill(context, h -> tryPickupFluidBlock(context, h));
        if (pickupResult != InteractionResult.PASS) {
            return pickupResult;
        }

        return tryPourIntoWorld(context, heldHandler);
    }

    public static boolean tryTransferOnLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
            return false;
        }

        Player player = event.getEntity();
        ItemStack stack;
        InteractionHand hand;
        if (player.getMainHandItem().is(ModItems.FLUID_PIPETTE.get())) {
            stack = player.getMainHandItem();
            hand = InteractionHand.MAIN_HAND;
        } else if (player.getOffhandItem().is(ModItems.FLUID_PIPETTE.get())) {
            stack = player.getOffhandItem();
            hand = InteractionHand.OFF_HAND;
        } else {
            return false;
        }

        if (player.isShiftKeyDown()) {
            if (getStoredAmount(stack) <= 0) {
                return false;
            }
            if (event.getLevel().isClientSide()) {
                return true;
            }
            return emptyPipette(player, stack);
        }

        if (getStoredAmount(stack) <= 0) {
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
                hand,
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
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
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

    @FunctionalInterface
    private interface FillAction {
        InteractionResult run(IFluidHandlerItem handler);
    }

    private static InteractionResult withSplitOnFill(UseOnContext context, FillAction action) {
        ItemStack original = context.getItemInHand();
        Player player = context.getPlayer();

        if (original.getCount() <= 1 || player == null) {
            IFluidHandlerItem handler = getPipetteHandler(original);
            if (handler == null) {
                return InteractionResult.PASS;
            }
            return action.run(handler);
        }

        ItemStack single = original.copyWithCount(1);
        IFluidHandlerItem tempHandler = getPipetteHandler(single);
        if (tempHandler == null) {
            return InteractionResult.PASS;
        }

        InteractionResult result = action.run(tempHandler);

        if (!context.getLevel().isClientSide()
                && result.consumesAction()
                && getStoredAmount(tempHandler) > 0) {
            ItemStack outcome = ItemUtils.createFilledResult(original, player, single, false);
            player.setItemInHand(context.getHand(), outcome);
        }
        return result;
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

    private static InteractionResult tryPickupFluidBlock(UseOnContext context, IFluidHandlerItem pipetteHandler) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        FluidState fluidState = state.getFluidState();

        if (fluidState.isEmpty() || !fluidState.isSource()) {
            return InteractionResult.PASS;
        }

        Fluid fluid = fluidState.getType();
        int stored = getStoredAmount(pipetteHandler);

        if (stored > 0) {
            FluidStack current = pipetteHandler.getFluidInTank(0);
            if (current.getFluid() != fluid) {
                sendStatus(context, Component.translatable("message.precision_fluid_pipette.cannot_mix"));
            } else {
                sendStatus(context, Component.translatable("message.precision_fluid_pipette.full"));
            }
            return InteractionResult.SUCCESS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (state.getBlock() instanceof BucketPickup pickup) {
            ItemStack result = pickup.pickupBlock(context.getPlayer(), level, pos, state);
            if (result.isEmpty()) {
                return InteractionResult.PASS;
            }
        } else if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11)) {
            return InteractionResult.PASS;
        }

        int filled = pipetteHandler.fill(new FluidStack(fluid, CAPACITY), IFluidHandler.FluidAction.EXECUTE);

        SoundEvent sound = (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA)
                ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        sendStatus(context, Component.translatable("message.precision_fluid_pipette.extracted", filled));
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult tryPourIntoWorld(UseOnContext context, IFluidHandlerItem pipetteHandler) {
        if (getStoredAmount(pipetteHandler) < CAPACITY) {
            return InteractionResult.PASS;
        }

        FluidStack stored = pipetteHandler.getFluidInTank(0);
        Fluid fluid = stored.getFluid();
        if (!(fluid instanceof FlowingFluid flowing)) {
            sendStatus(context, Component.translatable("message.precision_fluid_pipette.cannot_pour"));
            return InteractionResult.SUCCESS;
        }

        Level level = context.getLevel();
        BlockPos targetPos = context.getClickedPos().relative(context.getClickedFace());
        BlockState existing = level.getBlockState(targetPos);

        if (!existing.canBeReplaced()) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockState fluidState = flowing.getSource().defaultFluidState().createLegacyBlock();
        if (!existing.isAir()) {
            level.destroyBlock(targetPos, true);
        }
        if (!level.setBlock(targetPos, fluidState, 11)) {
            return InteractionResult.PASS;
        }

        pipetteHandler.drain(CAPACITY, IFluidHandler.FluidAction.EXECUTE);

        SoundEvent sound = (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA)
                ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
        level.playSound(null, targetPos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        sendStatus(context, Component.translatable("message.precision_fluid_pipette.poured"));
        return InteractionResult.SUCCESS;
    }

    private static boolean emptyPipette(Player player, ItemStack stack) {
        IFluidHandlerItem handler = getPipetteHandler(stack);
        if (handler == null) {
            return false;
        }
        int amount = getStoredAmount(handler);
        if (amount <= 0) {
            return false;
        }
        handler.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8F, 1.2F);
        player.displayClientMessage(Component.translatable("message.precision_fluid_pipette.emptied"), true);
        return true;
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

    private static void playTransferSound(UseOnContext context, SoundEvent sound) {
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
