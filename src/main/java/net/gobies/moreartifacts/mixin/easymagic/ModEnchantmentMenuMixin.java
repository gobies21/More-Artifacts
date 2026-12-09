package net.gobies.moreartifacts.mixin.easymagic;

import fuzs.easymagic.world.inventory.ModEnchantmentMenu;
import net.gobies.moreartifacts.client.misc.GrimoireMenuHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModEnchantmentMenu.class)
public abstract class ModEnchantmentMenuMixin {

    @Shadow @Final private Container enchantSlots;
    @Shadow @Final private ContainerLevelAccess access;
    @Shadow @Final private Player player;
    @Shadow @Final private DataSlot enchantmentSeed;


    @Shadow public abstract void slotsChanged(Container inventory);

    @Inject(
            method = "slotsChanged",
            at = @At("TAIL")
    )
    private void rollGrimoire(Container inventory, CallbackInfo ci) {
        if (inventory != this.enchantSlots) return;
        EnchantmentMenu menu = (EnchantmentMenu) (Object) this;
        GrimoireMenuHelper.rollGrimoire(menu, this.player, this.enchantSlots, this.access, this.enchantmentSeed);

        if (GrimoireMenuHelper.isGrimoireSelection(menu, 2)) {
            menu.broadcastChanges();
        }
    }

    @Inject(
            method = "clickMenuButton",
            at = @At("HEAD"),
            cancellable = true
    )
    private void createGrimoire(Player player, int data, CallbackInfoReturnable<Boolean> cir) {
        EnchantmentMenu menu = (EnchantmentMenu) (Object) this;
        if (!GrimoireMenuHelper.isGrimoireSelection(menu, data)) return;

        ItemStack catalyst = this.enchantSlots.getItem(1);
        boolean creative = player.getAbilities().instabuild;

        if (!creative && (catalyst.isEmpty() || catalyst.getCount() < 3 || player.experienceLevel < 30)) {
            cir.setReturnValue(false);
            return;
        }

        boolean created = GrimoireMenuHelper.createGrimoire(menu, player, this.enchantSlots, this.access, this.enchantmentSeed);

        if (created) {
            if (!creative) {
                catalyst.shrink(3);
                if (catalyst.isEmpty()) this.enchantSlots.setItem(1, ItemStack.EMPTY);
            }

            this.enchantSlots.setChanged();
            this.slotsChanged(this.enchantSlots);
        }

        cir.setReturnValue(true);
    }
}