package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Map;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
                                                                  
public final class LegacyWirelessCompat{
 private static final String SELF="com/legacybridge/LegacyWirelessCompat";
 private static final Map<String,String> HASHES=Map.ofEntries(
 Map.entry("BlockRedstoneWirelessT","99ef0aab2e1afc1e025d274a2fbbbb5935d7d7670263e11434098dc9e410fb26"),
 Map.entry("BlockRedstoneWirelessR","f4b46c96e8d038a9062800dd7ca0ce015cc07a3fff0b33092b1c4f181c61d421"),
 Map.entry("BlockRedstoneWirelessClocker","15dffcbd936f3165c77a83d749c5cc042920dfcfbef14063ef78e284b85eb791"),
 Map.entry("TextureTriangulatorFX","b7acc9955a9f23cc4f456ad64a90b3a10b0b4547b6fdcbf01e4e24b0b4ba4f0a"),
 Map.entry("RedstoneEtherFrequency","0a7905a8262debdc6ad3f961808f83e1daf9f4d72ae72b008e687423962dcede"),
 Map.entry("TileEntityRedstoneWirelessClocker","65078f884b118c46f2a90ad3551afc197755c06e72a804e2045a227f77e9ec1d"),
 Map.entry("ThreadWirelessClocker","97529693da70af2dd17ef72b9f71857e402c914fe105431c1198d8a88173ccfb"),
 Map.entry("GuiRedstoneWirelessRemote","4655c76ea89cc4cd784d9937118c63596794cd5bdd44a9aacb0dc1643c585225"),
 Map.entry("ThreadWirelessRemote","acb11f33e8d971c36d83940c7097605f938a63da1c147a0cddc87f897bdc4f29"),
 Map.entry("TileEntityRedstoneWireless","cb9b65f85239b7c7953278ad787493d5c98be24a01efd42985f3620bc4213480"),
 Map.entry("TileEntityRedstoneWirelessT","594bb40a3d8c668b377ec9668bd4a1e0252e661a994a925c6fc69f865ced8b9e"),
 Map.entry("TileEntityRedstoneWirelessR","199af28282505294e59e07487434bdbf30873a611d849b39492966c69d2f6aba"),
 Map.entry("GuiRedstoneWirelessSniffer","95459a85f77cbded2871db1d2c561e07c586c2d4fab4fbb83ea4515234cb46ea"));
 public static net.minecraft.src.TileEntity createTile(net.minecraft.src.BlockContainer block,World world,int x,int y,int z){
  var at=new TilePos(x,y,z);var existing=world.getTileEntity(at);
  if(existing instanceof net.minecraft.src.TileEntity legacy&&existing.getClass().getName().startsWith("TileEntityRedstoneWireless"))return legacy;
  var tile=block.lb$getBlockEntityShim();return tile instanceof net.minecraft.src.TileEntity legacy?legacy:null;
 }
 public static boolean block(LegacyContentRegistry.PendingBlock p){return p!=null&&p.shimBlock!=null&&("wirelessredstone".equals(p.modId)||"wirelessclocker".equals(p.modId))&&p.shimBlock.getClass().getName().startsWith("BlockRedstoneWireless");}
 public static int[] closest(Object frequency,int x,int z){
  try{var map=(java.util.Map<?,?>)frequency.getClass().getField("txs").get(frequency);double best=Double.POSITIVE_INFINITY;int[] result=null;
   for(Object node:new java.util.ArrayList<>(map.keySet())){
    var c=node.getClass();if(!c.getField("state").getBoolean(node))continue;int i=c.getField("i").getInt(node),k=c.getField("k").getInt(node);
    double distance=(double)(i-x)*(i-x)+(double)(k-z)*(k-z);if(distance<best){best=distance;result=new int[]{i,k};}
   }return result;
  }catch(ReflectiveOperationException|RuntimeException failure){Logger.warn("[wireless] original closest "+failure);return null;}
 }
                                                                                  
