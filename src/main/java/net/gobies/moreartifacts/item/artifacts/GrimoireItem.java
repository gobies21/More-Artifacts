package net.gobies.moreartifacts.item.artifacts;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.gobies.moreartifacts.compat.spellbooks.SpellbooksCompat;
import net.gobies.moreartifacts.config.CommonConfig;
import net.gobies.moreartifacts.event.ClientEvents;
import net.gobies.moreartifacts.init.MAItems;
import net.gobies.moreartifacts.init.MASounds;
import net.gobies.moreartifacts.util.CooldownHandler;
import net.gobies.moreartifacts.util.CurioHandler;
import net.gobies.moreartifacts.util.MAUtils;
import net.gobies.moreartifacts.util.ModLoadedUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;


public class GrimoireItem extends Item implements ICurioItem {
    public GrimoireItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.EPIC));
    }

    private static final UUID ATTACK_DAMAGE = UUID.fromString("14c64883-b097-4034-9b86-0881d9319213");
    private static final UUID MAX_MANA = UUID.fromString("13c64883-b097-4034-9b86-0881d9319212");

    private static final String STORED_SWORD = "StoredSword";
    private static final String SWORD_DRAWN = "SwordDrawn";
    private static final String OWNER = "Owner";
    private static final String COOLDOWN_ID = "demon_slayer_draw";

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> modifiers = LinkedHashMultimap.create();
        modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(uuid, String.valueOf(ATTACK_DAMAGE), CommonConfig.OLD_GRIMOIRE_ATTACK_DAMAGE.get(), AttributeModifier.Operation.MULTIPLY_BASE));
        if (ModLoadedUtil.isIronsSpellbooksLoaded()) {
            modifiers.put(SpellbooksCompat.maxMana(), new AttributeModifier(uuid, String.valueOf(MAX_MANA), -10000, AttributeModifier.Operation.ADDITION));
        }
        return modifiers;
    }

    public static void toggleSword(ServerPlayer player) {
        ItemStack grimoire = CurioHandler.getEquippedCurio(player, MAItems.Grimoire.get());
        if (grimoire.isEmpty()) return;
        CompoundTag tag = grimoire.getOrCreateTag();

        if (!tag.getBoolean(SWORD_DRAWN)) {
            summonSword(player, tag);
        } else {
            storeSword(player, tag);
        }
    }

    private static void summonSword(ServerPlayer player, CompoundTag tag) {
        if (!CooldownHandler.isReady(player, COOLDOWN_ID, 2.5)) {
            return;
        }
        ItemStack sword = tag.contains(STORED_SWORD) ? ItemStack.of(tag.getCompound(STORED_SWORD)) : new ItemStack(MAItems.DemonSlayer.get());

        sword.getOrCreateTag().putInt(OWNER, player.getUUID().hashCode());

        if (player.getMainHandItem().isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        } else if (!player.getInventory().add(sword)) {
            return;
        }

        CooldownHandler.updateCooldown(player, COOLDOWN_ID);
        tag.putBoolean(SWORD_DRAWN, true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), MASounds.DEMON_SWORD_DRAWN.get(), SoundSource.PLAYERS, 0.8F, MAUtils.getRandomPitch());
        tag.remove(STORED_SWORD);
    }

    public static void storeSword(ServerPlayer player, CompoundTag tag) {
        ItemStack sword = takeSwordFromPlayer(player);
        if (sword.isEmpty()) return;

        tag.put(STORED_SWORD, sword.save(new CompoundTag()));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), MASounds.DEMON_SWORD_STORE.get(), SoundSource.PLAYERS, 1.0F, MAUtils.getRandomPitch());
        tag.putBoolean(SWORD_DRAWN, false);
    }

    public static void storeSwordStack(ItemStack sword, CompoundTag tag) {
        if (sword.hasTag()) {
            if (sword.getTag() != null) {
                sword.getTag().remove(OWNER);
            }
        }
        tag.put(STORED_SWORD, sword.save(new CompoundTag()));
        tag.putBoolean(SWORD_DRAWN, false);
    }

    private static ItemStack takeSwordFromPlayer(ServerPlayer player) {
        if (player.getMainHandItem().is(MAItems.DemonSlayer.get())) {
            ItemStack sword = player.getMainHandItem().copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return sword;
        }
        if (player.getOffhandItem().is(MAItems.DemonSlayer.get())) {
            ItemStack sword = player.getOffhandItem().copy();
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            return sword;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(MAItems.DemonSlayer.get())) {
                ItemStack sword = stack.copy();
                player.getInventory().setItem(i, ItemStack.EMPTY);
                return sword;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
        if (slotContext.entity() instanceof ServerPlayer player && !newStack.is(MAItems.Grimoire.get())) {
            ItemStack carried = player.containerMenu.getCarried();
            if (isSwordDrawn(carried)) {
                storeSword(player, carried.getOrCreateTag());
                return;
            }

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack invStack = player.getInventory().getItem(i);
                if (isSwordDrawn(invStack)) {
                    storeSword(player, invStack.getOrCreateTag());
                    return;
                }
            }
        }
    }

    public static boolean isSwordDrawn(ItemStack stack) {
        if (stack.getTag() != null) {
            return stack.is(MAItems.Grimoire.get()) && stack.hasTag() && stack.getTag().getBoolean(SWORD_DRAWN);
        }
        return false;
    }

    @Override
    public ICurio.@NotNull DropRule getDropRule(SlotContext slotContext, DamageSource source, int lootingLevel, boolean recentlyHit, ItemStack stack) {
        return CommonConfig.OLD_GRIMOIRE_PERSISTS.get() ? ICurio.DropRule.ALWAYS_KEEP : ICurio.DropRule.DEFAULT;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity() instanceof Player player) {
            return !CurioHandler.isCurioEquipped(player, MAItems.Grimoire.get());
        }
        return true;
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_RED);
    }

    @Override
    public ICurio.@NotNull SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
        if (ModLoadedUtil.isIronsSpellbooksLoaded()) {
            return new ICurio.SoundInfo(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("irons_spellbooks:item.spell_book.equip")), 1.0F, 1.0F);
        }
        return new ICurio.SoundInfo(SoundEvents.BOOK_PAGE_TURN, 1.0F, MAUtils.getRandomPitch());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel, List<Component> tooltip, @NotNull TooltipFlag pIsAdvanced) {
        tooltip.add(Component.translatable("tooltip.moreartifacts.old_grimoire").withStyle(ChatFormatting.DARK_RED).append(Component.literal(ClientEvents.SUMMON_SWORD_KEY.getTranslatedKeyMessage().getString()).withStyle(ChatFormatting.YELLOW)).append(Component.translatable("tooltip.moreartifacts.toggle").withStyle(ChatFormatting.WHITE)));
        tooltip.add(Component.translatable("tooltip.moreartifacts.old_grimoire_mana").withStyle(ChatFormatting.DARK_RED).withStyle(ChatFormatting.ITALIC));
        super.appendHoverText(pStack, pLevel, tooltip, pIsAdvanced);
    }
}