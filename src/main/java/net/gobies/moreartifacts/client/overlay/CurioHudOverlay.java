package net.gobies.moreartifacts.client.overlay;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.gobies.moreartifacts.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.FastColor;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.model.data.ModelData;
import org.lwjgl.opengl.GL11;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.List;
import java.util.Objects;

public class CurioHudOverlay {
    private static final ItemStack[] CURIO_ITEMS = new ItemStack[32];
    private static final int[] MODEL_X = new int[32];
    private static final int[] MODEL_Y = new int[32];
    private static final int[] FOIL_X = new int[32];
    private static final int[] FOIL_Y = new int[32];
    private static final PoseStack POSE = new PoseStack();

    public static final IGuiOverlay CURIO_HUD = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        if (!ClientConfig.ENABLE_CURIO_HUD.get()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.player.isSpectator() || mc.level == null) return;

        var lazyOptional = CuriosApi.getCuriosInventory(mc.player);
        if (!lazyOptional.isPresent()) return;

        int maxCurios = Math.min(ClientConfig.MAX_CURIOS.get(), 32);
        int itemCount = getEquippedCurios(lazyOptional.orElseThrow(IllegalStateException::new), maxCurios);
        if (itemCount == 0) return;

        boolean isVertical = ClientConfig.RENDER_VERTICALLY.get();
        float scale = ClientConfig.HUD_SCALE.get().floatValue();
        int spacing = ClientConfig.CURIO_SPACING.get();
        int perRow = Math.max(1, ClientConfig.CURIOS_PER_ROW.get());

        int anchorX = (screenWidth - 20) - ClientConfig.OFFSET_X.get();
        int anchorY = (screenHeight - 20) - ClientConfig.OFFSET_Y.get();

        int columns;
        if (isVertical) {
            columns = ((itemCount - 1) / perRow) + 1;
        } else {
            columns = Math.min(itemCount, perRow);
        }

        int totalWidth = Math.round((columns - 1) * spacing * scale);
        int hotbarRight = screenWidth / 2 + 91;
        if (anchorX - totalWidth < hotbarRight) return;

        boolean flipOrder = ClientConfig.FLIP_RENDER_ORDER.get();
        float step = spacing * scale;
        float iconSize = 16.0F * scale;