 public static void receiverMetadata(World world,int x,int y,int z,int meta){
  var pos=new TilePos(x,y,z);
  world.setBlockData(pos,meta);world.markBlockNeedsUpdate(pos);
 }
 public static void syncCoords(net.minecraft.src.TileEntity tile,int[] coords){
  if(tile.worldObj==null||tile.tilePos==null||coords==null||coords.length!=3)return;
  var pos=tile.tilePos;
  if(coords[0]==pos.x()&&coords[1]==pos.y()&&coords[2]==pos.z())return;
  coords[0]=pos.x();coords[1]=pos.y();coords[2]=pos.z();
  try{tile.getClass().getField("firstTick").setBoolean(tile,true);}catch(ReflectiveOperationException e){Logger.warn("[wireless] coordinate restore "+e);}
 }
 public static void changed(net.minecraft.src.TileEntity tile){if(tile.worldObj!=null)tile.setChanged();}
 private record ClockCounter(int period,int elapsed){}
 private static final java.util.WeakHashMap<Object,ClockCounter> CLOCKS=new java.util.WeakHashMap<>();
 public static void clockTick(net.minecraft.src.TileEntity tile){
  try{
   var world=tile.worldObj;if(world==null||world.isClientSide)return;
   var pos=tile.tilePos;if(pos==null||world.getTileEntity(pos)!=tile)return;
   var clazz=tile.getClass();var logic=world.getBlockType(pos).getLogic();
   boolean powered=world.hasNeighborSignal(pos)||world.hasDirectSignal(pos);
   clazz.getMethod("setClockState",boolean.class).invoke(tile,powered);
   int period=((Number)clazz.getMethod("getClockFreq").invoke(tile)).intValue();
   boolean active=(world.getBlockData(pos)&1)!=0;
   if(!powered){CLOCKS.remove(tile);if(active)logic.getClass().getMethod("setState",World.class,int.class,int.class,int.class,boolean.class).invoke(logic,world,pos.x(),pos.y(),pos.z(),false);return;}
   var old=CLOCKS.get(tile);int elapsed=old==null||old.period()!=period?50:old.elapsed()+50;
   if(elapsed>=period){logic.getClass().getMethod("setState",World.class,int.class,int.class,int.class,boolean.class).invoke(logic,world,pos.x(),pos.y(),pos.z(),!active);elapsed-=period;}
   CLOCKS.put(tile,new ClockCounter(period,elapsed));
  }catch(ReflectiveOperationException|RuntimeException failure){Logger.warn("[wireless] clock tick "+failure);}
 }
 public static int remoteStackHash(Object stack){return System.identityHashCode(stack instanceof net.minecraft.src.ItemStack legacy&&legacy.backing!=null?legacy.backing:stack);}
 private static void markChanged(MethodNode m){for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){InsnList call=new InsnList();call.add(new VarInsnNode(Opcodes.ALOAD,0));call.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"changed","(Low;)V",false));m.instructions.insertBefore(i,call);}}
 public static byte[] remapOriginal(byte[] data){
  ClassReader r=new ClassReader(data);String n=r.getClassName();String sha=HASHES.get(n);if(sha==null)return data;
  try{if(!sha.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return data;}catch(Exception e){return data;}
  ClassNode c=new ClassNode();r.accept(c,0);
  if(n.equals("TextureTriangulatorFX")){
   for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof LdcInsnNode l&&l.cst instanceof Type t&&t.getInternalName().equals("net/minecraft/client/Minecraft"))l.cst=Type.getObjectType(n);
  }else if(n.equals("RedstoneEtherFrequency")){
                                                                       
   for(MethodNode m:c.methods)if(m.name.equals("getClosestActiveTransmitter")&&m.desc.equals("(II)[I")){
    m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"closest","(Ljava/lang/Object;II)[I",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));
   }
  }else if(n.equals("GuiRedstoneWirelessSniffer")){
                                                                                         
   for(MethodNode m:c.methods)if(m.name.equals("drawFrequencies")&&m.desc.equals("(II)V")){
    m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyWirelessClient","drawFrequencies","(II)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));
   }
  }else if(n.equals("TileEntityRedstoneWirelessClocker")||n.equals("TileEntityRedstoneWirelessT")||n.equals("TileEntityRedstoneWirelessR")){
   for(MethodNode m:c.methods){
    if(m.name.equals("n_")&&m.desc.equals("()V")){
     InsnList head=new InsnList();head.add(new VarInsnNode(Opcodes.ALOAD,0));head.add(new VarInsnNode(Opcodes.ALOAD,0));head.add(new FieldInsnNode(Opcodes.GETFIELD,"TileEntityRedstoneWireless","block","[I"));head.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"syncCoords","(Low;[I)V",false));m.instructions.insert(head);
     if(n.equals("TileEntityRedstoneWirelessClocker"))for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){InsnList call=new InsnList();call.add(new VarInsnNode(Opcodes.ALOAD,0));call.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"clockTick","(Low;)V",false));m.instructions.insertBefore(i,call);}
    }
    if(m.name.equals("setClockFreq")&&m.desc.equals("(I)V"))markChanged(m);
   }
  }else if(n.equals("TileEntityRedstoneWireless")){
   for(MethodNode m:c.methods)if(m.desc.equals("(I)V")&&(m.name.equals("setFreq")||m.name.equals("flipPowerDirection")||m.name.equals("flipIndirectPower")))markChanged(m);
  }else if(n.equals("ThreadWirelessClocker")){
                                                                                  
   for(MethodNode m:c.methods)if((m.name.equals("start")&&m.desc.equals("()V"))||m.name.equals("addTileEntity")||m.name.equals("remTileEntity")){m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new InsnNode(Opcodes.RETURN));}
  }else if(n.equals("GuiRedstoneWirelessRemote")||n.equals("ThreadWirelessRemote")){
   for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode h&&h.name.equals("hashCode")&&h.desc.equals("()I"))m.instructions.set(h,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"remoteStackHash","(Ljava/lang/Object;)I",false));
  }else{
   if(n.equals("BlockRedstoneWirelessR"))for(MethodNode m:c.methods)if(m.name.equals("setState"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode h&&h.owner.equals("fd")&&h.name.equals("d")&&h.desc.equals("(IIII)V"))m.instructions.set(h,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"receiverMetadata","(Lfd;IIII)V",false));
   for(MethodNode m:c.methods)if(m.name.equals("c")&&m.desc.equals("(Lfd;III)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode g&&g.name.equals("a_")&&g.desc.equals("()Low;")){
    InsnList args=new InsnList();args.add(new VarInsnNode(Opcodes.ALOAD,1));for(int j=2;j<=4;j++)args.add(new VarInsnNode(Opcodes.ILOAD,j));
    m.instructions.insertBefore(g,args);m.instructions.set(g,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"createTile","(Lrw;Lfd;III)Low;",false));
   }
  }
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }
}
