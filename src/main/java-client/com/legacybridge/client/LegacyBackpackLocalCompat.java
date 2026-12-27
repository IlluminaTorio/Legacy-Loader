package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.*;
import net.minecraft.core.entity.projectile.ProjectileArrow;
import net.minecraft.core.world.World;
import java.util.Objects;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.lang.reflect.Field;
import com.mojang.nbt.tags.CompoundTag;



public final class LegacyBackpackLocalCompat {
 private static final String ORIGINAL="8573c250c8d8686f7b66f4e204f7712389ca4f89d4f82751011f869b404e47fd";
 private record Binding(Item pack,Item quiver,net.minecraft.src.IInventory b,net.minecraft.src.IInventory q,Field world,Object owner){}
 private static Binding binding;
 private LegacyBackpackLocalCompat(){}
 private static Binding exact(){
  if(binding!=null)return binding;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!c.entryClasses.contains("mod_Backpack"))continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;var e=zip.getEntry(root+"mod_Backpack.class");if(e==null)continue;
    try(var in=zip.getInputStream(e)){if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()))))continue;}
    var cl=Class.forName("mod_Backpack",false,c.classLoader);
    var p=(Item)cl.getField("iBACKPACK").get(null);var q=(Item)cl.getField("iQUIVER").get(null);
    if(p==q||LegacyBuiltinArmor.profile(p)==null||LegacyBuiltinArmor.profile(q)==null)continue;
    var b=(net.minecraft.src.IInventory)cl.getField("backpack").get(null);var qu=(net.minecraft.src.IInventory)cl.getField("quiver").get(null);
    if(b.getSizeInventory()!=18||qu.getSizeInventory()!=4)continue;
    var field=cl.getDeclaredField("worldObj");field.setAccessible(true);
    Object owner=c.baseMods.stream().filter(m->m.getClass()==cl).findFirst().orElse(null);if(owner==null)continue;
    binding=new Binding(p,q,b,qu,field,owner);return binding;
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }


 public static synchronized boolean beforeTick(Object source,Object game){
  return game instanceof Minecraft mc&&prepare(source,mc);
 }
 public static synchronized boolean beforeGui(Object source){
  return prepare(source,Minecraft.getMinecraft());
 }
 private static boolean prepare(Object source,Minecraft mc){
  try{
   var x=exact();if(x==null||x.owner()!=source||mc==null)return false;
   World next=mc.currentWorld;
   if(next==null||next.isClientSide||mc.thePlayer==null||mc.thePlayer.world!=next
       ||!(mc.playerController instanceof net.minecraft.client.player.controller.PlayerControllerSP))next=null;
   World old=(World)x.world().get(null);
   if(old!=next){
    if(old!=null){


     if(!LegacyBackpackCompat.saveStorage(source,old))return false;
     clear(x);x.world().set(null,null);
    }
    if(next==null)return false;
    if(!LegacyBackpackCompat.loadStorage(source,next))return false;
    x.world().set(null,next);
   }
   return next!=null;
  }catch(Exception|LinkageError failure){Logger.warn("[backpack-r4] world binding refused: "+failure);return false;}
 }
 private static void clear(Binding x){LegacyBackpackCompat.clearOnLoad(x.b());LegacyBackpackCompat.clearOnLoad(x.q());}


 public static synchronized void beforeClose(World world){
  if(world==null||world.isClientSide)return;
  try{
   var x=exact();if(x==null||x.world().get(null)!=world)return;
   if(!LegacyBackpackCompat.saveStorage(x.owner(),world))return;
   clear(x);x.world().set(null,null);
  }catch(Exception|LinkageError failure){Logger.warn("[backpack-r4] local close retained: "+failure);}
 }
 private static Binding forLocal(Player p){
  if(p==null||p.world==null||p.world.isClientSide)return null;
  try{
   var mc=Minecraft.getMinecraft();
   if(mc==null||mc.thePlayer!=p||mc.currentWorld!=p.world||!(mc.playerController instanceof net.minecraft.client.player.controller.PlayerControllerSP))return null;
   Binding x=exact();if(x==null||x.world().get(null)!=p.world)return null;
   return x;
  }catch(Exception|LinkageError ignored){return null;}
 }
 public static void close(Player p){
  if(forLocal(p)==null)return;
  var mc=Minecraft.getMinecraft();
  if(mc.currentScreen instanceof LegacyGuiHost host){
   Object delegate=host.legacyDelegate();
   if(delegate!=null&&(delegate.getClass().getName().equals("GuiBackpack")||delegate.getClass().getName().equals("GuiQuiver")))LegacyGuiBridge.displayGuiScreen(null);
  }
 }
 private static boolean equipped(Player p,Item item){var s=p.getItemInArmorSlot(HumanArmorShape.CHEST);return s!=null&&s.getItem()==item&&s.stackSize>0;}

 private static boolean stable(ItemStack s){
  if(s==null||s.stackSize<=0||s.getItem()==null||(s.getData()!=null&&!s.getData().getValues().isEmpty()))return false;
  try{
   var tag=new CompoundTag();net.minecraft.src.ItemStack.of(s).writeToNBT(tag);
   var reread=new net.minecraft.src.ItemStack(tag).toCore();
   return reread!=null&&reread.getItem()==s.getItem()&&reread.getMetadata()==s.getMetadata()&&reread.stackSize==s.stackSize;
  }catch(RuntimeException e){return false;}
 }
 private static boolean insert(net.minecraft.src.IInventory dest,ItemStack add){
  if(!stable(add))return false;
  int before=add.stackSize;
  for(int j=0;j<2&&add.stackSize>0;j++)for(int i=0;i<dest.getSizeInventory()&&add.stackSize>0;i++){
   var old=dest.getStackInSlot(i);var value=old==null?null:old.toCore();
   if(j==0&&(value==null||!stable(value)||!value.canStackWith(add)))continue;
   if(j==1&&old!=null)continue;
   int size=value==null?0:value.stackSize;
   int cap=Math.min(dest.getInventoryStackLimit(),add.getMaxStackSize());int n=Math.min(add.stackSize,cap-size);if(n<=0)continue;
   var copy=(value==null?add:value).copy();copy.stackSize=size+n;
   dest.setInventorySlotContents(i,net.minecraft.src.ItemStack.of(copy));add.stackSize-=n;
  }
  return before>add.stackSize;
 }
 public static boolean quiverFirst(Player p,ItemStack stack){
  Binding x=forLocal(p);return x!=null&&equipped(p,x.quiver())&&stack!=null&&stack.getItem()==Items.AMMO_ARROW&&insert(x.q(),stack);
 }
 public static boolean backpackLast(Player p,ItemStack stack){
  Binding x=forLocal(p);return x!=null&&equipped(p,x.pack())&&insert(x.b(),stack);
 }
 public static boolean fire(Player p,World world,ItemStack bow){
  Binding x=forLocal(p);if(x==null||world!=p.world||!equipped(p,x.quiver()))return false;
  for(int i=0;i<x.q().getSizeInventory();i++){
   var old=x.q().getStackInSlot(i);if(old==null)continue;
   var arrow=old.toCore();
   if(arrow==null||arrow.getItem()!=Items.AMMO_ARROW||!stable(arrow))return false;
   var projectile=new ProjectileArrow(world,p,true,0);
   if(!world.entityJoinedWorld(projectile))return false;
   arrow.stackSize--;x.q().setInventorySlotContents(i,arrow.stackSize==0?null:net.minecraft.src.ItemStack.of(arrow));
   bow.damageItem(1,p);
   world.playSoundAtEntity(p,p,"random.bow",0.3f,1f/(world.rand.nextFloat()*0.4f+0.8f));
   return true;
  }
  return false;
 }
}
