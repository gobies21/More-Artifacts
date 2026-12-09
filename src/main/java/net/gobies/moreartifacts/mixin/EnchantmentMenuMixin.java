package net.gobies.moreartifacts.mixin;

import net.gobies.moreartifacts.client.misc.GrimoireMenuHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {

    @Shadow
    @Final
    private Container enchantSlots;
    @Shadow
    @Final
    private ContainerLevelAccess access;
    @Shadow
    @Final
    private DataSlot enchantmentSeed;

    @Unique
    private Player moreArtifacts$player;

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("TAIL")
    )
    private void capturePlayer(int containerId, Inventory playerInventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.moreArtifacts$player = playerInventory.player;
    }

    @Inject(
            method = "slotsChanged",
            at = @At("TAIL")
    )
    private void rollGrimoire(Container container, CallbackInfo ci) {
        if (container != this.enchantSlots) return;
        GrimoireMenuHelper.rollGrimoire((EnchantmentMenu) (Object) this, this.moreArtifacts$player, this.enchantSlots, this.access, this.enchantmentSeed);
    }

    @Inject(
            method = "clickMenuButton",
            at = @At("HEAD"),
            cancellable = true
    )
    private void createGrimoire(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        EnchantmentMenu menu = (EnchantmentMenu) (Object) this;
        if (!GrimoireMenuHelper.isGrimoireSelection(menu, id)) return;

        ItemStack itemCost = this.enchantSlots.getItem(1);
        boolean creative = player.getAbilities().instabuild;

        if (!creative && (itemCost.isEmpty() || itemCost.getCount() < 3 || player.experienceLevel < 30)) {
            cir.setReturnValue(false);
            return;
        }

        boolean created = GrimoireMenuHelper.createGrimoire(menu, player, this.enchantSlots, this.access, this.enchantmentSeed);

        if (created) {
            if (!creative) {
                itemCost.shrink(3);
                if (itemCost.isEmpty()) this.enchantSlots.setItem(1, ItemStack.EMPTY);
            }

            this.enchantSlots.setChanged();
            menu.slotsChanged(this.enchantSlots);
        }

        cir.setReturnValue(true);
    }
}