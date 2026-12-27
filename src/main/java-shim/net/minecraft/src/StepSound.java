package net.minecraft.src;

public class StepSound {
        public final String stepSoundName;
        public final float stepSoundVolume;
        public final float stepSoundPitch;
        private final String breakSoundName;

        public StepSound(String name, float volume, float pitch) {
                this(name, volume, pitch, null);
        }

        StepSound(String name, float volume, float pitch, String breakSoundName) {
                this.breakSoundName = breakSoundName;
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


        public String stepSoundDir() {
                return breakSoundName != null ? breakSoundName : eventName();
        }


        public String stepSoundDir2() {
                return eventName();
        }

        public net.minecraft.core.sound.BlockSound lb$nativeSound() {
                return new net.minecraft.core.sound.BlockSound(stepSoundDir2(), stepSoundDir(), getVolume(), getPitch());
        }

        private String eventName() {
                return stepSoundName.startsWith("step.") ? stepSoundName : "step." + stepSoundName;
        }
}
