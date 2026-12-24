package net.minecraft.src;
import net.minecraft.client.sound.SoundRepository;
import java.io.File;
                                                                         
public class SoundPool {
 public SoundPoolEntry getRandomSoundFromSoundPool(String key){
  var repo=SoundRepository.SOUNDS;if(repo==null||key==null)return null;var entry=repo.getSoundEntry(com.legacybridge.LegacySoundAssets.nativeKey(key));if(entry==null||entry.getURL()==null)return null;return new SoundPoolEntry(entry.name,entry.getURL());
 }
 public SoundPoolEntry getRandomSound(){var repo=SoundRepository.SOUNDS;if(repo==null)return null;var keys=repo.getAllKeys();if(keys.isEmpty())return null;var key=keys.stream().skip(java.util.concurrent.ThreadLocalRandom.current().nextInt(keys.size())).findFirst().orElse(null);return getRandomSoundFromSoundPool(key);}
 public SoundPoolEntry addSound(String name,File file){try{return file!=null&&file.isFile()?new SoundPoolEntry(name,file.toURI().toURL()):null;}catch(java.net.MalformedURLException e){return null;}}
}
