package net.gobies.moreartifacts.data;

import net.gobies.moreartifacts.config.CommonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

public class GrimoireSaveData extends SavedData {

    private static final String DATA = "moreartifacts_grimoire_data";
    private int claimedCount = 0;

    public static GrimoireSaveData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            ServerLevel overworld = serverLevel.getServer().overworld();
            return overworld.getDataStorage().computeIfAbsent(GrimoireSaveData::load, GrimoireSaveData::new, DATA);
        }
        return new GrimoireSaveData();
    }

    public boolean isLimitReached() {
        return this.claimedCount >= CommonConfig.OLD_GRIMOIRE_MAX_COUNT.get();
    }

    public int getClaimedCount() {
        return this.claimedCount;
    }

    public void incrementClaimed() {
        this.claimedCount++;
        this.setDirty();
    }

    public static GrimoireSaveData load(CompoundTag tag) {
        GrimoireSaveData data = new GrimoireSaveData();
        data.claimedCount = tag.getInt("GrimoiresClaimed");
        return data;
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag) {
        tag.putInt("GrimoiresClaimed", this.claimedCount);
        return tag;
    }

    public void reset() {
        this.claimedCount = 0;
        this.setDirty();
    }
}