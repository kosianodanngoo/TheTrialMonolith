package io.github.kosianodangoo.trialmonolith.common.helper;

import com.google.common.collect.Lists;
import io.github.kosianodangoo.trialmonolith.TheTrialMonolith;
import io.github.kosianodangoo.trialmonolith.api.mixin.*;
import io.github.kosianodangoo.trialmonolith.common.entity.tesseractbeast.TesseractBeastProxyEntity;
import io.github.kosianodangoo.trialmonolith.common.init.TrialMonolithDamageTypes;
import io.github.kosianodangoo.trialmonolith.mixin.LevelInvoker;
import io.github.kosianodangoo.trialmonolith.mixin.LivingEntityInvoker;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class EntityHelper {
    public static final String SOUL_PROTECTION_TAG = TheTrialMonolith.MOD_ID + ":SoulProtection";
    public static final String SOUL_DAMAGE_TAG = TheTrialMonolith.MOD_ID + ":SoulDamage";
    public static final String OVER_CLOCKED_TAG = TheTrialMonolith.MOD_ID + ":OverClocked";
    public static final String HIGH_DIMENSIONAL_BARRIER_TAG = TheTrialMonolith.MOD_ID + ":HighDimensionalBarrier";
    public static final String DIMENSIONAL_CORE_TAG = TheTrialMonolith.MOD_ID + ":DimensionalCore";

    public static final EntityDataAccessor<Float> DATA_SOUL_DAMAGE_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> DATA_SOUL_PROTECTION_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_OVER_CLOCKER_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_HIGH_DIMENSIONAL_BARRIER = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_DIMENSIONAL_CORE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);

    public static void forEachEntities(Level level, AABB aabb, Consumer<Entity> consumer) {
        if (level instanceof LevelInvoker levelInvoker) {
            levelInvoker.the_trial_monolith$getEntities().get(aabb, consumer);
            return;
        }
        level.getEntities(EntityTypeTest.forClass(Entity.class), aabb, (entity)->true).forEach(consumer);
    }

    public static Collection<Entity> getEntities(Level level, AABB aabb, Predicate<Entity> predicate) {
        if (level instanceof LevelInvoker) {
            List<Entity> entities = Lists.newArrayList();
            forEachEntities(level, aabb, (entity -> {
                if (predicate.test(entity)) entities.add(entity);
            }));
            return entities;
        }
        return level.getEntities(EntityTypeTest.forClass(Entity.class), aabb, predicate);
    }

    public static void rayTraceEntities(Entity sourceEntity, double reach, double width, Predicate<Entity> predicate, Consumer<Entity> consumer) {
        Vec3 view = sourceEntity.getViewVector(0);
        Vec3 vector = view.scale(reach);

        Vec3 start = sourceEntity.getEyePosition().subtract(view.scale(width));
        Vec3 end = start.add(vector).add(view.scale(width));
        AABB area = sourceEntity.getBoundingBox()
                .expandTowards(view.scale(-1))
                .expandTowards(vector)
                .inflate(width);


        for (Entity entity : getEntities(sourceEntity.level(), area, predicate)) {
            if (entity == sourceEntity) continue;
            AABB aabb = entity.getBoundingBox().inflate(entity.getPickRadius()).inflate(width);
            Optional<Vec3> optional = aabb.clip(start, end);
            optional.ifPresent(hit -> consumer.accept(entity));
        }
    }


    public static float getSoulDamage(Entity entity) {
        if (entity instanceof ISoulDamage soulDamage) {
            return soulDamage.the_trial_monolith$getSoulDamage();
        }
        return 0;
    }

    public static void setSoulDamage(Entity entity, float damage) {
        if (isImmuneToSoulDamage(entity)) {
            return;
        }
        setSoulDamageForce(entity, damage);
    }

    public static boolean isImmuneToSoulDamage(Entity entity) {
        return isSoulProtected(entity) && !(entity instanceof TesseractBeastProxyEntity);
    }

    public static void setSoulDamageForce(Entity entity, float damage) {
        if (entity instanceof ISoulDamage soulDamage) {
            setSoulDamageForce(entity, soulDamage, damage);
        }
    }

    private static void setSoulDamageForce(Entity entity, ISoulDamage soulDamage, float damage) {
        float currentDamage = soulDamage.the_trial_monolith$getSoulDamage();
        soulDamage.the_trial_monolith$setSoulDamage(damage);
        float newDamage = soulDamage.the_trial_monolith$getSoulDamage();
        if (currentDamage < 1 && newDamage >= 1) {
            onSoulDeath(entity);
            newDamage = soulDamage.the_trial_monolith$getSoulDamage();
        }
        if (currentDamage < 10 && newDamage >= 10) {
            onSoulRemove(entity);
        }
    }

    public static void onSoulDeath(Entity entity) {
        DamageSource damageSource = TrialMonolithDamageTypes.soulDamage(entity.level());
        if (entity instanceof LivingEntity livingEntity) {
            livingEntity.setHealth(Float.NEGATIVE_INFINITY);
            livingEntity.getCombatTracker().recordDamage(damageSource, Float.MAX_VALUE);
            livingEntity.die(damageSource);
            if (!livingEntity.dead && entity instanceof LivingEntityInvoker livingEntityInvoker) {
                livingEntityInvoker.the_trial_monolith$dropAllDeathLoot(damageSource);
            }
            livingEntity.getBrain().clearMemories();
            if (entity instanceof Mob mob) {
                Predicate<Goal> goalRemover = (goal -> {
                    try {
                        goal.stop();
                    } catch (Exception ignored) {
                    }
                    return true;
                });
                try {
                    mob.goalSelector.removeAllGoals(goalRemover);
                    mob.targetSelector.removeAllGoals(goalRemover);
                    mob.setTarget(null);
                    mob.setNoAi(true);
                } catch (Exception ignored) {
                }
            }
        }
        entity.kill();
    }

    public static void onSoulRemove(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            MinecraftServer server = player.getServer();
            if (server != null) {
                player.connection.player = server.getPlayerList().respawn(player, false);
            }
            return;
        }
        if (entity instanceof Player) {
            return;
        }
        entity.remove(Entity.RemovalReason.KILLED);
        entity.setRemoved(Entity.RemovalReason.KILLED);

        entity.stopRiding();

        entity.getPassengers().forEach(Entity::stopRiding);
        entity.onRemovedFromWorld();
        entity.levelCallback.onRemove(Entity.RemovalReason.KILLED);

        if (entity.level() instanceof ServerLevel serverLevel) {
            PersistentEntitySectionManager<Entity> entityManager = serverLevel.entityManager;
            EntitySectionStorage<Entity> sectionStorage = entityManager.sectionStorage;
            long index = SectionPos.of(entity.blockPosition()).asLong();
            EntitySection<Entity> tSection = sectionStorage.getSection(index);
            if (tSection != null) {
                tSection.remove(entity);
            }
            serverLevel.getChunkSource().removeEntity(entity);
            serverLevel.entityTickList.remove(entity);
            EntityLookup<Entity> entityLookup = entityManager.visibleEntityStorage;
            entityLookup.remove(entity);
            if (serverLevel.getEntity(entity.getUUID()) == null) {
                PacketDistributor.DIMENSION.with(serverLevel::dimension).send(new ClientboundRemoveEntitiesPacket(entity.getId()));
            }
        }

        entity.invalidateCaps();
    }

    public static void addSoulDamage(Entity entity, float damage) {
        if (entity instanceof ISoulDamage soulDamage) {
            float newDamage = damage + soulDamage.the_trial_monolith$getSoulDamage();
            if (!isImmuneToSoulDamage(entity)) {
                setSoulDamageForce(entity, soulDamage, newDamage);
            }
        }
    }

    public static void addSoulDamageForce(Entity entity, float damage) {
        if (entity instanceof ISoulDamage soulDamage) {
            setSoulDamageForce(entity, soulDamage, damage + soulDamage.the_trial_monolith$getSoulDamage());
        }
    }

    public static boolean isSoulProtected(Entity entity) {
        if (entity instanceof ISoulProtection soulProtection) {
            return soulProtection.the_trial_monolith$isSoulProtected();
        }
        return false;
    }

    public static void setSoulProtected(Entity entity, boolean protect) {
        if (entity instanceof ISoulProtection soulProtection) {
            soulProtection.the_trial_monolith$setSoulProtected(protect);
        }
    }

    public static void toggleSoulProtected(Entity entity) {
        if (entity instanceof ISoulProtection soulProtection) {
            soulProtection.the_trial_monolith$setSoulProtected(!soulProtection.the_trial_monolith$isSoulProtected());
        }
    }

    public static boolean shouldBypassProtection(Entity entity) {
        if (entity instanceof ISoulBypass soulProtection) {
            return soulProtection.the_trial_monolith$shouldBypass();
        }
        return false;
    }

    public static void setBypassProtection(Entity entity, boolean shouldBypass) {
        if (entity instanceof ISoulBypass soulProtection) {
            if (entity.isRemoved() && !shouldBypass) {
                return;
            }
            soulProtection.the_trial_monolith$setShouldBypass(shouldBypass);
        }
    }

    public static boolean cannotBeRemoved(Entity entity) {
        return EntityHelper.isSoulProtected(entity) && !EntityHelper.shouldBypassProtection(entity) && entity.isAlive();
    }

    public static boolean isOverClocked(Entity entity) {
        if (entity instanceof IOverClocker overClocker) {
            return overClocker.the_trial_monolith$isOverClocked();
        }
        return false;
    }

    public static void setOverClocked(Entity entity, boolean overClocked) {
        if (entity instanceof IOverClocker overClocker) {
            overClocker.the_trial_monolith$setOverClocked(overClocked);
        }
    }

    public static void toggleOverClocked(Entity entity) {
        if (entity instanceof IOverClocker overClocker) {
            overClocker.the_trial_monolith$setOverClocked(!overClocker.the_trial_monolith$isOverClocked());
        }
    }

    public static boolean hasHighDimensionalBarrier(Entity entity) {
        if (entity instanceof IHighDimensionalBarrier highDimensionalBarrier) {
            return highDimensionalBarrier.the_trial_monolith$hasHighDimensionalBarrier();
        }
        return false;
    }

    public static void setHighDimensionalBarrier(Entity entity, boolean has) {
        if (entity instanceof IHighDimensionalBarrier highDimensionalBarrier) {
            highDimensionalBarrier.the_trial_monolith$setHighDimensionalBarrier(has);
        }
    }

    public static void toggleHighDimensionalBarrier(Entity entity) {
        if (entity instanceof IHighDimensionalBarrier highDimensionalBarrier) {
            highDimensionalBarrier.the_trial_monolith$setHighDimensionalBarrier(!highDimensionalBarrier.the_trial_monolith$hasHighDimensionalBarrier());
        }
    }

    public static boolean isInitialized(Entity entity) {
        if (entity instanceof IInitializable initializable) {
            return initializable.the_trial_monolith$isInitialized();
        }
        return false;
    }

    public static boolean hasDimensionalCore(Entity entity) {
        if (entity instanceof IDimensionalCore dimensionalCore) {
            return dimensionalCore.the_trial_monolith$hasDimensionalCore();
        }
        return false;
    }

    public static void setDimensionalCore(Entity entity, boolean has) {
        if (entity instanceof IDimensionalCore dimensionalCore) {
            dimensionalCore.the_trial_monolith$setDimensionalCore(has);
        }
    }

    public static void toggleDimensionalCore(Entity entity) {
        if (entity instanceof IDimensionalCore dimensionalCore) {
            dimensionalCore.the_trial_monolith$setDimensionalCore(!dimensionalCore.the_trial_monolith$hasDimensionalCore());
        }
    }
}
