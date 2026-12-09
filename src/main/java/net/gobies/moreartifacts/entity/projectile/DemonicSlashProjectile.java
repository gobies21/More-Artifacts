package net.gobies.moreartifacts.entity.projectile;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.gobies.moreartifacts.init.MAEntities;
import net.gobies.moreartifacts.util.MAUtils;
import net.gobies.moreartifacts.util.ManaUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class DemonicSlashProjectile extends ThrowableProjectile {

    private final Set<UUID> hitEntities = new HashSet<>();

    public DemonicSlashProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public DemonicSlashProjectile(Level level, LivingEntity shooter) {
        this(MAEntities.DemonicSlash.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.25, shooter.getZ());
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 35) {
            this.discard();
            return;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY(), this.getZ(), 1, 0.8, 0.1, 0.8, 0.0);

            Entity owner = this.getOwner();
            for (Entity entity : serverLevel.getEntities(this, this.getBoundingBox().inflate(1.4, 0.5, 1.4))) {
                if (entity == owner || !this.hitEntities.add(entity.getUUID())) continue;

                if (entity instanceof Projectile other && other.getOwner() != owner) {
                    other.discard();
                    if (owner instanceof ServerPlayer serverPlayer) {
                        MAUtils.awardAdvancement(serverPlayer,"projectile_destroy");
                    }
                } else if (entity instanceof LivingEntity target && target.isAlive()) {
                    float totalDamage = 10.0F + (target.getMaxHealth() * 0.10F);
                    ManaUtil.setManaCost(target, Math.round(ManaUtil.getMaxMana(target) * 0.10F));
                    target.hurt(this.damageSources().thrown(this, owner), totalDamage);
                }
            }
        }
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }
}