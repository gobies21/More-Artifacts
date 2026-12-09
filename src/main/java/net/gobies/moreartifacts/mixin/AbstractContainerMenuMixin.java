package net.gobies.moreartifacts.mixin;

import net.gobies.moreartifacts.init.MAItems;
import net.gobies.moreartifacts.item.artifacts.GrimoireItem;
import net.gobies.moreartifacts.util.CurioHandler;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

    @Shadow @Final public NonNullList<Slot> slots;

    @Inject(
            method = "removed",
            at = @At("HEAD")
    )
    private void returnDemonSlayer(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        boolean moved = false;

        for (Slot slot : this.slots) {
            if (!(slot.container instanceof Inventory) && slot.getItem().is(MAItems.DemonSlayer.get())) {
                ItemStack sword = slot.getItem().copy();
                slot.set(ItemStack.EMPTY);
                slot.setChanged();
                moved = true;

                if (serverPlayer.isDeadOrDying() || !serverPlayer.getInventory().add(sword)) {
                    ItemStack grimoire = CurioHandler.getEquippedCurio(serverPlayer, MAItems.Grimoire.get());
                    if (!grimoire.isEmpty()) {
                        GrimoireItem.storeSwordStack(sword, grimoire.getOrCreateTag());
                    }
                }
            }
        }

        if (moved) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
    }
}