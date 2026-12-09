package net.gobies.moreartifacts.client.misc;

import net.gobies.moreartifacts.mixin.EnchantmentMenuAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.EnchantmentMenu;

import java.util.ArrayList;
import java.util.List;

public class GrimoireScreenHelper {

    public static boolean isGrimoire(EnchantmentMenu menu) {
        return ((EnchantmentMenuAccessor) menu).getEnchantClue()[2] == -99;
    }

    public static List<Component> getTooltip(boolean isGrimoire, List<Component> component) {
        if (isGrimoire) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.literal("???").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));

            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && !mc.player.getAbilities().instabuild) {
                tooltip.add(Component.empty());

                if (mc.player.experienceLevel < 30) {
                    tooltip.add(Component.translatable("container.enchant.level.requirement", 30).withStyle(ChatFormatting.RED));
                } else {
                    int lapisCount = 0;
                    if (mc.player.containerMenu instanceof EnchantmentMenu menu) {
                        lapisCount = menu.getGoldCount();
                    }

                    tooltip.add(Component.translatable("container.enchant.lapis.many", 3).withStyle(lapisCount >= 3 ? ChatFormatting.GRAY : ChatFormatting.RED));
                    tooltip.add(Component.translatable("container.enchant.level.many", 3).withStyle(ChatFormatting.GRAY));
                }
            }
            return tooltip;
        }

        return component;
    }

    public static int getTextColor(boolean isGrimoire, boolean isBottomSlot, int color) {
        if (isGrimoire && isBottomSlot) {
            if (color == 0xFFFF80) {
                return 0xFF3333;
            } else if (color == 0x685E4A) {
                return 0xAA0000;
            } else if (color == 0x342F25) {
                return 0x550000;
            }
        }

        return color;
    }

    public static void getBackgroundColor(GuiGraphics graphics, boolean isGrimoire, boolean isBottomSlot, int x, int y, int v, int width, int height) {
        if (isGrimoire && isBottomSlot && width == 108 && height == 19) {
            int borderColor = 0xFF171919;
            int insideColor = (v == 204) ? 0xFF363A3A : 0xFF2A2D2D;

            graphics.fill(x, y, x + width, y + height, borderColor);
            graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, insideColor);
        }
    }
}