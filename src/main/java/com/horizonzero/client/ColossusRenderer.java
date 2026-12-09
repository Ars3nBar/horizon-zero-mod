package com.horizonzero.client;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class ColossusRenderer extends EntityRenderer<BaseColossusEntity> {
    private final BlockRenderManager blockRenderManager;

    private static final BlockState DARK_BODY = Blocks.BLACKSTONE.getDefaultState();
    private static final BlockState OBSIDIAN_BODY = Blocks.OBSIDIAN.getDefaultState();
    private static final BlockState METAL_BODY = Blocks.NETHERITE_BLOCK.getDefaultState();
    private static final BlockState STONE_BODY = Blocks.DEEPSLATE.getDefaultState();
    private static final BlockState RED_EYE = Blocks.REDSTONE_BLOCK.getDefaultState();
    private static final BlockState GLOW_CORE = Blocks.SEA_LANTERN.getDefaultState();

    public ColossusRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.blockRenderManager = ctx.getBlockRenderManager();
    }

    @Override
    public void render(BaseColossusEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        int type = entity.getVisualType();
        int fullBright = 15728880; // Чтобы силуэты и глаза читались сквозь туман

        switch (type) {
            case 1 -> renderWanderer(matrices, vertexConsumers, fullBright);       // Скиталец (320м)
            case 2 -> renderZenithEye(matrices, vertexConsumers, fullBright, entity.age); // Тарелка НЛО
            case 3 -> renderSilentIdol(matrices, vertexConsumers, fullBright);     // Истукан (260м)
            case 4 -> renderVoidArk(matrices, vertexConsumers, fullBright);        // Перевёрнутая пирамида
            case 5 -> renderAbyssBeacon(matrices, vertexConsumers, fullBright);    // Маяк Бездны (420м)
            case 6 -> renderSkyLeviathan(matrices, vertexConsumers, fullBright, entity.age); // Левиафан
            case 7 -> renderPerimeterKeeper(matrices, vertexConsumers, fullBright);// Длиннорукий (290м)
            case 8 -> renderSilenceSphere(matrices, vertexConsumers, fullBright);  // Сфера Тишины (120м)
            case 9 -> renderSpire(matrices, vertexConsumers, fullBright);          // Шпиль (650м)
            default -> renderEntityZero(matrices, vertexConsumers, fullBright);    // Сущность-0 (500м)
        }

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void drawBox(MatrixStack matrices, VertexConsumerProvider vc, BlockState state, float x, float y, float z, float sx, float sy, float sz, int light) {
        matrices.push();
        matrices.translate(x - sx / 2f, y, z - sz / 2f);
        matrices.scale(sx, sy, sz);
        this.blockRenderManager.renderBlockAsEntity(state, matrices, vc, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    // 1. Скиталец: 4 гигантские тонкие опоры + массивный корпус на высоте 240 блоков
    private void renderWanderer(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, DARK_BODY, -12, 0, -12, 3, 240, 3, l);
        drawBox(m, vc, DARK_BODY, 12, 0, -12, 3, 240, 3, l);
        drawBox(m, vc, DARK_BODY, -12, 0, 12, 3, 240, 3, l);
        drawBox(m, vc, DARK_BODY, 12, 0, 12, 3, 240, 3, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 240, 0, 34, 45, 34, l);
        drawBox(m, vc, DARK_BODY, 0, 285, 0, 18, 35, 18, l);
        drawBox(m, vc, RED_EYE, 0, 295, 9.5f, 8, 6, 1, l);
    }

    // 2. Око Зенита: огромная летающая тарелка диаметром 120 блоков с прожектором
    private void renderZenithEye(MatrixStack m, VertexConsumerProvider vc, int l, int age) {
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 0.4f));
        drawBox(m, vc, METAL_BODY, 0, 10, 0, 120, 10, 120, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 20, 0, 65, 14, 65, l);
        drawBox(m, vc, DARK_BODY, 0, 34, 0, 30, 10, 30, l);
        drawBox(m, vc, GLOW_CORE, 0, 6, 0, 24, 4, 24, l);
        m.pop();
    }

    // 3. Безмолвный Истукан: монолитная статуя высотой 260 блоков
    private void renderSilentIdol(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, STONE_BODY, 0, 0, 0, 38, 190, 26, l);
        drawBox(m, vc, STONE_BODY, 0, 190, 0, 30, 70, 30, l);
        drawBox(m, vc, DARK_BODY, -7, 230, 15.2f, 5, 8, 1, l);
        drawBox(m, vc, DARK_BODY, 7, 230, 15.2f, 5, 8, 1, l);
    }

    // 4. Ковчег Пустоты: перевёрнутая ступенчатая пирамида в небе
    private void renderVoidArk(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, OBSIDIAN_BODY, 0, 0, 0, 20, 25, 20, l);
        drawBox(m, vc, DARK_BODY, 0, 25, 0, 50, 30, 50, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 55, 0, 85, 35, 85, l);
        drawBox(m, vc, METAL_BODY, 0, 90, 0, 125, 35, 125, l);
    }

    // 5. Маяк Бездны: башня-существо высотой 420 блоков с красным глазом
    private void renderAbyssBeacon(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, DARK_BODY, 0, 0, 0, 26, 360, 26, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 360, 0, 38, 45, 38, l);
        drawBox(m, vc, RED_EYE, 0, 375, 0, 40, 16, 40, l);
    }

    // 6. Небесный Левиафан: длинный сегментированный силуэт в облаках
    private void renderSkyLeviathan(MatrixStack m, VertexConsumerProvider vc, int l, int age) {
        for (int i = 0; i < 8; i++) {
            float wave = (float) Math.sin(age * 0.04 + i * 0.7) * 8f;
            float size = 28f - i * 2.2f;
            drawBox(m, vc, OBSIDIAN_BODY, wave, 15f, -i * 26f, size, size * 0.8f, 22f, l);
        }
    }

    // 7. Хранитель Периметра: высокий гуманоид с руками до самой земли
    private void renderPerimeterKeeper(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, DARK_BODY, -6, 0, 0, 4, 150, 4, l);
        drawBox(m, vc, DARK_BODY, 6, 0, 0, 4, 150, 4, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 150, 0, 22, 105, 14, l);
        drawBox(m, vc, DARK_BODY, -15, 5, 0, 4, 245, 4, l); // Левая рука почти до земли
        drawBox(m, vc, DARK_BODY, 15, 5, 0, 4, 245, 4, l);  // Правая рука почти до земли
        drawBox(m, vc, OBSIDIAN_BODY, 0, 255, 0, 16, 35, 16, l);
    }

    // 8. Сфера Тишины: колоссальный чёрный шар диаметром 120 блоков
    private void renderSilenceSphere(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, OBSIDIAN_BODY, 0, 10, 0, 80, 100, 80, l);
        drawBox(m, vc, DARK_BODY, 0, 20, 0, 105, 80, 105, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 30, 0, 120, 60, 120, l);
    }

    // 9. Шпиль: тонкая игла высотой 650 блоков в стратосферу
    private void renderSpire(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, OBSIDIAN_BODY, 0, 0, 0, 18, 250, 18, l);
        drawBox(m, vc, DARK_BODY, 0, 250, 0, 11, 220, 11, l);
        drawBox(m, vc, METAL_BODY, 0, 470, 0, 5, 180, 5, l);
    }

    // 10. Сущность-0: финальный колосс высотой 500 блоков с короной и светящимся ядром
    private void renderEntityZero(MatrixStack m, VertexConsumerProvider vc, int l) {
        drawBox(m, vc, DARK_BODY, -12, 0, 0, 8, 240, 8, l);
        drawBox(m, vc, DARK_BODY, 12, 0, 0, 8, 240, 8, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 240, 0, 42, 180, 26, l);
        drawBox(m, vc, RED_EYE, 0, 330, 13.5f, 14, 24, 1, l);
        drawBox(m, vc, DARK_BODY, -28, 120, 0, 7, 290, 7, l);
        drawBox(m, vc, DARK_BODY, 28, 120, 0, 7, 290, 7, l);
        drawBox(m, vc, OBSIDIAN_BODY, 0, 420, 0, 28, 80, 28, l);
        drawBox(m, vc, RED_EYE, 0, 465, 14.5f, 18, 10, 1, l);
    }

    @Override
    public Identifier getTexture(BaseColossusEntity entity) {
        return Identifier.ofVanilla("textures/block/blackstone.png");
    }
}
