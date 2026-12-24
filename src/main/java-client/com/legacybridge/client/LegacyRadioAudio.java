package com.legacybridge.client;
import com.legacybridge.FabricPaths;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.client.option.GameSettings;
import java.nio.file.*;
import java.util.*;
import java.io.*;
                                                                           
public final class LegacyRadioAudio{
 private static Path root(){return FabricPaths.gameDir().resolve("resources/mod/streaming/radio");}
 private static boolean valid(Path p){
  if(!Files.isRegularFile(p)||Files.isSymbolicLink(p)||!p.getFileName().toString().endsWith(".ogg"))return false;
  try(InputStream in=Files.newInputStream(p)){return Arrays.equals(in.readNBytes(4),new byte[]{79,103,103,83});}catch(IOException e){return false;}
 }
 public static List<String> tracks(){
  if(!Files.isDirectory(root()))return List.of();
  try(var stream=Files.list(root())){return stream.filter(LegacyRadioAudio::valid).map(p->{String n=p.getFileName().toString();return n.substring(0,n.length()-4);}).sorted().toList();}catch(IOException e){return List.of();}
 }
 private static Object system(){
  try{return SoundEngine.class.getMethod("getSoundSystem").invoke(null);}
  catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
 }
 private static void invoke(Object ss,String method,Class<?>[] types,Object... args){
  try{ss.getClass().getMethod(method,types).invoke(ss,args);}
  catch(ReflectiveOperationException e){throw new IllegalStateException("Radio native "+method,e);}
 }
 public static void play(String song,int x,int y,int z){
  if(song==null||song.contains("/")||song.contains("\\"))return;
  Path file=root().resolve(song+".ogg");if(!valid(file))return;
  Object ss=system();if(ss==null)return;
  try{
   invoke(ss,"stop",new Class<?>[]{String.class},SoundEngine.STREAMING);
   invoke(ss,"stop",new Class<?>[]{String.class},SoundEngine.BG_MUSIC);
   invoke(ss,"newStreamingSource",new Class<?>[]{boolean.class,String.class,java.net.URL.class,String.class,boolean.class,float.class,float.class,float.class,int.class,float.class},true,SoundEngine.STREAMING,file.toUri().toURL(),file.getFileName().toString(),false,(float)x,(float)y,(float)z,2,64f);
   invoke(ss,"setPitch",new Class<?>[]{String.class,float.class},SoundEngine.STREAMING,1f);
   invoke(ss,"setVolume",new Class<?>[]{String.class,float.class},SoundEngine.STREAMING,GameSettings.MASTER_VOLUME.value);
   invoke(ss,"play",new Class<?>[]{String.class},SoundEngine.STREAMING);
  }catch(java.net.MalformedURLException e){throw new IllegalArgumentException(e);}
 }
 public static void volume(int amount){
  Object ss=system();if(ss==null)return;
  amount=Math.min(2,amount);if(amount==1)amount=0;
  invoke(ss,"setVolume",new Class<?>[]{String.class,float.class},SoundEngine.STREAMING,(1+amount)*.5f*GameSettings.MASTER_VOLUME.value);
 }
}
