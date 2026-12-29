package com.legacybridge.bridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;



final class LegacyBTAEarlyIcons {
    private static final String API="com/legacybridge/client/LegacyEarlyIconApi";
    private static final String HELPER="turniplabs/halplibe/helper/TextureHelper";
    private static final String ITEM="net/minecraft/core/item/Item";
    static byte[] rewrite(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;
        for(var method:node.methods){if(!iconRegistrationOnly(method))continue;
            for(var insn:method.instructions)if(insn instanceof MethodInsnNode call){
                if(texture(call)){call.owner=API;call.name="getOrCreateItemTexture";call.itf=false;changed=true;}
                else if(index(call)){call.owner=API;call.itf=false;changed=true;}
            }
        }
        if(!changed)return raw;ClassWriter out=new ClassWriter(0);node.accept(out);return out.toByteArray();
    }
    private static boolean texture(MethodInsnNode c){return c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals(HELPER)&&c.name.equals("getOrCreateItemTexture")&&c.desc.equals("(Ljava/lang/String;Ljava/lang/String;)[I");}
    private static boolean index(MethodInsnNode c){return c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals(ITEM)&&c.name.equals("iconCoordToIndex")&&c.desc.equals("(II)I");}
    private static boolean iconRegistrationOnly(MethodNode method){boolean texture=false,index=false;
        for(var insn:method.instructions){
            if(insn instanceof InvokeDynamicInsnNode)return false;
            if(insn instanceof FieldInsnNode field&&(field.getOpcode()==Opcodes.PUTSTATIC||field.getOpcode()==Opcodes.PUTFIELD))return false;
            if(insn instanceof MethodInsnNode call){
                if(texture(call)){texture=true;continue;}if(index(call)){index=true;continue;}
                if(call.owner.equals("java/lang/String")&&call.name.equals("format")&&call.desc.equals("(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;"))continue;
                if(call.owner.equals("java/lang/Integer")&&call.name.equals("valueOf")&&call.desc.equals("(I)Ljava/lang/Integer;"))continue;
                return false;
            }
        }return texture&&index;
    }
    static String relocateAsset(String owner,String path){
        if(path.startsWith("armor/")&&path.endsWith(".png")&&!path.contains("..")&&path.matches("[A-Za-z0-9_./-]+"))return "assets/"+owner+"/textures/"+path;
        if(!path.startsWith("assets/")||!path.endsWith(".png"))return null;
        int slash=path.indexOf('/',7);if(slash<0)return null;String source=path.substring(7,slash);
        if(!source.equalsIgnoreCase(owner))return null;String leaf=path.substring(slash+1);
        if(leaf.isBlank()||leaf.contains("..")||!leaf.matches("[A-Za-z0-9_./-]+"))return null;
        if(leaf.startsWith("item/")||leaf.startsWith("block/"))leaf="textures/"+leaf;
        String target="assets/"+owner+"/"+leaf;return target.equals(path)?null:target;
    }



