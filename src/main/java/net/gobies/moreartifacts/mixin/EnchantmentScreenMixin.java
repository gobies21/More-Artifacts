package net.gobies.moreartifacts.mixin;

import net.gobies.moreartifacts.client.misc.GrimoireScreenHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {
    public EnchantmentScreenMixin(EnchantmentMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Unique
    private boolean moreArtifacts$isGrimoire;

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/Enchantment;byId(I)Lnet/minecraft/world/item/enchantment/Enchantment;"
            )
    )
    private Enchantment captureClue(int id) {
        this.moreArtifacts$isGrimoire = id == -99;
        return Enchantment.byId(id);
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"
            ),
            index = 1
    )
    private List<Component> modifyTooltip(List<Component> tooltip) {
        return GrimoireScreenHelper.getTooltip(this.moreArtifacts$isGrimoire, tooltip);
    }

    @Redirect(
            method = "renderBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawWordWrap(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/FormattedText;IIII)V"
            )
    )
    private void alterTextColor(GuiGraphics graphics, Font font, FormattedText text, int x, int y, int width, int color) {
        int newColor = GrimoireScreenHelper.getTextColor(GrimoireScreenHelper.isGrimoire(this.menu), y >= this.topPos + 50, color);
        graphics.drawWordWrap(font, text, x, y, width, newColor);
    }

    @Redirect(
            method = "renderBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"
            )
    )
    private void alterBackgroundColor(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        graphics.blit(texture, x, y, u, v, width, height);
        GrimoireScreenHelper.getBackgroundColor(graphics, GrimoireScreenHelper.isGrimoire(this.menu), y == this.topPos + 52, x, y, v, width, height);
    }
}