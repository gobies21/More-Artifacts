package net.gobies.moreartifacts.item.misc;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.gobies.moreartifacts.client.misc.DemonicChargeSound;
import net.gobies.moreartifacts.compat.apothecary.ApothecaryCompat;
import net.gobies.moreartifacts.config.CommonConfig;
import net.gobies.moreartifacts.entity.projectile.DemonicSlashProjectile;
import net.gobies.moreartifacts.init.MAItems;
import net.gobies.moreartifacts.init.MASounds;
import net.gobies.moreartifacts.util.LuckHelper;
import net.gobies.moreartifacts.util.MAUtils;
import net.gobies.moreartifacts.util.ManaUtil;
import net.gobies.moreartifacts.util.ModLoadedUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class DemonSlayerItem extends SwordItem {
    public DemonSlayerItem(Properties properties) {
        super(Tiers.NETHERITE, 0, 0, properties.stacksTo(1).durability(1750).rarity(Rarity.EPIC));
    }

    private static final String CHARGED = "Charged";

    public static boolean isCharged(ItemStack stack) {
        if (stack.getTag() != null) {
            return stack.hasTag() && stack.getTag().getBoolean(CHARGED);
        }
        return false;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return 100;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isCharged(stack)) {
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        if (level.isClientSide()) {
            DemonicChargeSound.playSound(player);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        stack.getOrCreateTag().putBoolean(CHARGED, true);
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, 20);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (isCharged(stack)) {
            stack.getOrCreateTag().putBoolean(CHARGED, false);
            if (entity instanceof Player player) {
                player.getCooldowns().addCooldown(this, 50);
            }

            if (!entity.level().isClientSide()) {
                DemonicSlashProjectile slash = new DemonicSlashProjectile(entity.level(), entity);
                slash.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 2.5F, 0.0F);
                entity.level().addFreshEntity(slash);

                entity.level().playSound(null, entity.blockPosition(), MASounds.DEMONIC_SLASH.get(), SoundSource.PLAYERS, 0.8F, MAUtils.getRandomPitch());
            }
        }
        return super.onEntitySwing(stack, entity);
    }

    protected static final UUID BASE_REACH_UUID = UUID.fromString("FA233E2C-4180-4865-B01B-BCCE9785ACA5");

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> modifiers = LinkedHashMultimap.create(super.getAttributeModifiers(slot, stack));
        if (slot == EquipmentSlot.MAINHAND) {
            modifiers.removeAll(Attributes.ATTACK_DAMAGE);
            modifiers.removeAll(Attributes.ATTACK_SPEED);

            double attackDamage = CommonConfig.DEMON_SLAYER_ATTACK_DAMAGE.get() - 1;
            modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon Attack Damage", attackDamage, AttributeModifier.Operation.ADDITION));

            double attackSpeed = (-4.0 + CommonConfig.DEMON_SLAYER_ATTACK_SPEED.get());
            modifiers.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon Attack Speed", attackSpeed, AttributeModifier.Operation.ADDITION));

            double entityReach = CommonConfig.DEMON_SLAYER_ENTITY_REACH.get();
            modifiers.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(BASE_REACH_UUID, "Weapon Entity Reach", entityReach, AttributeModifier.Operation.ADDITION));

        }
        return modifiers;
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, LivingEntity target, @NotNull LivingEntity attacker) {
        if (!target.level().isClientSide()) {
            ManaUtil.setManaCost(target, 10.0F);
        }
        double chance = CommonConfig.DEMON_SLAYER_REMOVE_EFFECT_CHANCE.get().floatValue();
        if (LuckHelper.roll(attacker, chance, 0.01)) {
            List<MobEffectInstance> targetBuffs = target.getActiveEffects().stream().filter(effect -> effect.getEffect().isBeneficial()).toList();
            if (!targetBuffs.isEmpty()) {
                MobEffectInstance randomBuff = targetBuffs.get(target.getRandom().nextInt(targetBuffs.size()));
                target.removeEffect(randomBuff.getEffect());
            }
        }

        if (LuckHelper.roll(attacker, chance, 0.01)) {
            List<MobEffectInstance> attackerDebuffs = attacker.getActiveEffects().stream().filter(effect -> effect.getEffect().getCategory() == MobEffectCategory.HARMFUL).toList();
            if (!attackerDebuffs.isEmpty()) {
                MobEffectInstance randomDebuff = attackerDebuffs.get(attacker.getRandom().nextInt(attackerDebuffs.size()));
                attacker.removeEffect(randomDebuff.getEffect());
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide() || !(entity instanceof Player player)) return;
        if (player.tickCount % 50 != 0) return;

        if (stack.getTag() != null && (!stack.hasTag() || !stack.getTag().contains("Owner") || stack.getTag().getInt("Owner") != player.getUUID().hashCode())) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 110, 2, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 110, 2, false, false));
            if (ModLoadedUtil.isApothecaryLoaded()) {
                player.addEffect(new MobEffectInstance(ApothecaryCompat.vulnerability(), 110, 1, false, false));
            }
        }

        boolean foundFirst = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (invStack.is(MAItems.DemonSlayer.get())) {
                if (!foundFirst) {
                    foundFirst = true;
                } else {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
                if (player.isUsingItem() && player.getUseItem() == itemInHand) {
                    int side = arm == HumanoidArm.RIGHT ? 1 : -1;

                    poseStack.translate(side * 0.42F, -0.44F, -0.58F);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-102.0F));
                    poseStack.mulPose(Axis.YP.rotationDegrees(side * 13.0F));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(side * 78.0F));
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_RED);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel, List<Component> tooltip, @NotNull TooltipFlag pIsAdvanced) {
        tooltip.add(Component.translatable("tooltip.moreartifacts.demon_slayer.res_shred").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.moreartifacts.demon_slayer.remove_harmful").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.moreartifacts.demon_slayer.remove_beneficial").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.moreartifacts.demon_slayer.mana_drain").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.moreartifacts.demon_slayer.mana_damage").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.moreartifacts.demon_slayer.ability").withStyle(ChatFormatting.RED));
        super.appendHoverText(pStack, pLevel, tooltip, pIsAdvanced);
    }
}