    static byte[] rewriteCaseSpriteRefs(byte[] raw,String mod,java.util.zip.ZipFile source){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;
        for(var method:node.methods)for(var insn:method.instructions){
            if(!(insn instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC)continue;
            boolean texture=call.owner.equals("net/minecraft/client/render/texture/stitcher/TextureRegistry")&&((call.name.equals("getTexture")&&call.desc.equals("(Ljava/lang/String;)Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;"))||(call.name.equals("hasTexture")&&call.desc.equals("(Ljava/lang/String;)Z")));
            boolean builder=call.owner.equals("com/legacybridge/bridge/LegacyEarlyBuilderApi")&&call.name.equals("setIcon")&&call.desc.equals("(Lturniplabs/halplibe/helper/ItemBuilder;Ljava/lang/String;)Lturniplabs/halplibe/helper/ItemBuilder;");
            if(!texture&&!builder)continue;AbstractInsnNode prev=call.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
            if(!(prev instanceof LdcInsnNode constant)||!(constant.cst instanceof String value))continue;
            int colon=value.indexOf(':');if(colon<1)continue;String ns=value.substring(0,colon),leaf=value.substring(colon+1);
            if(ns.equals(mod)||!ns.equalsIgnoreCase(mod)||leaf.contains("..")||!leaf.matches("[A-Za-z0-9_./-]+"))continue;
            String png="assets/"+ns+"/textures/"+leaf+".png";String old="assets/"+ns+"/"+leaf+".png";
            if(source.getEntry(png)==null&&(!leaf.startsWith("item/")||source.getEntry(old)==null))continue;
            constant.cst=mod+":"+leaf;changed=true;
        }
        if(!changed)return raw;ClassWriter out=new ClassWriter(0);node.accept(out);return out.toByteArray();
    }
    private static final String DISPATCHER="net/minecraft/client/render/item/model/ItemModelDispatcher";
    private static final String MODEL="net/minecraft/client/render/item/model/ItemModelStandard";
    private static final String MODEL_BASE="net/minecraft/client/render/item/model/ItemModel";
    private static final String REGISTRY="net/minecraft/client/render/texture/stitcher/TextureRegistry";
    private static final String COORD="net/minecraft/client/render/texture/stitcher/IconCoordinate";
    private static final String MIXIN="Lorg/spongepowered/asm/mixin/Mixin;",INJECT="Lorg/spongepowered/asm/mixin/injection/Inject;";
    private static AnnotationNode annotation(java.util.List<AnnotationNode> list,String name){if(list!=null)for(var a:list)if(a.desc.equals(name))return a;return null;}
    private static Object value(AnnotationNode a,String name){if(a==null||a.values==null)return null;for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals(name))return a.values.get(i+1);return null;}
    private static java.util.List<AbstractInsnNode> code(MethodNode method){var out=new java.util.ArrayList<AbstractInsnNode>();for(var insn:method.instructions)if(insn.getOpcode()>=0)out.add(insn);return out;}
    private static boolean variable(AbstractInsnNode insn,int opcode,int slot){return insn instanceof VarInsnNode v&&v.getOpcode()==opcode&&v.var==slot;}
    private static boolean type(AbstractInsnNode insn,int opcode,String name){return insn instanceof TypeInsnNode t&&t.getOpcode()==opcode&&t.desc.equals(name);}
    private static boolean call(AbstractInsnNode insn,int opcode,String owner,String name,String descriptor){return insn instanceof MethodInsnNode m&&m.getOpcode()==opcode&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(descriptor);}
    private static boolean string(AbstractInsnNode insn){return insn instanceof LdcInsnNode x&&x.cst instanceof String;}



