package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyMangoFishingCompat {
 private LegacyMangoFishingCompat(){}
 static boolean source(byte[] b){return new ClassReader(b).getClassName().equals("fizz/minefactoryreloaded/register/FactoryFisherIce")&&LegacyPortalOriginCompat.sourceClass(b,"a1acce8fbec2e3c1d386a7fccbfb02ac1896589f6256c89c7ec5c2a24c45fb13");}
 static byte[] mapped(byte[] b){ClassNode c=new ClassNode();new ClassReader(b).accept(c,0);if(!c.name.equals("fizz/minefactoryreloaded/register/FactoryFisherIce"))return b;
  int count=0;for(var m:c.methods){if(!m.name.equals("getFishableBlock")||!m.desc.equals("()Lnet/minecraft/src/Block;"))continue;
   var code=new java.util.ArrayList<AbstractInsnNode>();for(var i:m.instructions)if(i.getOpcode()>=0)code.add(i);
   if(code.size()==2&&code.get(0) instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("net/minecraft/src/Block")&&f.name.equals("blockSnow")&&f.desc.equals("Lnet/minecraft/src/Block;")&&code.get(1).getOpcode()==Opcodes.ARETURN){f.name="ice";count++;}
  }if(count!=1)return b;ClassWriter w=new ClassWriter(0);c.accept(w);Logger.info("[mango-mfr] authentic ice Fisher raw79 pattern restored");return w.toByteArray();}
}
