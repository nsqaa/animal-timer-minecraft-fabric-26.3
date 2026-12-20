package dev.nsqaa.animaltimer.mixin;

import dev.nsqaa.animaltimer.AnimalTimerAgeAccess;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Synchronizes the vanilla age counter to clients. Vanilla only synchronizes
 * the baby/adult state, not the exact number of age ticks remaining.
 *
 * Minecraft 26.3 is unobfuscated, so this mixin targets the runtime names
 * directly and must not be passed through legacy obfuscation mappings.
 */
@Mixin(value = AgeableMob.class, remap = false)
public abstract class AgeableMobMixin implements AnimalTimerAgeAccess {
    @Unique
    private static final EntityDataAccessor<Integer> animalTimer$SYNCED_AGE =
        SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.INT);

    @Inject(method = "defineSynchedData", at = @At("TAIL"), remap = false)
    private void animalTimer$defineSyncedAge(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(animalTimer$SYNCED_AGE, 0);
    }

    @Inject(method = "setAge", at = @At("TAIL"), remap = false)
    private void animalTimer$syncAfterSetAge(int newAge, CallbackInfo ci) {
        animalTimer$syncCurrentAge();
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = false)
    private void animalTimer$syncAfterLoad(ValueInput input, CallbackInfo ci) {
        animalTimer$syncCurrentAge();
    }

    @Inject(method = "aiStep", at = @At("TAIL"), remap = false)
    private void animalTimer$syncAgeOncePerSecond(CallbackInfo ci) {
        AgeableMob self = (AgeableMob) (Object) this;
        if (self instanceof Animal && !self.level().isClientSide() && self.tickCount % 20 == 0) {
            animalTimer$syncCurrentAge();
        }
    }

    @Unique
    private void animalTimer$syncCurrentAge() {
        AgeableMob self = (AgeableMob) (Object) this;
        if (self instanceof Animal && !self.level().isClientSide()) {
            int currentAge = self.getAge();
            int lastSyncedAge = self.getEntityData().get(animalTimer$SYNCED_AGE);

            // Sync the first value, the zero transition, and then once per second.
            if (currentAge == 0 || lastSyncedAge == 0
                || Math.abs((long) currentAge - lastSyncedAge) >= 20L) {
                self.getEntityData().set(animalTimer$SYNCED_AGE, currentAge);
            }
        }
    }

    @Override
    @Unique
    public int animalTimer$getSyncedAge() {
        AgeableMob self = (AgeableMob) (Object) this;
        return self.getEntityData().get(animalTimer$SYNCED_AGE);
    }
}
