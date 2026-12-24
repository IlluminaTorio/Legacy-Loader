package com.legacybridge;

import java.io.File;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                          
                                                                           
                                                                
public final class LegacyEquivalentExchangeCompat {
    private static final String ORIGINAL="4b0441cba670deeab6f57c3f15dd8be6eaa14989282d63756602960d3138c9b3";
    private static final Map<File,Boolean> verified=new ConcurrentHashMap<>();
    private static final Set<String> PRIVATE_CUBES=Set.of("BlockAlchest","BlockAggregator","BlockObsAggregator","BlockDarkMatterFurnace","BlockDarkMatter","BlockLocus");
    private static final Set<Object> originalRecipes=java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()));
    public static void registerRecipe(Object recipe){if(original())originalRecipes.add(recipe);}
    public static boolean recipe(Object recipe){return originalRecipes.contains(recipe);}
                                                                             
                                                                          
                                                                     
    private static final ThreadLocal<Player> activePlayer=new ThreadLocal<>();
    public static boolean usesPlayerContext(net.minecraft.core.item.Item item){
        return item!=null&&item.namespaceID!=null&&"ee".equals(item.namespaceID.namespace())&&original();
    }
    public static Player enter(Player player){Player previous=activePlayer.get();activePlayer.set(player);return previous;}
    public static void exit(Player previous){
        try{
            Player current=activePlayer.get();
            if(current!=null){
                var inventory=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(current);if(inventory!=null)inventory.syncFromCore();
                                                                         
                                                                          
                                                                          
                for(int slot=0;slot<36;slot++){var stack=current.inventory.getItem(slot);if(stack!=null&&stack.stackSize<=0)current.inventory.setItem(slot,null);}
            }
        }finally{if(previous==null)activePlayer.remove();else activePlayer.set(previous);}
    }
    private static Player current(){
        Player player=activePlayer.get();if(player!=null)return player;
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT)
            return LegacyClientHooks.currentPlayer();
        return null;
    }
    public static net.minecraft.src.InventoryPlayer inventory(){
        return com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(current());
    }
                                                                       
                                                                      
    public static void reagentMessage(String key){
        Player player=current();
        if(player!=null)player.sendMessageTranslated(false,net.minecraft.core.net.command.TextFormatting.Base.WHITE,key);
    }
    public static double direction(){
        Player p=current();if(p==null)return 0;
        if(p.xRot<=-55.0F)return 1;
        if(p.xRot>=55.0F)return 0;
        return (((int)Math.floor((double)(p.yRot*4.0F/360.0F)+.5D))&3)+2;
    }
                                                                         
                                                                         
    public static int count(net.minecraft.src.ItemStack stack){return stack==null?0:net.minecraft.src.ItemStack.legacyStackCount(stack);}
    public static boolean normalBlock(int id){
        return id>=0&&id<256&&net.minecraft.src.Block.blocksList[id]!=null&&net.minecraft.src.Block.blocksList[id].renderAsNormalBlock();
    }
    static byte[] remapOriginal(byte[] original){
        ClassReader reader=new ClassReader(original);String name=reader.getClassName();
        String expected=switch(name){case "mod_EE"->ORIGINAL;case "ItemPhilosopherStone"->"a20750ce863836468eba0dab1c810f5331a35ea151010384f8c8f88b2691550d";default->null;};
        if(expected==null)return original;
        try{if(!expected.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(original))))return original;}
        catch(java.security.NoSuchAlgorithmException ignored){return original;}
        ClassNode node=new ClassNode();reader.accept(node,0);String helper="com/legacybridge/LegacyEquivalentExchangeCompat";
        for(MethodNode method:node.methods){
            if(name.equals("mod_EE")&&method.name.equals("direction")&&method.desc.equals("()D")){
                method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
                method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"direction","()D",false));method.instructions.add(new InsnNode(Opcodes.DRETURN));
            }
            if(name.equals("mod_EE")&&method.name.equals("Consume")&&method.desc.equals("(Liz;Z)Z")){
                for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode m&&m.getOpcode()==Opcodes.INVOKESTATIC&&m.owner.equals("ModLoader")&&m.name.equals("getMinecraftInstance")){
                    AbstractInsnNode a=next(m),b=next(a);
                    if(a instanceof FieldInsnNode fa&&fa.owner.equals("net/minecraft/client/Minecraft")&&fa.name.equals("h")&&b instanceof FieldInsnNode fb&&fb.owner.equals("dc")&&fb.name.equals("c")){
                        method.instructions.insertBefore(m,new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"inventory","()Lnet/minecraft/src/InventoryPlayer;",false));method.instructions.remove(m);method.instructions.remove(a);method.instructions.remove(b);
                    }else if(a instanceof FieldInsnNode fa&&fa.owner.equals("net/minecraft/client/Minecraft")&&fa.name.equals("h")&&b instanceof LdcInsnNode text&&"item.cast.outofreagents".equals(text.cst)&&next(b) instanceof MethodInsnNode call&&call.owner.equals("dc")&&call.name.equals("b")&&call.desc.equals("(Ljava/lang/String;)V")){
                        method.instructions.remove(m);method.instructions.remove(a);
                        method.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"reagentMessage","(Ljava/lang/String;)V",false));
                    }
                }
            }
            if(name.equals("mod_EE")&&method.name.equals("Consume")&&method.desc.equals("(Liz;Z)Z")){
                for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("iz")&&f.name.equals("a")&&f.desc.equals("I"))
                    method.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"count","(Lnet/minecraft/src/ItemStack;)I",false));
            }
            if(name.equals("ItemPhilosopherStone")&&method.name.equals("a")&&method.desc.equals("(Liz;Lgs;Lfd;IIII)Z")){
                                                                        
                                                                           
                                                                   
                for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("uu")&&f.name.equals("m")){
                    AbstractInsnNode a=next(f);
                    if(a!=null&&a.getOpcode()==Opcodes.ARRAYLENGTH){
                        method.instructions.insertBefore(f,new IntInsnNode(Opcodes.SIPUSH,256));method.instructions.remove(f);method.instructions.remove(a);continue;
                    }
                    AbstractInsnNode b=next(a),c=next(b);
                    if(a instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD&&v.var==10&&b!=null&&b.getOpcode()==Opcodes.AALOAD&&c instanceof MethodInsnNode m&&m.owner.equals("uu")&&m.name.equals("d")&&m.desc.equals("()Z")){
                        method.instructions.remove(f);method.instructions.remove(b);
                        method.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"normalBlock","(I)Z",false));
                    }
                }
            }
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static AbstractInsnNode next(AbstractInsnNode n){if(n==null)return null;n=n.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();return n;}

    private LegacyEquivalentExchangeCompat(){}
    public static boolean original(){
        var owner=BridgeRuntime.ownerOfClass("mod_EE");
        if(owner==null||owner.jar==null||!"ee".equals(owner.id))return false;
        return verified.computeIfAbsent(owner.jar,file->{
            try(var zip=new java.util.zip.ZipFile(file)){
                String root=owner.classRoot==null?"":owner.classRoot;
                if(!root.isEmpty()&&!root.endsWith("/"))root+="/";
                var e=zip.getEntry(root+"mod_EE.class");if(e==null)return false;
                try(var in=zip.getInputStream(e)){
                    return ORIGINAL.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));
                }
            }catch(java.io.IOException|java.security.NoSuchAlgorithmException ignored){return false;}
        });
    }
    public static boolean privateCube(String mod,Object shim){
        return "ee".equals(mod)&&shim!=null&&PRIVATE_CUBES.contains(shim.getClass().getName())&&original();
    }
    public static boolean farmland(String mod,Object shim){
        return "ee".equals(mod)&&shim!=null&&"BlockHarvestland".equals(shim.getClass().getName())&&original();
    }
                                                                             
                                                                             
                                                                            
                                                                           
    public static int obsidianFace(Object tile,int meta,int side){
        boolean lava=false,water=false;
        if(tile!=null&&"TileEntityObsAgg".equals(tile.getClass().getName()))try{
            lava=tile.getClass().getField("hasLava").getBoolean(tile);
            water=tile.getClass().getField("hasWater").getBoolean(tile);
        }catch(ReflectiveOperationException ignored){}
        return side==1?(lava?14:13):side==0?15:side!=meta?12:water?11:10;
    }
}
