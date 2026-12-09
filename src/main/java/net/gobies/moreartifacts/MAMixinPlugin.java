package net.gobies.moreartifacts;

import com.google.common.collect.ImmutableMap;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class MAMixinPlugin implements IMixinConfigPlugin {
    private static final boolean easyMagic = LoadingModList.get().getModFileById("easymagic") != null;
    private static final boolean moBends = LoadingModList.get().getModFileById("mobends") != null;
    private static final boolean neat = LoadingModList.get().getModFileById("neat") != null;
    private static final boolean potionRings = LoadingModList.get().getModFileById("potionrings2") != null;
    private static final boolean spartanWeaponry = LoadingModList.get().getModFileById("spartanweaponry") != null;
    private static final boolean spellbooks = LoadingModList.get().getModFileById("irons_spellbooks") != null;

    private static final Map<String, Boolean> CONDITIONS = ImmutableMap.<String, Boolean>builder()
            .put("net.gobies.moreartifacts.mixin.easymagic.ModEnchantmentMenuMixin", easyMagic)
            .put("net.gobies.moreartifacts.mixin.easymagic.ModEnchantmentScreenMixin",  easyMagic)
            .put("net.gobies.moreartifacts.mixin.mobends.LayerCustomBipedArmorMixin", moBends)
            .put("net.gobies.moreartifacts.mixin.mobends.SwordTrailMixin", moBends)
            .put("net.gobies.moreartifacts.mixin.neat.HealthBarRendererMixin", neat)
            .put("net.gobies.moreartifacts.mixin.potionrings2.PotionRingItemMixin", potionRings)
            .put("net.gobies.moreartifacts.mixin.spartanweaponry.BoltItemMixin", spartanWeaponry)
            .put("net.gobies.moreartifacts.mixin.spellbooks.MagicManagerMixin", spellbooks)
            .put("net.gobies.moreartifacts.mixin.spellbooks.ManaBarOverlayMixin", spellbooks)
            .build();

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return CONDITIONS.getOrDefault(mixinClassName, true);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}