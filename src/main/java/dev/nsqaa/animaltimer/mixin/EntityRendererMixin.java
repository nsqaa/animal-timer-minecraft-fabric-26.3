package dev.nsqaa.animaltimer.mixin;

import java.util.Locale;

import dev.nsqaa.animaltimer.AnimalTimerAgeAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.animal.Animal;

/**
 * Adds one compact vanilla-style label to animals that have an active age timer.
 * A negative age is a baby growing up; a positive age is the parent's
 * post-breeding cooldown. Both values come from vanilla's synced entity age.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(
        method = "extractNameTags(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FDD)V",
        at = @At("TAIL")
    )
    private void animalTimer$addTimerLabel(
        Entity entity,
        EntityRenderState renderState,
        float partialTick,
        double nameTagDistance,
        double belowNameDistance,
        CallbackInfo ci
    ) {
        if (!(entity instanceof Animal animal)) {
            return;
        }

        if (!(animal instanceof AnimalTimerAgeAccess ageAccess)) {
            return;
        }
        int age = ageAccess.animalTimer$getSyncedAge();
        if (age == 0 || renderState.isInvisible) {
            return;
        }

        // Keep the same distance limit used by vanilla name tags.
        if (renderState.distanceToCameraSq > nameTagDistance * nameTagDistance) {
            return;
        }

        boolean growing = age < 0;
        String time = formatTicks(Math.abs((long) age));

        MutableComponent timer = Component.translatable(
            growing ? "animal_timer.growing" : "animal_timer.breeding",
            time
        ).withStyle(ChatFormatting.GRAY);

        // Keep custom animal names, but append the timer on the same line.
        // This avoids creating a second vertically stacked nameplate.
        MutableComponent label = Component.empty();
        if (renderState.nameTag != null) {
            label.append(renderState.nameTag);
            label.append(Component.literal("  ·  ").withStyle(ChatFormatting.DARK_GRAY));
        }
        label.append(timer);

        renderState.nameTag = label;
        renderState.nameTagAttachment = entity.getAttachments().getNullable(
            EntityAttachment.NAME_TAG,
            0,
            entity.getYRot(partialTick)
        );
    }

    /** Converts vanilla age ticks to a readable countdown at 20 ticks/second. */
    private static String formatTicks(long ticks) {
        long totalSeconds = (ticks + 19L) / 20L;
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;

        if (hours > 0L) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.ROOT, "%02d:%02d", minutes, seconds);
    }
}
