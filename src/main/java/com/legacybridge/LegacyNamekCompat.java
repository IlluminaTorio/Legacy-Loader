package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import java.security.MessageDigest;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.src.*;
import com.legacybridge.bridge.LegacyEngineBridge;

                                                                          
                                                                          
                                                             
public final class LegacyNamekCompat {
 private static final String SELF="com/legacybridge/LegacyNamekCompat";
 private static final Map<String,String> HASHES=Map.of(
  "BlockNamekChest","65d9d057f6a434d19498504208734f0c6db8aa7d8e9761c5dd99472a7d9528ff",
  "BlockNamekWorkbench","bb2511145a2da7bdfb51bba5c9c78dd8f5440278b6cda6426fd3993ca070d6f1",
  "BlockIceWorkbench","ad5bada1f0ded7bdeca0d3b4a73ed3baa3bbfb36ec4d1467346dcc49abad0ef4",
  "BlockSkyWorkbench","df1677504ac4edbf813c67402d3a88222b7a02f952b6864bee45b560982c98cb",
  "BlockFreezer","391b3679e2158f65c25bc3490c432df84ce3f22fb890f36a01ea1cb91f639aa9",
  "BlockRepair","3115094cca420cef0aa9ca893b7e9ca5a8b7dd993d73da30b9408a7deec0c745");
 private static boolean verified;
 private static LegacyModContainer owner;
 private static ClassLoader loader;
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);String n=r.getClassName(),expected=HASHES.get(n);
  if(expected==null||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(expected))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;
  for(var m:c.methods)for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode x&&x.owner.equals("gs")){
   String desc=switch(x.name){
    case "displayGUINamekChest"->"(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/src/IInventory;)V";
    case "displayNamekWorkbenchGUI","displayIceWorkbenchGUI","displaySkyWorkbenchGUI"->"(Lnet/minecraft/core/entity/player/Player;III)V";
    case "displayGUIFreezer","displayGUIRepair"->"(Lnet/minecraft/core/entity/player/Player;Ljava/lang/Object;)V";
    default->null;};
   if(desc!=null){m.instructions.set(x,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,x.name,desc,false));count++;}
  }
  if(count!=1){Logger.warn("[Namek] expected one source GUI call in "+n+", saw "+count);return b;}
  verified=true;var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[Namek] source GUI patch failed "+e);return b;}}
 public static void registerTiles(){
  if(!verified)return;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_Namek")){owner=c;loader=m.getClass().getClassLoader();break;}
  if(loader==null)return;
  for(String[] pair:new String[][]{{"TileEntityNamekChest","NamekChest"},{"TileEntityFreezer","Freezer"},{"TileEntityRepair","Repair"}}){
   try{Class<?> te=Class.forName(pair[0],true,loader);BridgeRuntime.pushOwner(owner);try{BridgeRuntime.shimRegisterTileEntity(loader,te,pair[1]);}finally{BridgeRuntime.popOwner();}}
   catch(ClassNotFoundException absent){                                         }
   catch(Throwable e){Logger.warn("[Namek] source tile registration "+pair[0]+": "+e);}
  }
 }
 private static final Map<LegacyModContainer,Boolean> exactArchive=new WeakHashMap<>();
 public static synchronized boolean isArchive(LegacyModContainer c){return c!=null&&exactArchive.computeIfAbsent(c,LegacyNamekCompat::detectArchive);}
 private static boolean detectArchive(LegacyModContainer c){
  if(c==null||c.jar==null)return false;
  try(var z=new java.util.zip.ZipFile(c.jar)){
   var root=c.classRoot==null?"":c.classRoot;var e=z.getEntry(root+"mod_Namek.class");if(e==null)e=z.getEntry("mod_Namek.class");if(e==null)return false;
   var sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
   return sha.equals("c40fe9c442c45321643c286f9ce0439e565d902633d27834a3893b997463861c")||sha.equals("fa9ac21f77a6c55a031b41e2bc84e95954a9000a862d453eeafe68b8887af16b");
  }catch(Exception e){return false;}
 }
 private static final Map<String,java.awt.image.BufferedImage> portalArt=new HashMap<>();
 private static java.awt.image.BufferedImage frames(String name){
  if(loader==null)return null;if(portalArt.containsKey(name))return portalArt.get(name);
  BridgeRuntime.pushOwner(owner);try{
   var fx=(TextureFX)Class.forName("TexturePortal"+name+"FX",true,loader).getConstructor().newInstance();
   var strip=new java.awt.image.BufferedImage(16,512,java.awt.image.BufferedImage.TYPE_INT_ARGB);
   for(int f=0;f<32;f++){fx.onTick();for(int y=0;y<16;y++)for(int x=0;x<16;x++){int o=(y*16+x)*4;byte[] b=fx.imageData;strip.setRGB(x,16*f+y,(b[o+3]&255)<<24|(b[o]&255)<<16|(b[o+1]&255)<<8|(b[o+2]&255));}}
   portalArt.put(name,strip);return strip;
  }catch(ClassNotFoundException e){return null;}catch(Throwable e){Logger.warn("[Namek] original portal art "+name+": "+e);return null;}finally{BridgeRuntime.popOwner();}
 }
 public static java.awt.image.BufferedImage firstPortalFrame(String cls){
  if(!Set.of("BlockPortalNamek","BlockPortalIce","BlockPortalSky").contains(cls))return null;
  var f=frames(cls.substring("BlockPortal".length()));return f==null?null:f.getSubimage(0,0,16,16);
 }
 public static void writePortalArt(java.io.File root){
  if(loader==null)return;for(var e:LegacyContentRegistry.blocks())if(e.registered&&e.shimBlock!=null&&Set.of("BlockPortalNamek","BlockPortalIce","BlockPortalSky").contains(e.shimBlock.getClass().getName()))try{
   var f=frames(e.shimBlock.getClass().getName().substring("BlockPortal".length()));if(f==null)continue;
   var path=new java.io.File(root,e.modId+"/textures/block/"+e.slug+".png");path.getParentFile().mkdirs();javax.imageio.ImageIO.write(f,"png",path);
   java.nio.file.Files.writeString(new java.io.File(path.getPath()+".mcmeta").toPath(),"{\"animation\":{\"frametime\":1}}\n");
  }catch(Exception ex){Logger.warn("[Namek] original portal art write "+ex);}
 }
 private static void gui(Player p,String name,Object tile,Class<?>[] sig,Object... args){
  if(p==null||loader==null)return;
  BridgeRuntime.pushOwner(owner);
  try{var c=Class.forName(name,true,loader);var g=(GuiScreen)c.getConstructor(sig).newInstance(args);LegacyGuiBridge.openGui(p,tile,g);}
  catch(ReflectiveOperationException e){throw new IllegalStateException("Original "+name+" failed",e);}
  finally{BridgeRuntime.popOwner();}
 }
 public static void displayGUINamekChest(Player p,IInventory tile){
  gui(p,"GuiNamekChest",tile,new Class<?>[]{IInventory.class,IInventory.class},LegacyEngineBridge.getInventoryPlayer(p),tile);
 }
 private static void workbench(Player p,String name,int x,int y,int z){
  gui(p,name,null,new Class<?>[]{InventoryPlayer.class,World.class,int.class,int.class,int.class},LegacyEngineBridge.getInventoryPlayer(p),p.world,x,y,z);
 }
 public static void displayNamekWorkbenchGUI(Player p,int x,int y,int z){workbench(p,"GuiNamekCrafting",x,y,z);}
 public static void displayIceWorkbenchGUI(Player p,int x,int y,int z){workbench(p,"GuiIceCrafting",x,y,z);}
 public static void displaySkyWorkbenchGUI(Player p,int x,int y,int z){workbench(p,"GuiSkyCrafting",x,y,z);}
 private static void machine(Player p,String name,Object tile){
  if(tile==null)throw new IllegalStateException("Missing original "+name+" tile");
  gui(p,name,tile,new Class<?>[]{InventoryPlayer.class,tile.getClass()},LegacyEngineBridge.getInventoryPlayer(p),tile);
 }
 public static void displayGUIFreezer(Player p,Object tile){machine(p,"GuiFreezer",tile);}
 public static void displayGUIRepair(Player p,Object tile){machine(p,"GuiRepair",tile);}
}
