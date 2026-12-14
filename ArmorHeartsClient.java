package com.voidvortex.armorhearts;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;

public class ArmorHeartsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerEntity player = client.player;
            if (player == null || player.isCreative() || player.isSpectator()) return;

            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();

            // Координаты прямо над красными жизнями (слева)
            int startX = screenWidth / 2 - 91;
            int startY = screenHeight - 49;

            int totalArmorPoints = 0;
            int minHitsLeft = Integer.MAX_VALUE;
            int mainColor = 0xFFFFFFFF;

            EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.getItem() instanceof ArmorItem armor) {
                    int protection = armor.getProtection();
                    // Учитываем текущий износ брони
                    float durabilityRatio = 1.0f - ((float) stack.getDamage() / stack.getMaxDamage());
                    totalArmorPoints += Math.ceil(protection * durabilityRatio);

                    // Считаем сколько ударов еще выдержит самая слабая вещь
                    int remainingDurability = stack.getMaxDamage() - stack.getDamage();
                    int hits = Math.max(1, remainingDurability / 2);
                    if (hits < minHitsLeft) minHitsLeft = hits;

                    // Выбираем цвет сердечек по материалу брони
                    ArmorMaterial mat = armor.getMaterial();
                    if (mat == ArmorMaterials.NETHERITE) mainColor = 0xFF9D00FF; // Незерит (фиолетовый)
                    else if (mat == ArmorMaterials.DIAMOND && mainColor != 0xFF9D00FF) mainColor = 0xFF00E5FF; // Алмаз (голубой)
                    else if (mat == ArmorMaterials.IRON && mainColor == 0xFFFFFFFF) mainColor = 0xFFE0E0E0; // Железо (стальной)
                    else if (mat == ArmorMaterials.GOLD && mainColor == 0xFFFFFFFF) mainColor = 0xFFFFD700; // Золото (желтый)
                    else if (mat == ArmorMaterials.LEATHER && mainColor == 0xFFFFFFFF) mainColor = 0xFFA0522D; // Кожа (коричневый)
                }
            }

            if (totalArmorPoints <= 0) return;

            // Рисуем цветные сердечки защиты (1 сердце = 2 единицы брони)
            int heartsCount = (int) Math.ceil(totalArmorPoints / 2.0);
            for (int i = 0; i < Math.min(heartsCount, 10); i++) {
                int x = startX + i * 8;
                drawMiniHeart(context, x, startY, mainColor);
            }

            // Показываем точный остаток ударов до поломки брони
            if (minHitsLeft != Integer.MAX_VALUE) {
                String text = "§f[" + minHitsLeft + " уд.]";
                context.drawTextWithShadow(client.textRenderer, text, startX + Math.min(heartsCount, 10) * 8 + 4, startY, 0xFFFFFF);
            }
        });
    }

    private void drawMiniHeart(DrawContext ctx, int x, int y, int color) {
        // Темная обводка сердечка 7x7
        ctx.fill(x + 1, y, x + 3, y + 1, 0xFF111111);
        ctx.fill(x + 4, y, x + 6, y + 1, 0xFF111111);
        ctx.fill(x, y + 1, x + 7, y + 4, 0xFF111111);
        ctx.fill(x + 1, y + 4, x + 6, y + 5, 0xFF111111);
        ctx.fill(x + 2, y + 5, x + 5, y + 6, 0xFF111111);
        ctx.fill(x + 3, y + 6, x + 4, y + 7, 0xFF111111);

        // Цветная заливка материала внутри
        ctx.fill(x + 1, y + 1, x + 3, y + 3, color);
        ctx.fill(x + 4, y + 1, x + 6, y + 3, color);
        ctx.fill(x + 1, y + 3, x + 6, y + 4, color);
        ctx.fill(x + 2, y + 4, x + 5, y + 5, color);
        ctx.fill(x + 3, y + 5, x + 4, y + 6, color);
    }
}
