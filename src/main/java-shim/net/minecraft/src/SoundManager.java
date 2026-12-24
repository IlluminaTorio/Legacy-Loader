package net.minecraft.src;

   
                                                                          
                                       
   
public class SoundManager {
                                                         
        public void playSoundFX(String sound, float volume, float pitch) {
                com.legacybridge.BridgeRuntime.shimPlaySoundFX(sound, volume, pitch);
        }

        public void playSound(String key, float x, float y, float z, float volume, float pitch) {
                if (key == null) return;
                var mc = net.minecraft.client.Minecraft.getMinecraft();
                if (mc != null && mc.sndManager != null) mc.sndManager.playSoundAt(key,
                        net.minecraft.core.sound.SoundCategory.WORLD_SOUNDS, x, y, z, volume, pitch);
        }
}
