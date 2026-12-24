package com.legacybridge.client;
import java.io.File;
import net.minecraft.client.Minecraft;
                                                                          
                                                                              
public final class LegacyMAtmosAudio {
 private LegacyMAtmosAudio(){}
 public static void reloadOriginalResources(File ignored,Minecraft mc){net.minecraft.client.sound.SoundRepository.reload();}
}
