package de.mxrlon.mixin;

import de.mxrlon.Config;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class GameModeMixin {
    // Q im Inventar und Ablegen ausserhalb des Fensters
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void mxrlon$click(int containerId, int slot, int button, ClickType type, Player player, CallbackInfo ci) {
        var menu = player.containerMenu;
        ItemStack stack = ItemStack.EMPTY;
        if (type == ClickType.THROW && slot >= 0 && slot < menu.slots.size()) stack = menu.getSlot(slot).getItem();
        else if (type == ClickType.PICKUP && slot == -999) stack = menu.getCarried();
        if (!de.mxrlon.Unlock.bypass && Config.isProtected(stack)) ci.cancel();
    }

    @Inject(method = "handleCreativeModeItemDrop", at = @At("HEAD"), cancellable = true)
    private void mxrlon$creativeDrop(ItemStack stack, CallbackInfo ci) {
        if (Config.isProtected(stack)) ci.cancel();
    }
}
