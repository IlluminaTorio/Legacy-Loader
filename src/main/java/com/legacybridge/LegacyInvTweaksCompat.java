package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.Set;

final class LegacyInvTweaksCompat {
 static final String V="com/legacybridge/client/LegacyInvTweaksViews";
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);String n=r.getClassName();
   if(!Set.of("net/invtweaks/library/Obfuscation","net/invtweaks/library/ContainerManager","InvTweaks").contains(n))return b;
   String h=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
   boolean ob=n.endsWith("/Obfuscation")&&Set.of("37b540265acd65ce2717fdc76826372c66f834b571e993051d33570a668d79fe","a2d3a9547c50f82139d2cdf322238848eca51b7a41eae711f8f80d296131af8b").contains(h);
   boolean cm=n.endsWith("/ContainerManager")&&Set.of("30d434abadabd1ccb651de80ac7d201e3b7ecb44dc5c262f7942355ef9d28828","d8749b9ce54df5535032baf25e43acee3851d07767da792c9070c8503a530351").contains(h);
   boolean inv=n.equals("InvTweaks")&&Set.of("f64c7df842a03749764100442ecf5addfdd7e59de41dd928343f05ab84b604ba","7b6da9764239b41cc41e8baa36413c450ca1f4a7f8fb44f69194c39055e5f506").contains(h);
   if(!ob&&!cm&&!inv)return b;
   ClassNode c=new ClassNode();r.accept(c,0);
   for(MethodNode m:c.methods){
    if(ob&&Set.of("getCraftingInventory","getPlayerContainer","getCurrentScreen","clickInventory","isChestOrDispenser").contains(m.name)){
     m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;InsnList x=m.instructions;
     if(m.name.equals("getCraftingInventory")||m.name.equals("getPlayerContainer")){
      boolean player=m.name.equals("getPlayerContainer");m.desc="()Ldw;";
      x.add(new VarInsnNode(Opcodes.ALOAD,0));x.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n,"getThePlayer","()Lgs;",false));
      x.add(new MethodInsnNode(Opcodes.INVOKESTATIC,V,player?"player":"current","(Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/src/Container;",false));x.add(new InsnNode(Opcodes.ARETURN));
     }else if(m.name.equals("getCurrentScreen")){
      x.add(new VarInsnNode(Opcodes.ALOAD,0));x.add(new FieldInsnNode(Opcodes.GETFIELD,n,"mc","Lnet/minecraft/client/Minecraft;"));
      x.add(new MethodInsnNode(Opcodes.INVOKESTATIC,V,"screen","(Lnet/minecraft/client/Minecraft;)Lnet/minecraft/src/GuiScreen;",false));x.add(new InsnNode(Opcodes.ARETURN));
     }else if(m.name.equals("isChestOrDispenser")){
      x.add(new VarInsnNode(Opcodes.ALOAD,1));x.add(new MethodInsnNode(Opcodes.INVOKESTATIC,V,"chest","(Lnet/minecraft/src/GuiScreen;)Z",false));x.add(new InsnNode(Opcodes.IRETURN));
     }else{
      x.add(new VarInsnNode(Opcodes.ALOAD,1));for(int i=2;i<=5;i++)x.add(new VarInsnNode(Opcodes.ILOAD,i));x.add(new VarInsnNode(Opcodes.ALOAD,6));
      x.add(new MethodInsnNode(Opcodes.INVOKESTATIC,V,"click","(Lnet/minecraft/client/player/controller/PlayerController;IIIZLnet/minecraft/core/entity/player/Player;)Lnet/minecraft/src/ItemStack;",false));x.add(new InsnNode(Opcodes.ARETURN));
     }
    }
    if(cm||inv)for(AbstractInsnNode i:m.instructions){
      if(i instanceof MethodInsnNode k&&k.name.equals("getPlayerContainer")&&k.desc.equals("()Laa;"))k.desc="()Ldw;";
      if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF){
        if(cm)t.desc=switch(t.desc){case "aa"->V+"$PlayerView";case "cd","sh"->V+"$ChestView";case "bm"->V+"$FurnaceView";case "it"->V+"$CraftView";default->t.desc;};
        if(inv&&t.desc.equals("ue"))t.desc=V+"$NativeInventoryGui";
      }
    }
   }
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Inventory Tweaks original native menu adapter",e);}
 }
}
