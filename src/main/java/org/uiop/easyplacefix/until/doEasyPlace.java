package org.uiop.easyplacefix.until;

import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.litematica.util.EntityUtils;
import fi.dy.masa.litematica.util.RayTraceUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Pair;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.uiop.easyplacefix.IBlock;
import org.uiop.easyplacefix.IClientPlayerInteractionManager;
import org.uiop.easyplacefix.LookAt;
import org.uiop.easyplacefix.data.LoosenModeData;
import org.uiop.easyplacefix.data.RelativeBlockHitResult;

import java.util.List;
import java.util.function.Predicate;

import static fi.dy.masa.litematica.util.InventoryUtils.findSlotWithBoxWithItem;
import static fi.dy.masa.litematica.util.InventoryUtils.setPickedItemToHand;
import static fi.dy.masa.litematica.util.WorldUtils.getValidBlockRange;
import static fi.dy.masa.litematica.util.WorldUtils.isPositionWithinRangeOfSchematicRegions;
import static org.uiop.easyplacefix.EasyPlaceFix.findBlockInInventory;
import static org.uiop.easyplacefix.config.easyPlacefixConfig.*;
import static org.uiop.easyplacefix.until.PlayerBlockAction.useItemOnAction.*;

public class doEasyPlace {

    public static boolean isSchematicBlock(BlockPos pos) {
        SchematicPlacementManager schematicPlacementManager = DataManager.getSchematicPlacementManager();
        if (schematicPlacementManager == null) {
            return false;
        }
        List<SchematicPlacementManager.PlacementPart> allPlacementsTouchingChunk
                = schematicPlacementManager.getAllPlacementsTouchingChunk(pos);
        if (allPlacementsTouchingChunk == null) {
            return false;
        }
        for (SchematicPlacementManager.PlacementPart placementPart : allPlacementsTouchingChunk) {
            if (placementPart.getBox().containsPos(pos)) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack findLoosenModeStack() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return null;
        }
        for (int i = 0; i < MinecraftClient.getInstance().player.getInventory().size(); i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                if (LoosenModeData.contains(stack.getItem())) {
                    return stack.copy();
                }
            }
        }
        return null;
    }

    public static ItemStack loosenMode(ItemStack stack, BlockState stateSchema) {
        if (stack == null && LOOSEN_MODE.getBooleanValue()) {
            if (!EntityUtils.isCreativeMode(MinecraftClient.getInstance().player)) {
                Block replacedBlock = stateSchema.getBlock();
                Predicate<Block> predicate = null;
                if (replacedBlock instanceof WallBlock)
                    predicate = block -> block instanceof WallBlock;
                else if (replacedBlock instanceof FenceGateBlock)
                    predicate = block -> block instanceof FenceGateBlock;
                else if (replacedBlock instanceof TrapdoorBlock)
                    predicate = block -> block instanceof TrapdoorBlock;
                else if (replacedBlock instanceof CoralFanBlock)
                    predicate = block -> block instanceof CoralFanBlock;
                ItemStack stack1 = null;
                if (predicate != null) {
                    PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
                    stack1 = findBlockInInventory(playerInventory, predicate);
                }
                if (stack1 == null) {
                    return findLoosenModeStack();
                }
                return stack1;

            }


        }
        return stack;
    }

    public static ActionResult doEasyPlace2(MinecraftClient mc, RayTraceUtils.RayTraceWrapper traceWrapper) {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null
                || traceWrapper == null || traceWrapper.getBlockHitResult() == null) {
            return ActionResult.PASS;
        }

        BlockHitResult trace = traceWrapper.getBlockHitResult();
        World schematicWorld = SchematicWorldHandler.getSchematicWorld();
        if (schematicWorld == null) {
            return ActionResult.PASS;
        }
        BlockPos pos = trace.getBlockPos();

        if (isPlacementCooling(pos)) return ActionResult.FAIL;
        BlockState stateClient = mc.world.getBlockState(pos);
        BlockState stateSchematic = schematicWorld.getBlockState(pos);
        ActionResult isTermination = ((IBlock) stateClient.getBlock()).isWorldTermination(pos, stateSchematic, stateClient);
        if (isTermination != null) return isTermination;
        isTermination = ((IBlock) stateSchematic.getBlock()).isSchemaTermination(pos, stateSchematic, stateClient);
        if (isTermination != null) return isTermination;


        HitResult traceVanilla = RayTraceUtils.getRayTraceFromEntity(mc.world, mc.player, false, getValidBlockRange(mc));
        if (traceVanilla.getType() == HitResult.Type.ENTITY) {
            return ActionResult.PASS;
        }
        if (traceWrapper.getHitType() == RayTraceUtils.RayTraceWrapper.HitType.SCHEMATIC_BLOCK) {

            Item placementItem = ((IBlock) stateSchematic.getBlock()).getItemForBlockState(stateSchematic);
            if (placementItem == null) {
                return ActionResult.FAIL;
            }
            ItemStack stack = new ItemStack(placementItem);
            if (!stack.isEmpty()) {

                if (stateSchematic == mc.world.getBlockState(pos))
                {
                    return ActionResult.FAIL;
                }
                if (!stateClient.canReplace(
                        new ItemPlacementContext(
                                MinecraftClient.getInstance().player,
                                Hand.MAIN_HAND,
                                stack,
                                trace
                        ))
                ) return ActionResult.FAIL;


                ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                ClientPlayerEntity player = mc.player;
                World clientWorld = mc.world;

                ItemStack itemStack2 = loosenMode(searchItem(mc, stack), stateSchematic);
                if (itemStack2 == null) {
                    return ActionResult.FAIL;
                }

                Block block = stateSchematic.getBlock();
                Pair<RelativeBlockHitResult, Integer> hitResultAndCount =
                        ((IBlock) block).getHitResult(
                                stateSchematic,
                                trace.getBlockPos(),
                                stateClient
                        );

                if (hitResultAndCount == null || hitResultAndCount.getLeft() == null
                        || hitResultAndCount.getRight() == null || hitResultAndCount.getRight() < 1) {
                    return ActionResult.FAIL;
                }
                RelativeBlockHitResult offsetBlockHitResult = hitResultAndCount.getLeft();
                int interactionCount = hitResultAndCount.getRight();
                boolean isPiston = stateSchematic.getBlock() instanceof PistonBlock;
                Pair<LookAt, LookAt> yawAndPitch =
                        ((IBlock) block).getYawAndPitch(stateSchematic);
                boolean hasSleep = ((IBlock) block).HasSleepTime(stateSchematic);

                ClientTaskScheduler.schedule(hasSleep ? 2 : 1, () -> {
                    if (mc.player != player || mc.world != clientWorld
                            || mc.interactionManager != interactionManager) {
                        return;
                    }
                    IBlock blockBehavior = (IBlock) block;
                    try {
                        if (yawAndPitch != null) {
                            PlayerRotationAction.setServerBoundPlayerRotation(
                                    yawAndPitch.getLeft().Value(),
                                    yawAndPitch.getRight().Value()
                            );
                        }
                        pickItem(mc, itemStack2);
                        ((IClientPlayerInteractionManager) interactionManager).syn();
                        try {
                            blockBehavior.firstAction(stateSchematic, trace);
                            if (isPiston) {
                                preparePistonPlacement(stateSchematic);
                            }
                            interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, offsetBlockHitResult);
                            mc.player.swingHand(Hand.MAIN_HAND);
                            for (int i = 1; i < interactionCount; i++) {
                                interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, trace);
                                mc.player.swingHand(Hand.MAIN_HAND);
                            }
                        } finally {
                            blockBehavior.afterAction(stateSchematic, trace);
                        }
                        blockBehavior.BlockAction(stateSchematic, trace);
                    } finally {
                        if (isPiston) {
                            consumePistonPlacement();
                        }
                        if (yawAndPitch != null && CLIENT_ROTATION_REVERT.getBooleanValue()) {
                            PlayerRotationAction.restRotation();
                        }
                    }
                });


            }


            return ActionResult.SUCCESS;

        }
        if (placementRestrictionInEffect(pos)) return ActionResult.FAIL;
        return ActionResult.PASS;
    }

    public static ItemStack searchItem(MinecraftClient mc, ItemStack stack) {
        if (mc.player != null && mc.interactionManager != null && mc.world != null) {
            if (!stack.isEmpty()) {
                PlayerInventory inv = mc.player.getInventory();
                stack = stack.copy();
                if (EntityUtils.isCreativeMode(mc.player)) {
                    return stack;
                } else {
                    int slot;
                    if (IGNORE_NBT.getBooleanValue()) {
                        slot = getSlotWithStackWithOutNbt(stack, inv);
                    } else {
                        slot = inv.getSlotWithStack(stack);
                    }

                    if (slot != -1) {
                        return inv.getStack(slot);
                    } else if (slot == -1 && Configs.Generic.PICK_BLOCK_SHULKERS.getBooleanValue()) {
                        slot = findSlotWithBoxWithItem(mc.player.playerScreenHandler, stack, false);
                        if (slot != -1) {
                            pickItem(mc, mc.player.playerScreenHandler.slots.get(slot).getStack());
                            return null;
                        }
                    }
                }
            }

        }
        return null;

    }

    public static int getSlotWithStackWithOutNbt(ItemStack stack, PlayerInventory inv) {
        for (int i = 0; i < inv.size(); ++i) {
            if (!inv.getStack(i).isEmpty() && ItemStack.areItemsEqual(stack, inv.getStack(i))) {
                return i;
            }
        }

        return -1;
    }

    public static void pickItem(MinecraftClient mc, ItemStack stack) {

        if (EntityUtils.isCreativeMode(mc.player)) {
            setPickedItemToHand(stack, mc);
            mc.interactionManager.clickCreativeStack(
                    mc.player.getStackInHand(Hand.MAIN_HAND),
                    36 + mc.player.getInventory().selectedSlot
            );
        } else {
            setPickedItemToHand(stack, mc);
        }
    }

    private static boolean placementRestrictionInEffect(BlockPos pos) {
        return isPositionWithinRangeOfSchematicRegions(pos, 2);
    }
}
