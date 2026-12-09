package net.gobies.moreartifacts.mixin;

import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EnchantmentMenu.class)
public interface EnchantmentMenuAccessor {

    @Accessor("costs")
    int[] getCosts();

    @Accessor("enchantClue")
    int[] getEnchantClue();

    @Accessor("levelClue")
    int[] getLevelClue();
}