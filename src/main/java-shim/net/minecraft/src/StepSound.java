package net.minecraft.src;

public class StepSound {
        public final String stepSoundName;
        public final float stepSoundVolume;
        public final float stepSoundPitch;

        public StepSound(String name, float volume, float pitch) {
                this.stepSoundName = name;
                this.stepSoundVolume = volume;
                this.stepSoundPitch = pitch;
        }

                                                                   
        public float getVolume() {
                return stepSoundVolume;
        }

        public float getPitch() {
                return stepSoundPitch;
        }

        public String stepSoundDir2() {
                return stepSoundName;
        }
}
