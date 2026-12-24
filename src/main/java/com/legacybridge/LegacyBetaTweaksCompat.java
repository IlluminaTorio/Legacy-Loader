package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Set;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                          
                                                                              
                                                                            
                                                                               
public final class LegacyBetaTweaksCompat {
    private static final Set<String> HASHES=Set.of(
      "4caeacfb996b103b55e5f90061407f4d5c56d8d6d2cfeba5819c37c59e9d782f",
      "1851c86af286842f3c65a1aca628aacc36634acadda0ac3942f7d0e9d29da089",
      "1612dd021f41ceb007307ec2f0a41093f41e00eafdb2d1d00bb4e442c5bbcd8d",
      "737811fa64cea7c65c4c4c32ec0ae5cee50679fce5c6203cd98430ac10dce602",
      "9de791046aaa2bd48daaf133b9c5c7403e7096c697d05c6060f5abaeb77d2552",
      "da6bcb7adea86fb6cc17a39e03eac3ebd1fc33359111905ed8ec332885c9948c",
      "2c5415731897f9bc4eec9e2184090adf45cb9675b97fe956b10d8e4c07cffc58");
    private LegacyBetaTweaksCompat(){}
                                                                                                 
    public static boolean stockTntEnabled(){
        for(Object mod:BridgeRuntime.REGISTERED_MODS){
            Class<?> type=mod.getClass();if(!type.getName().equals("mod_BetaTweaks"))continue;
            try{if(!type.getField("__lbBetaTweaksNativeTnt").getBoolean(null))continue;}catch(ReflectiveOperationException e){continue;}
            try{return Boolean.TRUE.equals(type.getField("optionsGameplayLightTNTwithFist").get(null));}
            catch(NoSuchFieldException notOld){try{
                var f=type.getDeclaredField("cfg");f.setAccessible(true);Object cfg=f.get(mod);
                var option=cfg.getClass().getField("lightTNTwithFist").get(cfg);
                return Boolean.TRUE.equals(option.getClass().getMethod("isEnabled").invoke(option));
            }catch(ReflectiveOperationException e){return false;}}
            catch(ReflectiveOperationException e){return false;}
        }
        return false;
    }
    private static void removeRange(MethodNode m,AbstractInsnNode first,AbstractInsnNode last){
        for(AbstractInsnNode a=first;a!=null;){AbstractInsnNode after=a.getNext();if(a.getOpcode()>=0)m.instructions.remove(a);if(a==last)break;a=after;}
    }
    public static Class<?> optionalGuiApi(String name)throws ClassNotFoundException{
                                                                                   
        throw new ClassNotFoundException("Original optional TWL UI not installed: "+name);
    }
    public static boolean optionalTwlCheck(String name,String className){return false;}
    private static AbstractInsnNode next(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode previous(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_BetaTweaks"))return b;
        try{
            if(!HASHES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int cameras=0,guis=0,tnt=0;
            for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray()){
                if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("java/lang/Class")&&c.name.equals("forName")&&c.desc.equals("(Ljava/lang/String;)Ljava/lang/Class;")){
                    if(previous(c) instanceof LdcInsnNode x&&"ModSettings".equals(x.cst)){c.owner="com/legacybridge/LegacyBetaTweaksCompat";c.name="optionalGuiApi";guis++;}
                }
                if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("betatweaks/Utils")&&c.name.equals("checkModInstalled")&&c.desc.equals("(Ljava/lang/String;Ljava/lang/String;)Z")){
                    AbstractInsnNode b2=previous(c),b1=previous(b2);
                    if(b2 instanceof LdcInsnNode x&&"ModSettings".equals(x.cst)&&b1 instanceof LdcInsnNode y&&"guiapi".equals(y.cst)){
                        c.owner="com/legacybridge/LegacyBetaTweaksCompat";c.name="optionalTwlCheck";guis++;
                    }
                }
                if(i instanceof TypeInsnNode stock&&stock.getOpcode()==Opcodes.NEW&&stock.desc.endsWith("BlockTNTPunchable")){
                    AbstractInsnNode dup=next(stock),ctor=next(dup),last=next(ctor),first=stock;
                    if(dup.getOpcode()!=Opcodes.DUP||!(ctor instanceof MethodInsnNode c)||!c.owner.equals(stock.desc)||!c.name.equals("<init>")||!c.desc.equals("()V"))throw new IllegalStateException("stock TNT ctor shape");
                    if(last.getOpcode()!=Opcodes.POP){
                        for(int j=0;j<4;j++)last=next(last);
                        if(!(last instanceof MethodInsnNode name)||!name.owner.equals("ModLoader")||!name.name.equals("AddName")||!name.desc.equals("(Ljava/lang/Object;Ljava/lang/String;)V"))throw new IllegalStateException("stock TNT name shape");
                    }
                    AbstractInsnNode prev=previous(stock);
                    if(prev.getOpcode()==Opcodes.AASTORE){
                        AbstractInsnNode nul=previous(prev),id=previous(nul),stockField=previous(id),array=previous(stockField);
                        if(nul.getOpcode()!=Opcodes.ACONST_NULL||!(id instanceof FieldInsnNode ix)||!ix.owner.equals("uu")||!ix.name.equals("bn")||!(stockField instanceof FieldInsnNode sf)||!sf.owner.equals("uu")||!sf.name.equals("an")||!(array instanceof FieldInsnNode af)||!af.owner.equals("uu")||!af.name.equals("m"))throw new IllegalStateException("stock TNT clear shape");
                        first=array;
                    }
                    removeRange(m,first,last);tnt++;continue;
                }
                if(!(i instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW||!t.desc.endsWith("EntityRendererProxyFOV"))continue;
                                                                              
                                                                   
                AbstractInsnNode dup=next(t);if(dup==null||dup.getOpcode()!=Opcodes.DUP)throw new IllegalStateException("FOV constructor dup");
                AbstractInsnNode ctor=next(dup);
                if(ctor instanceof MethodInsnNode get&&get.getOpcode()==Opcodes.INVOKESTATIC&&get.name.equals("getMinecraftInstance"))ctor=next(ctor);
                if(!(ctor instanceof MethodInsnNode init)||init.getOpcode()!=Opcodes.INVOKESPECIAL||!init.owner.equals(t.desc)||!init.name.equals("<init>"))throw new IllegalStateException("FOV constructor shape");
                AbstractInsnNode put=next(ctor);
                if(!(put instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.PUTFIELD||!field.owner.equals("net/minecraft/client/Minecraft")||!field.name.equals("t"))throw new IllegalStateException("FOV assignment shape");
                m.instructions.insertBefore(t,new InsnNode(Opcodes.POP));
                for(AbstractInsnNode a=t;a!=null;){AbstractInsnNode after=a.getNext();if(a.getOpcode()>=0)m.instructions.remove(a);if(a==put)break;a=after;}
                cameras++;
            }
            if(cameras==0&&guis==0&&tnt==0)return b;
            if(tnt>0)n.fields.add(new FieldNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC|Opcodes.ACC_FINAL|Opcodes.ACC_SYNTHETIC,"__lbBetaTweaksNativeTnt","Z",null,Integer.valueOf(1)));
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
            Logger.info("[BetaTweaks] native stock TNT bridge ("+tnt+"); using original config file branch ("+guis+") and existing BTA renderer ("+cameras+"); old FOV/TWL not claimed");return w.toByteArray();
        }catch(Exception e){Logger.warn("[BetaTweaks] exact optional path patch rejected "+e);return b;}
    }
}
