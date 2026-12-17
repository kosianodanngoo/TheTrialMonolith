package io.github.kosianodangoo.trialmonolith.mixin;

import io.github.kosianodangoo.trialmonolith.api.mixin.*;
import io.github.kosianodangoo.trialmonolith.common.helper.EntityHelper;
import net.minecraft.commands.CommandSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.extensions.IForgeEntity;
import net.minecraftforge.common.util.ITeleporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, priority = Integer.MAX_VALUE)
public abstract class EntityMixin extends CapabilityProvider<Entity> implements Nameable, EntityAccess, CommandSource, IForgeEntity, ISoulDamage, ISoulProtection, ISoulBypass, IOverClocker, IHighDimensionalBarrier, ITickTracker, IInitializable, IDimensionalCore {
    @Shadow
    public SynchedEntityData entityData;

    @Shadow
    public int tickCount;
    @Unique
    private static final EntityDataAccessor<Float> the_trial_monolith$DATA_SOUL_DAMAGE_ID = EntityHelper.DATA_SOUL_DAMAGE_ID;
    @Unique
    private static final EntityDataAccessor<Boolean> the_trial_monolith$DATA_SOUL_PROTECTION_ID = EntityHelper.DATA_SOUL_PROTECTION_ID;
    @Unique
    private static final EntityDataAccessor<Boolean> the_trial_monolith$DATA_OVER_CLOCKER_ID = EntityHelper.DATA_OVER_CLOCKER_ID;
    @Unique
    private static final EntityDataAccessor<Boolean> the_trial_monolith$DATA_HIGH_DIMENSIONAL_BARRIER = EntityHelper.DATA_HIGH_DIMENSIONAL_BARRIER;
    @Unique
    private static final EntityDataAccessor<Boolean> the_trial_monolith$DATA_DIMENSIONAL_CORE = EntityHelper.DATA_DIMENSIONAL_CORE;

    @Unique
    private static final int the_trial_monolith$SOUL_DAMAGE_ID = the_trial_monolith$DATA_SOUL_DAMAGE_ID.getId();
    @Unique
    private static final int the_trial_monolith$SOUL_PROTECTION_ID = the_trial_monolith$DATA_SOUL_PROTECTION_ID.getId();
    @Unique
    private static final int the_trial_monolith$OVER_CLOCKER_ID = the_trial_monolith$DATA_OVER_CLOCKER_ID.getId();
    @Unique
    private static final int the_trial_monolith$HIGH_DIMENSIONAL_BARRIER_ID = the_trial_monolith$DATA_HIGH_DIMENSIONAL_BARRIER.getId();
    @Unique
    private static final int the_trial_monolith$DIMENSIONAL_CORE_ID = the_trial_monolith$DATA_DIMENSIONAL_CORE.getId();

    @Unique
    private float the_trial_monolith$internalSoulDamage = 0;
    @Unique
    private boolean the_trial_monolith$internalSoulProtection = false;
    @Unique
    private boolean the_trial_monolith$internalOverclocked = false;
    @Unique
    private boolean the_trial_monolith$internalHighDimensionalBarrier = false;
    @Unique
    private boolean the_trial_monolith$internalDimensionalCore = false;

    @Unique
    private boolean the_trial_monolith$isUpdating = false;

    @Unique
    private boolean the_trial_monolith$shouldBypass = false;
    @Unique
    private boolean the_trial_monolith$removed = false;

    @Unique
    private boolean the_trial_monolith$initialized = false;
    @Unique
    private int the_trial_monolith$lastTickCount = 0;

