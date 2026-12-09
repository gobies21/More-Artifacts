package net.gobies.moreartifacts.client.misc;

import net.gobies.moreartifacts.config.CommonConfig;
import net.gobies.moreartifacts.data.GrimoireSaveData;
import net.gobies.moreartifacts.init.MAItems;
import net.gobies.moreartifacts.mixin.EnchantmentMenuAccessor;
import net.gobies.moreartifacts.util.LuckHelper;
import net.gobies.moreartifacts.util.MAUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GrimoireMenuHelper {

    private static final Map<UUID, RollState> ROLL_STATES = new HashMap<>();

    private static class RollState {
        private int lastSeed = Integer.MIN_VALUE;
        private boolean grimoire;
    }

    public static void rollGrimoire(EnchantmentMenu menu, Player player, Container enchantSlots, ContainerLevelAccess access, DataSlot enchantmentSeed) {
        if (!CommonConfig.ENABLE_LOOT_TABLES.get()) return;
        if (player == null || !enchantSlots.getItem(0).is(Items.BOOK)) return;

        EnchantmentMenuAccessor accessor = (EnchantmentMenuAccessor) menu;

        access.execute((level, pos) -> {
            if (GrimoireSaveData.get(level).isLimitReached()) return;
            if (accessor.getCosts()[2] < 30) return;

            int currentSeed = enchantmentSeed.get();
            RollState state = ROLL_STATES.computeIfAbsent(player.getUUID(), key -> new RollState());

            if (currentSeed != state.lastSeed) {
                double rollChance = CommonConfig.OLD_GRIMOIRE_ROLL_CHANCE.get().floatValue();
                double luckFactor = CommonConfig.OLD_GRIMOIRE_LUCK_FACTOR.get().floatValue();

                state.lastSeed = currentSeed;
                state.grimoire = LuckHelper.roll(player, rollChance, luckFactor);
            }

            if (state.grimoire) {
                accessor.getEnchantClue()[2] = -99;
                accessor.getLevelClue()[2] = 1;
            }
        });
    }

    public static boolean isGrimoireSelection(EnchantmentMenu menu, int id) {
        return id == 2 && ((EnchantmentMenuAccessor) menu).getEnchantClue()[2] == -99;
    }

    public static boolean createGrimoire(EnchantmentMenu menu, Player player, Container enchantSlots, ContainerLevelAccess access, DataSlot enchantmentSeed) {
        EnchantmentMenuAccessor accessor = (EnchantmentMenuAccessor) menu;
        ItemStack book = enchantSlots.getItem(0);

        if (!book.is(Items.BOOK) || accessor.getCosts()[2] < 30) return false;

        final boolean[] created = {false};

        access.execute((level, pos) -> {
            GrimoireSaveData data = GrimoireSaveData.get(level);
            if (data.isLimitReached()) return;

            accessor.getEnchantClue()[2] = -1;
            accessor.getLevelClue()[2] = -1;

            player.onEnchantmentPerformed(book, 2);
            data.incrementClaimed();

            enchantSlots.setItem(0, new ItemStack(MAItems.Grimoire.get()));

            if (player instanceof ServerPlayer serverPlayer) {
                MAUtils.awardAdvancement(serverPlayer, "cursed_enchant");
            }

            enchantSlots.setChanged();
            enchantmentSeed.set(player.getEnchantmentSeed());
            menu.slotsChanged(enchantSlots);

            level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.5F, 0.5F);
            created[0] = true;
        });

        return created[0];
    }
}