    private static boolean nativeCtorCallsReload(){
        try{byte[] bytes=LegacyBTA73Bridge.readEngineClass(DISPATCHER);if(bytes==null)return false;
            ClassNode target=new ClassNode();new ClassReader(bytes).accept(target,0);boolean reload=target.methods.stream().anyMatch(m->m.name.equals("reload")&&m.desc.equals("()V")&&(m.access&(Opcodes.ACC_STATIC|Opcodes.ACC_ABSTRACT))==0);
            if(!reload)return false;for(var m:target.methods)if(m.name.equals("<init>")&&m.desc.equals("()V")){var c=code(m);return c.size()==7&&variable(c.get(0),Opcodes.ALOAD,0)&&call(c.get(1),Opcodes.INVOKESPECIAL,target.superName,"<init>","()V")&&variable(c.get(2),Opcodes.ALOAD,0)&&c.get(3) instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTSTATIC&&f.owner.equals(DISPATCHER)&&f.desc.equals("L"+DISPATCHER+";")&&variable(c.get(4),Opcodes.ALOAD,0)&&call(c.get(5),Opcodes.INVOKEVIRTUAL,DISPATCHER,"reload","()V")&&c.get(6).getOpcode()==Opcodes.RETURN;}
        }catch(Exception|LinkageError ignored){}return false;
    }
    private static boolean pureConstructorAssignment(MethodNode m){
        if(!m.desc.equals("(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V")||(m.access&(Opcodes.ACC_STATIC|Opcodes.ACC_ABSTRACT))!=0||m.tryCatchBlocks!=null&&!m.tryCatchBlocks.isEmpty())return false;
        var c=code(m);if(c.size()!=19)return false;
        if(!variable(c.get(0),Opcodes.ALOAD,0)||!type(c.get(1),Opcodes.CHECKCAST,DISPATCHER)||!(c.get(2) instanceof VarInsnNode d)||d.getOpcode()!=Opcodes.ASTORE||d.var<2)return false;
        if(!type(c.get(3),Opcodes.NEW,MODEL)||c.get(4).getOpcode()!=Opcodes.DUP||!(c.get(5) instanceof FieldInsnNode item)||item.getOpcode()!=Opcodes.GETSTATIC||!java.util.Set.of(ITEM,"net/minecraft/core/item/Items").contains(item.owner)||!item.desc.equals("L"+ITEM+";")||!string(c.get(6))||!call(c.get(7),Opcodes.INVOKESPECIAL,MODEL,"<init>","(L"+ITEM+";Ljava/lang/String;)V")||!(c.get(8) instanceof VarInsnNode model)||model.getOpcode()!=Opcodes.ASTORE||model.var<2||model.var==d.var)return false;
        if(!string(c.get(9))||!call(c.get(10),Opcodes.INVOKESTATIC,REGISTRY,"getTexture","(Ljava/lang/String;)L"+COORD+";")||!(c.get(11) instanceof VarInsnNode icon)||icon.getOpcode()!=Opcodes.ASTORE||icon.var<2||icon.var==model.var||icon.var==d.var)return false;
        if(!variable(c.get(12),Opcodes.ALOAD,model.var)||!variable(c.get(13),Opcodes.ALOAD,icon.var)||!(c.get(14) instanceof FieldInsnNode iconField)||iconField.getOpcode()!=Opcodes.PUTFIELD||!iconField.owner.equals(MODEL)||!iconField.name.equals("icon")||!iconField.desc.equals("L"+COORD+";"))return false;
        return variable(c.get(15),Opcodes.ALOAD,d.var)&&variable(c.get(16),Opcodes.ALOAD,model.var)&&call(c.get(17),Opcodes.INVOKEVIRTUAL,DISPATCHER,"addDispatch","(L"+MODEL_BASE+";)V")&&c.get(18).getOpcode()==Opcodes.RETURN;
    }



    static byte[] replayConstructorAssignments(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        var mixin=annotation(node.visibleAnnotations,MIXIN);if(mixin==null)mixin=annotation(node.invisibleAnnotations,MIXIN);
        if(!(value(mixin,"value") instanceof java.util.List<?> targets)||targets.size()!=1||!(targets.get(0) instanceof Type target)||!target.getInternalName().equals(DISPATCHER)||value(mixin,"targets")!=null)return raw;
        boolean changed=false,verified=false;
        for(var m:node.methods){var inject=annotation(m.visibleAnnotations,INJECT);if(inject==null)inject=annotation(m.invisibleAnnotations,INJECT);
            if(!(value(inject,"method") instanceof java.util.List<?> names)||!names.equals(java.util.List.of("<init>"))||!(value(inject,"at") instanceof java.util.List<?> ats)||ats.size()!=1||!(ats.get(0) instanceof AnnotationNode at)||!"RETURN".equals(value(at,"value"))||at.values.size()!=2||inject.values.size()!=4||!pureConstructorAssignment(m))continue;
            if(!verified){if(!nativeCtorCallsReload())return raw;verified=true;}
            for(int i=0;i<inject.values.size();i+=2)if(inject.values.get(i).equals("method")){inject.values.set(i+1,new java.util.ArrayList<>(java.util.List.of("reload()V")));changed=true;}
        }
        if(!changed)return raw;ClassWriter writer=new ClassWriter(0);node.accept(writer);com.legacybridge.Logger.info("[bta-early] original pure constructor model assignment moved to native reload: "+node.name);return writer.toByteArray();
    }

}
