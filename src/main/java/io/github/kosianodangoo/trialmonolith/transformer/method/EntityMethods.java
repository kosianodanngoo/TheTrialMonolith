package io.github.kosianodangoo.trialmonolith.transformer.method;

import com.mojang.logging.LogUtils;
import io.github.kosianodangoo.trialmonolith.api.mixin.ITickTracker;
import io.github.kosianodangoo.trialmonolith.common.entity.trialmonolith.TrialMonolithEntity;
import io.github.kosianodangoo.trialmonolith.common.helper.EntityHelper;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfig;
import net.minecraftforge.server.timings.TimeTracker;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;

@SuppressWarnings("unused")
@ApiStatus.Internal
public class EntityMethods {
    public static boolean shouldReplaceHealthMethod(Entity entity) {
        return EntityHelper.isSoulProtected(entity) || EntityHelper.getSoulDamage(entity) >= 1;
    }

    public static float replaceGetHealth(LivingEntity livingEntity) {
        if (EntityHelper.getSoulDamage(livingEntity) >= 1) {
            return 0;
        }
        if (EntityHelper.isSoulProtected(livingEntity)) {
            return Math.max(livingEntity.getMaxHealth(), 1);
        }
        return 20;
    }

    public static float modifyHealth(float health, LivingEntity livingEntity) {
        boolean soulProtected = EntityHelper.isSoulProtected(livingEntity);
        float soulDamage = EntityHelper.getSoulDamage(livingEntity);
        boolean hasSoulDamage = soulDamage > 0;
        if (!soulProtected && !hasSoulDamage) {
            return health;
        }
        float maxHealth = livingEntity.getMaxHealth();
        if (soulProtected) {
            health = Math.max(maxHealth, 1);
        }
        if (hasSoulDamage) {
            return Math.min(health, maxHealth * (1 - soulDamage));
        }
        return health;
    }

    public static boolean replaceIsDeadOrDying(Entity entity) {
        return EntityHelper.getSoulDamage(entity) >= 1;
    }

    public static boolean modifyDeadOrDying(boolean deadOrDying, LivingEntity livingEntity) {
        return (deadOrDying && !EntityHelper.isSoulProtected(livingEntity)) || EntityHelper.getSoulDamage(livingEntity) >= 1;
    }

    public static boolean replaceIsAlive(Entity entity) {
        return EntityHelper.getSoulDamage(entity) < 1;
    }

    public static boolean modifyAlive(boolean alive, Entity entity) {
        return (alive || EntityHelper.isSoulProtected(entity)) && EntityHelper.getSoulDamage(entity) < 1;
    }

    public static Entity.RemovalReason modifyRemovalReason(Entity.RemovalReason removalReason, Entity entity) {
        if (!(entity instanceof Player) && EntityHelper.getSoulDamage(entity) >= 10) {
            return Entity.RemovalReason.KILLED;
        }
        if (EntityHelper.isSoulProtected(entity) && !EntityHelper.shouldBypassProtection(entity)) {
            return null;
        }
        return removalReason;
    }

    public static boolean modifyRemoved(boolean removed, Entity entity) {
        if (!(entity instanceof Player) && EntityHelper.getSoulDamage(entity) >= 10) {
            return true;
        }
        if (EntityHelper.isSoulProtected(entity) && !EntityHelper.shouldBypassProtection(entity)) {
            return false;
        }
        return removed;
    }

    public static boolean shouldReplaceIsPickable(Entity entity) {
        return EntityHelper.hasHighDimensionalBarrier(entity);
    }

    public static boolean replaceIsPickable(Entity entity) {
        return false;
    }

    public static boolean shouldOverrideTick(Entity entity) {
        return EntityHelper.isSoulProtected(entity) || entity instanceof TrialMonolithEntity;
    }

    public static void updateLastTicks(ServerLevel serverLevel) {
        serverLevel.entityTickList.forEach(entity -> {
            if (entity instanceof ITickTracker tickTracker) {
                if (!entity.isPassenger() && shouldForceTick(entity, tickTracker) && shouldOverrideTick(entity)) {
                    newGuardEntityTick(serverLevel::tickNonPassenger, entity);
                }
                tickTracker.the_trial_monolith$markUpdating(true);
                tickTracker.the_trial_monolith$updateLastTickCount();
            }
        });
    }

    public static boolean shouldForceTick(Entity entity) {
        return entity instanceof ITickTracker tickTracker && shouldForceTick(entity, tickTracker);
    }

    private static boolean shouldForceTick(Entity entity, ITickTracker tickTracker) {
        return tickTracker.the_trial_monolith$getLastTickCount() == entity.tickCount && !tickTracker.the_trial_monolith$isUpdating();
    }

    public static void tickOverride(Consumer<Entity> consumer, Entity entity) {
        consumer.accept(entity);
        if (entity instanceof ITickTracker tickTracker) {
            if (!entity.isPassenger() && shouldForceTick(entity, tickTracker)) {
                Level level = entity.level();
                if (level instanceof ServerLevel serverLevel) {
                    newGuardEntityTick(serverLevel::tickNonPassenger, entity);
                } else if (level instanceof ClientLevel clientLevel) {
                    newGuardEntityTick(clientLevel::tickNonPassenger, entity);
                }
            }
            tickTracker.the_trial_monolith$markUpdating(false);
        }
    }

    public static void newGuardEntityTick(Consumer<Entity> consumer, Entity entity) {
        try {
            TimeTracker.ENTITY_UPDATE.trackStart(entity);
            consumer.accept(entity);
        } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.forThrowable(throwable, "Ticking entity");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being ticked");
            entity.fillCrashReportCategory(crashreportcategory);
            if (!ForgeConfig.SERVER.removeErroringEntities.get()) {
                throw new ReportedException(crashreport);
            }

            LogUtils.getLogger().error("{}", crashreport.getFriendlyReport());
            EntityHelper.setBypassProtection(entity, true);
            entity.discard();
        } finally {
            TimeTracker.ENTITY_UPDATE.trackEnd(entity);
        }
    }
}
