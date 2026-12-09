package net.gobies.moreartifacts.init;

import net.gobies.moreartifacts.entity.projectile.DemonicSlashProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MAEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES;
    public static final RegistryObject<EntityType<DemonicSlashProjectile>> DemonicSlash;

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }

    static {
        ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "moreartifacts");
        DemonicSlash = ENTITIES.register("demonic_slash", () -> EntityType.Builder.<DemonicSlashProjectile>of(DemonicSlashProjectile::new, MobCategory.MISC).sized(2.5F, 0.5F).clientTrackingRange(5).updateInterval(1).build("demonic_slash"));
    }
}