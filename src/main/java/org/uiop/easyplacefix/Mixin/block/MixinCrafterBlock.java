package org.uiop.easyplacefix.Mixin.block;

import fi.dy.masa.litematica.world.SchematicWorldHandler;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.block.BlockState;
import net.minecraft.block.CrafterBlock;
import net.minecraft.block.entity.CrafterBlockEntity;
import net.minecraft.block.enums.Orientation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.SlotChangedStateC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.Pair;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.uiop.easyplacefix.EasyPlaceFix;
import org.uiop.easyplacefix.IBlock;
import org.uiop.easyplacefix.LookAt;
import org.uiop.easyplacefix.until.ClientTaskScheduler;
import org.uiop.easyplacefix.until.PlayerBlockAction;

@Mixin(value = CrafterBlock.class)
public class MixinCrafterBlock implements IBlock {
    @Override
    public boolean HasSleepTime(BlockState blockState) {
        Orientation orientation = blockState.get(Properties.ORIENTATION);
        Direction facing = orientation.getFacing();
        return facing != Direction.UP && facing != Direction.DOWN;
    }

    @Override
    public void firstAction(BlockState stateSchematic, BlockHitResult blockHitResult) {
        PlayerBlockAction.openScreenAction.begin();
    }

    @Override
    public Pair<LookAt, LookAt> getYawAndPitch(BlockState blockState) {

        Orientation orientation = blockState.get(Properties.ORIENTATION);
        Direction facing = orientation.getFacing();
        Direction rotation = orientation.getRotation();
        return switch (facing) {
            case UP -> switch (rotation) {
                case SOUTH -> new Pair<>(LookAt.South, LookAt.Down);
                case WEST -> new Pair<>(LookAt.West, LookAt.Down);
                case EAST -> new Pair<>(LookAt.East, LookAt.Down);
                default -> new Pair<>(LookAt.North, LookAt.Down);
            };
            case DOWN -> switch (rotation) {
                case SOUTH -> new Pair<>(LookAt.North, LookAt.Up);
                case WEST -> new Pair<>(LookAt.East, LookAt.Up);
                case EAST -> new Pair<>(LookAt.West, LookAt.Up);
                default -> new Pair<>(LookAt.South, LookAt.Up);
            };
            case SOUTH -> new Pair<>(LookAt.North, LookAt.Horizontal);
            case WEST -> new Pair<>(LookAt.East, LookAt.Horizontal);
            case EAST -> new Pair<>(LookAt.West, LookAt.Horizontal);
            case NORTH -> new Pair<>(LookAt.South, LookAt.Horizontal);
        };
    }

    @Override
    public void BlockAction(BlockState blockState, BlockHitResult blockHitResult) {
        ClientTaskScheduler.schedule(3, PlayerBlockAction.openScreenAction::finish);
        ClientPlayNetworkHandler clientPlayNetworkHandler = MinecraftClient.getInstance().getNetworkHandler();
        if (clientPlayNetworkHandler == null || SchematicWorldHandler.getSchematicWorld() == null) {
            return;
        }
        if (!(SchematicWorldHandler.getSchematicWorld()
                .getBlockEntity(blockHitResult.getBlockPos()) instanceof CrafterBlockEntity blockEntity)) {
            return;
        }
        boolean[] disabledSlots = new boolean[9];
        boolean shouldConfigure = false;
        for (int i = 0; i < 9; i++) {
            disabledSlots[i] = blockEntity.isSlotDisabled(i);
            shouldConfigure |= disabledSlots[i];
        }
        if (shouldConfigure) {
            clientPlayNetworkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, blockHitResult, 0));
            for (short slot = 0; slot < disabledSlots.length; slot++) {
                if (disabledSlots[slot]) {
                    clientPlayNetworkHandler.sendPacket(new SlotChangedStateC2SPacket(slot, EasyPlaceFix.screenId, false));
                    clientPlayNetworkHandler.sendPacket(new ClickSlotC2SPacket(
                            EasyPlaceFix.screenId,
                            1,
                            slot,
                            (byte) 0,
                            SlotActionType.PICKUP,
                            ItemStack.EMPTY,
                            Int2ObjectMaps.emptyMap()
                    ));
                }
            }
            clientPlayNetworkHandler.sendPacket(new CloseHandledScreenC2SPacket(EasyPlaceFix.screenId));
        }
    }
}