    protected EntityMixin(Class<Entity> baseClass) {
        super(baseClass);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    public void onInit(EntityType p_19870_, Level p_19871_, CallbackInfo ci) {
        this.entityData.define(the_trial_monolith$DATA_SOUL_DAMAGE_ID, 0f);
        this.entityData.define(the_trial_monolith$DATA_SOUL_PROTECTION_ID, false);
        this.entityData.define(the_trial_monolith$DATA_OVER_CLOCKER_ID, false);
        this.entityData.define(the_trial_monolith$DATA_HIGH_DIMENSIONAL_BARRIER, false);
        this.entityData.define(the_trial_monolith$DATA_DIMENSIONAL_CORE, false);

        the_trial_monolith$initialized = true;
    }

    public boolean the_trial_monolith$isOverClocked() {
        return the_trial_monolith$internalOverclocked;
    }

    public void the_trial_monolith$setOverClocked(boolean overClocked) {
        if (!the_trial_monolith$initialized) {
            return;
        }
        this.entityData.set(the_trial_monolith$DATA_OVER_CLOCKER_ID, overClocked);
    }

    @Override
    public float the_trial_monolith$getSoulDamage() {
        return the_trial_monolith$internalSoulDamage;
    }

    @Override
    public void the_trial_monolith$setSoulDamage(float soulDamage) {
        if (!the_trial_monolith$initialized) {
            return;
        }
        this.entityData.set(the_trial_monolith$DATA_SOUL_DAMAGE_ID, soulDamage);
    }

    @Override
    public boolean the_trial_monolith$isSoulProtected() {
        return the_trial_monolith$internalSoulProtection;
    }

    @Override
    public void the_trial_monolith$setSoulProtected(boolean soulDamage) {
        if (!the_trial_monolith$initialized) {
            return;
        }
        this.entityData.set(the_trial_monolith$DATA_SOUL_PROTECTION_ID, soulDamage);
    }

    @Override
    public boolean the_trial_monolith$hasHighDimensionalBarrier() {
        return the_trial_monolith$internalHighDimensionalBarrier;
    }

    @Override
    public void the_trial_monolith$setHighDimensionalBarrier(boolean highDimensionalBarrier) {
        if (!the_trial_monolith$initialized) {
            return;
        }
        this.entityData.set(the_trial_monolith$DATA_HIGH_DIMENSIONAL_BARRIER, highDimensionalBarrier);
    }

    @Override
    public boolean the_trial_monolith$hasDimensionalCore() {
        return the_trial_monolith$internalDimensionalCore;
    }

    @Override
    public void the_trial_monolith$setDimensionalCore(boolean dimensionalCore) {
        if (!the_trial_monolith$initialized) {
            return;
        }
        this.entityData.set(the_trial_monolith$DATA_DIMENSIONAL_CORE, dimensionalCore);
    }

    @Override
    public int the_trial_monolith$getLastTickCount() {
        return this.the_trial_monolith$lastTickCount;
    }

    @Override
    public void the_trial_monolith$updateLastTickCount() {
        this.the_trial_monolith$lastTickCount = this.tickCount;
    }

    @Override
    public void the_trial_monolith$markUpdating(boolean isUpdating) {
        this.the_trial_monolith$isUpdating = isUpdating;
    }

    @Override
    public boolean the_trial_monolith$isUpdating() {
        return the_trial_monolith$isUpdating;
    }

    @Inject(method = "load", at = @At("HEAD"))
    protected void loadMixin(CompoundTag pCompound, CallbackInfo ci) {
        try {
            the_trial_monolith$setSoulProtected(pCompound.getBoolean(EntityHelper.SOUL_PROTECTION_TAG));
            EntityHelper.setSoulDamageForce((Entity)(Object)this, pCompound.getFloat(EntityHelper.SOUL_DAMAGE_TAG));
            the_trial_monolith$setOverClocked(pCompound.getBoolean(EntityHelper.OVER_CLOCKED_TAG));
            the_trial_monolith$setHighDimensionalBarrier(pCompound.getBoolean(EntityHelper.HIGH_DIMENSIONAL_BARRIER_TAG));
            the_trial_monolith$setDimensionalCore(pCompound.getBoolean(EntityHelper.DIMENSIONAL_CORE_TAG));
        } catch (Exception ignored) {
        }
    }

    @Inject(method = "saveWithoutId", at = @At("HEAD"))
    protected void saveMixin(CompoundTag pCompound, CallbackInfoReturnable<CompoundTag> cir) {
        try {
            pCompound.putBoolean(EntityHelper.SOUL_PROTECTION_TAG, the_trial_monolith$isSoulProtected());
            pCompound.putFloat(EntityHelper.SOUL_DAMAGE_TAG, EntityHelper.getSoulDamage((Entity)(Object)this));
            pCompound.putBoolean(EntityHelper.OVER_CLOCKED_TAG, the_trial_monolith$isOverClocked());
            pCompound.putBoolean(EntityHelper.HIGH_DIMENSIONAL_BARRIER_TAG, the_trial_monolith$hasHighDimensionalBarrier());
            pCompound.putBoolean(EntityHelper.DIMENSIONAL_CORE_TAG, the_trial_monolith$hasDimensionalCore());
        } catch (Exception ignored) {
        }
    }

    @Inject(method = "changeDimension(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraftforge/common/util/ITeleporter;)Lnet/minecraft/world/entity/Entity;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;removeAfterChangingDimensions()V", remap = true), remap = false)
    protected void changeDimensionBeforeMixin(ServerLevel pLevel, ITeleporter teleporter, CallbackInfoReturnable<Entity> cir) {
        if (!((Object)this instanceof Entity entity)) {
            return;
        }
        EntityHelper.setBypassProtection(entity, true);
    }

