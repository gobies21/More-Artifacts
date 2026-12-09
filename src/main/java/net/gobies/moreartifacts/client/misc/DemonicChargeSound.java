package net.gobies.moreartifacts.client.misc;

import net.gobies.moreartifacts.init.MAItems;
import net.gobies.moreartifacts.init.MASounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public class DemonicChargeSound extends AbstractTickableSoundInstance {

    private final Player player;

    public DemonicChargeSound(Player player) {
        super(MASounds.DEMONIC_CHARGE.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.volume = 0.8F;
        this.pitch = 1.0F;
        this.looping = false;
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    @Override
    public void tick() {
        if (!this.player.isAlive() || !this.player.isUsingItem() || !this.player.getUseItem().is(MAItems.DemonSlayer.get())) {
            this.stop();
            return;
        }
        this.x = this.player.getX();
        this.y = this.player.getY();
        this.z = this.player.getZ();
    }

    public static void playSound(Player player) {
        Minecraft.getInstance().getSoundManager().play(new DemonicChargeSound(player));
    }
}