        ItemRenderer itemRenderer = mc.getItemRenderer();
        ItemColors itemColors = mc.getItemColors();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);

        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean isBasicSprite = false;
        int foilCount = 0;
        int modelCount = 0;

        for (int i = 0; i < itemCount; i++) {
            ItemStack stack = CURIO_ITEMS[i];
            int orderIndex = flipOrder ? i : (itemCount - 1 - i);
            int column = orderIndex % perRow;
            int row = orderIndex / perRow;
            int slotOffset = Math.round(column * step);
            int rowOffset = Math.round(row * step);

            int x = isVertical ? anchorX - rowOffset : anchorX - slotOffset;
            int y = isVertical ? anchorY - slotOffset : anchorY - rowOffset;

            BakedModel baseModel = itemRenderer.getModel(stack, mc.level, mc.player, 0);
            POSE.pushPose();
            BakedModel guiModel = baseModel.applyTransform(ItemDisplayContext.GUI, POSE, false);
            POSE.popPose();

            boolean hasFoil = stack.hasFoil();
            float depth = hasFoil ? 1.0F : 0.0F;

            if (!guiModel.isGui3d() && !guiModel.isCustomRenderer() && isBasicSprite(buffer, mc, itemColors, stack, guiModel, x, y, depth, iconSize)) {
                isBasicSprite = true;
                if (hasFoil) {
                    FOIL_X[foilCount] = x;
                    FOIL_Y[foilCount] = y;
                    foilCount++;
                }
            } else {
                CURIO_ITEMS[modelCount] = stack;
                MODEL_X[modelCount] = x;
                MODEL_Y[modelCount] = y;
                modelCount++;
            }
        }

        if (isBasicSprite) {
            BufferUploader.drawWithShader(buffer.end());
        } else {
            buffer.end().release();
        }

        if (foilCount > 0) {
            renderFoil(buffer, foilCount, iconSize);
        }

        RenderSystem.disableBlend();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableDepthTest();

        if (modelCount > 0) {
            renderModels(guiGraphics, mc, itemRenderer, modelCount, scale);
        }
    };

    private static int getEquippedCurios(ICuriosItemHandler handler, int maxCurios) {
        int count = 0;
        for (ICurioStacksHandler stacksHandler : handler.getCurios().values()) {
            IDynamicStackHandler stackHandler = stacksHandler.getStacks();
            int slots = stackHandler.getSlots();
            for (int slot = 0; slot < slots; slot++) {
                if (count >= maxCurios) return count;
                ItemStack stack = stackHandler.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    CURIO_ITEMS[count++] = stack;
                }
            }
        }
        return count;
    }

    private static void renderFoil(BufferBuilder buffer, int foilCount, float iconSize) {
        RenderSystem.depthMask(false);
        RenderSystem.depthFunc(GL11.GL_EQUAL);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, ItemRenderer.ENCHANTED_GLINT_ITEM);

        float glintOffset = (System.currentTimeMillis() % 8000L) / 8000.0F;
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int i = 0; i < foilCount; i++) {
            addGlintQuad(buffer, FOIL_X[i], FOIL_Y[i], iconSize, iconSize, glintOffset);
        }
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.defaultBlendFunc();
    }

    private static void renderModels(GuiGraphics guiGraphics, Minecraft minecraft, ItemRenderer itemRenderer, int modelCount, float scale) {
        float halfIcon = 8.0F * scale;
        float fullIcon = 16.0F * scale;

        guiGraphics.pose().pushPose();
        for (int i = 0; i < modelCount; i++) {
            ItemStack stack = CURIO_ITEMS[i];
            BakedModel model = itemRenderer.getModel(stack, minecraft.level, minecraft.player, 0);

            if (model.usesBlockLight()) {
                Lighting.setupFor3DItems();
            } else {
                Lighting.setupForFlatItems();
            }

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(MODEL_X[i] + halfIcon, MODEL_Y[i] + halfIcon, 150.0F);
            guiGraphics.pose().scale(fullIcon, -fullIcon, fullIcon);

            itemRenderer.render(stack, ItemDisplayContext.GUI, false, guiGraphics.pose(), guiGraphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
            guiGraphics.flush();
            guiGraphics.pose().popPose();
        }
        guiGraphics.pose().popPose();
        Lighting.setupFor3DItems();
    }

    private static boolean isBasicSprite(BufferBuilder buffer, Minecraft minecraft, ItemColors itemColors, ItemStack stack, BakedModel model, float x, float y, float depth, float size) {
        List<BakedQuad> quads = model.getQuads(null, null, Objects.requireNonNull(minecraft.level).random, ModelData.EMPTY, null);
        if (quads.isEmpty()) return false;

        TextureAtlasSprite lastSprite = null;
        for (BakedQuad quad : quads) {
            TextureAtlasSprite sprite = quad.getSprite();
            if (sprite == lastSprite) continue;
            if (MissingTextureAtlasSprite.getLocation().equals(sprite.contents().name())) {
                return false;
            }

            int tintIndex = quad.getTintIndex();
            int color = tintIndex >= 0 ? itemColors.getColor(stack, tintIndex) : 0xFFFFFF;
            addSpriteQuad(buffer, x, y, depth, size, size, sprite, FastColor.ARGB32.red(color), FastColor.ARGB32.green(color), FastColor.ARGB32.blue(color));
            lastSprite = sprite;
        }

        return true;
    }

    private static void addSpriteQuad(BufferBuilder buffer, float x, float y, float depth, float width, float height, TextureAtlasSprite sprite, int red, int green, int blue) {
        float x1 = x + width;
        float y1 = y + height;
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        buffer.vertex(x, y1, depth).uv(u0, v1).color(red, green, blue, 255).endVertex();
        buffer.vertex(x1, y1, depth).uv(u1, v1).color(red, green, blue, 255).endVertex();
        buffer.vertex(x1, y, depth).uv(u1, v0).color(red, green, blue, 255).endVertex();
        buffer.vertex(x, y, depth).uv(u0, v0).color(red, green, blue, 255).endVertex();
    }

    private static void addGlintQuad(BufferBuilder buffer, float x, float y, float width, float height, float offset) {
        float x1 = x + width;
        float y1 = y + height;
        float u1 = offset + 0.5F;
        float v1 = offset + 0.5F;

        buffer.vertex(x, y1, (float) 1.0).uv(offset, v1).endVertex();
        buffer.vertex(x1, y1, (float) 1.0).uv(u1, v1).endVertex();
        buffer.vertex(x1, y, (float) 1.0).uv(u1, offset).endVertex();
        buffer.vertex(x, y, (float) 1.0).uv(offset, offset).endVertex();
    }
}