    @Inject(method = "changeDimension(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraftforge/common/util/ITeleporter;)Lnet/minecraft/world/entity/Entity;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;removeAfterChangingDimensions()V", remap = true, shift = At.Shift.AFTER), remap = false)
    protected void changeDimensionAfterMixin(ServerLevel pLevel, ITeleporter teleporter, CallbackInfoReturnable<Entity> cir) {
        if (!((Object)this instanceof Entity entity)) {
            return;
        }
        EntityHelper.setBypassProtection(entity, false);
    }

    @Override
    public boolean the_trial_monolith$shouldBypass() {
        return the_trial_monolith$shouldBypass || the_trial_monolith$removed;
    }

    @Override
    public void the_trial_monolith$setShouldBypass(boolean shouldBypass) {
        this.the_trial_monolith$shouldBypass = shouldBypass;
    }

    @Inject(method = "remove", at=@At("HEAD"), cancellable = true)
    public void removeMixin(Entity.RemovalReason pRemovalReason, CallbackInfo ci) {
        if (!((Object)this instanceof Entity entity)) {
            return;
        }
        if (EntityHelper.shouldBypassProtection(entity)) {
            this.the_trial_monolith$removed = true;
            return;
        }
        if (EntityHelper.cannotBeRemoved(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "setRemoved", at=@At("HEAD"), cancellable = true)
    public void setRemovedMixin(Entity.RemovalReason pRemovalReason, CallbackInfo ci) {
        if (!((Object)this instanceof Entity entity)) {
            return;
        }
        if (EntityHelper.shouldBypassProtection(entity)) {
            this.the_trial_monolith$removed = true;
            return;
        }
        if (EntityHelper.cannotBeRemoved(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "onSyncedDataUpdated(Lnet/minecraft/network/syncher/EntityDataAccessor;)V", at=@At("HEAD"))
    public void onSyncedDataUpdatedMixin(EntityDataAccessor<?> dataAccessor, CallbackInfo ci) {
        if (!the_trial_monolith$initialized) {
            return;
        }
        if (dataAccessor == null || dataAccessor.getClass() != EntityDataAccessor.class) {
            return;
        }
        int id = dataAccessor.getId();
        if (id == the_trial_monolith$SOUL_DAMAGE_ID) {
            the_trial_monolith$internalSoulDamage = this.entityData.get(the_trial_monolith$DATA_SOUL_DAMAGE_ID);
        } else if (id == the_trial_monolith$SOUL_PROTECTION_ID) {
            the_trial_monolith$internalSoulProtection = this.entityData.get(the_trial_monolith$DATA_SOUL_PROTECTION_ID);
        } else if (id == the_trial_monolith$OVER_CLOCKER_ID) {
            the_trial_monolith$internalOverclocked = this.entityData.get(the_trial_monolith$DATA_OVER_CLOCKER_ID);
        } else if (id == the_trial_monolith$HIGH_DIMENSIONAL_BARRIER_ID) {
            the_trial_monolith$internalHighDimensionalBarrier = this.entityData.get(the_trial_monolith$DATA_HIGH_DIMENSIONAL_BARRIER);
        } else if (id == the_trial_monolith$DIMENSIONAL_CORE_ID) {
            the_trial_monolith$internalDimensionalCore = this.entityData.get(the_trial_monolith$DATA_DIMENSIONAL_CORE);
        }
    }

    @Override
    public boolean the_trial_monolith$isInitialized() {
        return the_trial_monolith$initialized;
    }

    @Override
    public void the_trial_monolith$markInitialized() {
        the_trial_monolith$initialized = true;
    }
}
