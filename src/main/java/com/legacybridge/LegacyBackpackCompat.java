package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.io.File;
import net.minecraft.core.world.World;

                                                                                 
                                                                            
                                                                           
public final class LegacyBackpackCompat {
    private LegacyBackpackCompat(){}
    public static File worldDirectory(World world){return LegacyProps303Compat.worldDirectory(world);}
                                                                           
                                                                              
    public static void closeOriginalGui(net.minecraft.core.entity.player.Player player,net.minecraft.src.GuiScreen screen){
        if(screen!=null)return;
        try{
            Class.forName("com.legacybridge.client.LegacyBackpackLocalCompat").getMethod("close",net.minecraft.core.entity.player.Player.class).invoke(null,player);
        }catch(ReflectiveOperationException|LinkageError ignored){}
    }
    public static void clearOnLoad(Object self){
        if(self instanceof net.minecraft.src.IInventory inv)
            for(int i=0;i<inv.getSizeInventory();i++)inv.setInventorySlotContents(i,null);
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b); String name=r.getClassName();
        String exact=switch(name){
            case "mod_Backpack" -> "8573c250c8d8686f7b66f4e204f7712389ca4f89d4f82751011f869b404e47fd";
            case "InventoryBackpack" -> "f8beee4f83cff361f23fac1101ad9d7af79bfb8617489d99c0d05a4d0938c1d1";
            case "InventoryQuiver" -> "6afca9bf66300f4f844ac86533249b99faa76cc290a1137493afec0c3cb233bc";
            default -> null;
        };
        if(exact==null)return b;
        try{
            if(!exact.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0,closeCount=0;
            for(MethodNode m:n.methods){
                if(name.equals("mod_Backpack")&&m.name.equals("GetWorldSaveLocation")&&m.desc.equals("(Lfd;)Ljava/io/File;")&&(m.access&Opcodes.ACC_STATIC)!=0){
                    boolean cast=false,call=false;
                    for(AbstractInsnNode i:m.instructions){if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.CHECKCAST&&t.desc.equals("fm"))cast=true;if(i instanceof MethodInsnNode c&&c.owner.equals("fm")&&c.name.equals("a")&&c.desc.equals("()Ljava/io/File;"))call=true;}
                    if(!cast||!call)throw new IllegalStateException("unexpected world-directory shape");
                    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
                    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","worldDirectory","(Lfd;)Ljava/io/File;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=1;m.maxLocals=1;count++;
                } else if(name.equals("mod_Backpack")&&m.name.equals("KeyboardEvent")&&m.desc.equals("(Lqb;)V")){
                    for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("ModLoader")&&call.name.equals("OpenGUI")&&call.desc.equals("(Lgs;Lda;)V")&&call.getPrevious()!=null&&call.getPrevious().getOpcode()==Opcodes.ACONST_NULL){
                        call.owner="com/legacybridge/LegacyBackpackCompat";call.name="closeOriginalGui";closeCount++;
                    }
                } else if(!name.equals("mod_Backpack")&&m.name.equals("load")&&m.desc.equals("(Lnu;)V")){
                    InsnList clear=new InsnList(); clear.add(new VarInsnNode(Opcodes.ALOAD,0));clear.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBackpackCompat","clearOnLoad","(Ljava/lang/Object;)V",false));m.instructions.insert(clear);m.maxStack=Math.max(m.maxStack,1);count++;
                }
            }
            if(count!=1||(name.equals("mod_Backpack")&&closeCount!=1))throw new IllegalStateException("unexpected exact patch count "+count+", close "+closeCount);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[backpack-r4] original save compatibility "+name);return w.toByteArray();
        }catch(Exception e){Logger.warn("[backpack-r4] exact patch rejected: "+e);return b;}
    }
}
