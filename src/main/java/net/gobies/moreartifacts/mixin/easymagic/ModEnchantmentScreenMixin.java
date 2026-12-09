package net.gobies.moreartifacts.mixin.easymagic;

import fuzs.easymagic.client.gui.screens.inventory.ModEnchantmentScreen;
import net.gobies.moreartifacts.client.misc.GrimoireScreenHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ModEnchantmentScreen.class)
public abstract class ModEnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {
    @Shadow
    protected abstract int getEnchantingSlot(int mouseX, int mouseY);

    public ModEnchantmentScreenMixin(EnchantmentMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Unique
    private int moreArtifacts$mouseX;

    @Unique
    private int moreArtifacts$mouseY;

    @Unique
    private boolean moreArtifacts$isGrimoire;

    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void captureGrimoire(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        this.moreArtifacts$isGrimoire = GrimoireScreenHelper.isGrimoire(this.menu);
        this.moreArtifacts$mouseX = mouseX;
        this.moreArtifacts$mouseY = mouseY;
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
        boolean isBottomSlot = this.getEnchantingSlot(this.moreArtifacts$mouseX, this.moreArtifacts$mouseY) == 2;
        return GrimoireScreenHelper.getTooltip(this.moreArtifacts$isGrimoire && isBottomSlot, tooltip);
    }

    @Redirect(
            method = "renderVanillaBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawWordWrap(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/FormattedText;IIII)V"
            )
    )
    private void alterTextColor(GuiGraphics graphics, Font pFont, FormattedText pText, int pX, int pY, int pLineWidth, int pColor) {
        pColor = GrimoireScreenHelper.getTextColor(this.moreArtifacts$isGrimoire, pY >= this.topPos + 50, pColor);
        graphics.drawWordWrap(pFont, pText, pX, pY, pLineWidth, pColor);
    }

    @Redirect(
            method = "renderVanillaBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"
            )
    )
    private void alterBackgroundColor(GuiGraphics graphics, ResourceLocation pAtlasLocation, int pX, int pY, int pUOffset, int pVOffset, int pUWidth, int pVHeight) {
        graphics.blit(pAtlasLocation, pX, pY, pUOffset, pVOffset, pUWidth, pVHeight);
        GrimoireScreenHelper.getBackgroundColor(graphics, GrimoireScreenHelper.isGrimoire(this.menu), pY == this.topPos + 52, pX, pY, pVOffset, pUWidth, pVHeight);
    }
}