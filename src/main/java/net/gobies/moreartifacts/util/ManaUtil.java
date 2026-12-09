package net.gobies.moreartifacts.util;

import net.gobies.moreartifacts.compat.spellbooks.SpellbooksCompat;
import net.gobies.moreartifacts.config.CommonConfig;
import net.gobies.moreartifacts.helper.SoulType;
import net.gobies.moreartifacts.init.MAItems;
import net.gobies.moreartifacts.network.ManaSyncPacket;
import net.gobies.moreartifacts.network.PacketHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class ManaUtil {
    private static final String MANA_KEY = "MAMana";

    public static float getMaxMana(LivingEntity livingEntity) {
        if (useIronsMana()) return SpellbooksCompat.getMaxMana(livingEntity);
        if (!(livingEntity instanceof Player)) return 0.0F;
        return CommonConfig.DEFAULT_MAX_MANA.get().floatValue() + getMaxManaBonus(livingEntity);
    }

    private static float getMaxManaBonus(LivingEntity livingEntity) {
        float bonus = 0.0F;

        if (livingEntity instanceof Player player) {
            if (CurioHandler.isCurioEquipped(player, MAItems.Grimoire.get())) {
                return -CommonConfig.DEFAULT_MAX_MANA.get().floatValue();
            }

            if (SoulUtil.hasSoul(player, SoulType.ENVY)) {
                bonus += 100.0F;
            }
        }

        return bonus;
    }

    public static float getMana(LivingEntity livingEntity) {
        if (useIronsMana()) {
            return SpellbooksCompat.getMana(livingEntity);
        }
        if (!(livingEntity instanceof Player)) return 0.0F;
        CompoundTag data = livingEntity.getPersistentData();
        if (!data.contains(MANA_KEY)) {
            data.putFloat(MANA_KEY, getMaxMana(livingEntity));
            return getMaxMana(livingEntity);
        }
        return data.getFloat(MANA_KEY);
    }

    public static void setMana(LivingEntity livingEntity, float amount) {
        if (useIronsMana()) {
            float maxMana = SpellbooksCompat.getMaxMana(livingEntity);
            float mana = Math.max(0.0f, Math.min(amount, maxMana));
            SpellbooksCompat.setMana(livingEntity, mana);
            SpellbooksCompat.syncPlayerMana((int) mana);
            return;
        }

        if (!(livingEntity instanceof Player)) return;
        float mana = Math.max(0.0f, Math.min(amount, getMaxMana(livingEntity)));
        livingEntity.getPersistentData().putFloat(MANA_KEY, mana);

        if (livingEntity instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToClient(new ManaSyncPacket(mana), serverPlayer);
        }
    }

    public static void setManaCost(LivingEntity livingEntity, float cost) {
        float mana = getMana(livingEntity);
        setMana(livingEntity, Math.max(0.0f, mana - cost));
    }

    public static float getManaRegen() {
        return CommonConfig.DEFAULT_MANA_REGEN.get().floatValue();
    }

    public static void tickManaRegen(LivingEntity livingEntity) {
        float mana = getMana(livingEntity);
        float manaRegen = getManaRegen();
        ManaUtil.setMana(livingEntity, mana + manaRegen);
    }

    private static boolean useIronsMana() {
        return ModLoadedUtil.isIronsSpellbooksLoaded() && CommonConfig.IRONS_SPELLBOOKS_MANA_COMPAT.get();
    }
}