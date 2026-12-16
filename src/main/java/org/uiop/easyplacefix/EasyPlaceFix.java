package org.uiop.easyplacefix;

import fi.dy.masa.litematica.gui.GuiConfigs;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.uiop.easyplacefix.Mixin.config.ConfigGuiTabAccessor;
import org.uiop.easyplacefix.config.Hotkeys;

import java.util.function.Predicate;

public class EasyPlaceFix implements ClientModInitializer {

    public static final GuiConfigs.ConfigGuiTab EASY_FIX = ConfigGuiTabAccessor.init("EASY_FIX", 6, "litematica.gui.button.config_gui.easy_fix");
    public static int screenId = 1;

    @Override
    public void onInitializeClient() {
        Hotkeys.init();
    }

    public static ItemStack findBlockInInventory(PlayerInventory inv, Predicate<Block> predicate) {
        for (int slot = 0; slot < inv.size(); slot++) {
            ItemStack stack = inv.getStack(slot);
            if (!stack.isEmpty()) {
                Block block = Block.getBlockFromItem(stack.getItem());
                if (predicate.test(block)) {
                    return stack;
                }
            }
        }
        return null;
    }

}
