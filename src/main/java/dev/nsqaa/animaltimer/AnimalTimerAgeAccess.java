package dev.nsqaa.animaltimer;

/** Access to the server-synchronized age value added by AgeableMobMixin. */
public interface AnimalTimerAgeAccess {
    int animalTimer$getSyncedAge();
}
