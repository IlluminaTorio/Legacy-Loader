package com.legacybridge.bridge;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.*;
import org.objectweb.asm.*;



public final class LegacyBTAEarlyGeneration {
    private LegacyBTAEarlyGeneration() {}
    private static final Pattern TYPE=Pattern.compile("net/minecraft/[A-Za-z0-9_/$]+");
    private static final Map<String,Integer> EARLY=load();
    public record Evidence(Set<String> candidates, Set<String> markers, boolean conflicting) {
        public boolean present(){return markers.size()>=2;}
    }
    private static Map<String,Integer> load(){
        Map<String,Integer> out=new HashMap<>();
        try (InputStream in=LegacyBTAEarlyGeneration.class.getResourceAsStream("/assets/legacybridge/mappings/bta-early-class-generations.tsv")){
            if(in==null)return Map.of();
            try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
                for(String row;(row=r.readLine())!=null;){String[] s=row.split("\\t",2);if(s.length==2)out.put(s[0],Integer.parseInt(s[1]));}
            }
        }catch(IOException|RuntimeException e){return Map.of();}
        return Map.copyOf(out);
    }
    public static Evidence inspect(File archive){
        try(ZipFile jar=new ZipFile(archive)){return inspect(jar);}
        catch(IOException e){return new Evidence(Set.of(),Set.of(),false);}
    }
    static Evidence inspect(ZipFile jar){
        Set<String> marks=new TreeSet<>();



        try {
            var entries=jar.entries();int parsed=0;
            while(entries.hasMoreElements()&&parsed<20000){
                var entry=entries.nextElement();String name=entry.getName();
                if(!name.endsWith(".class")||entry.getSize()>2_000_000)continue;parsed++;
                try(InputStream in=jar.getInputStream(entry)){
                    ClassReader reader=new ClassReader(in);
                    char[] buf=new char[reader.getMaxStringLength()];
                    for(int i=1;i<reader.getItemCount();i++){
                        int index=reader.getItem(i);if(index==0)continue;int tag=reader.readByte(index-1);
                        if(tag==7)check(reader.readUTF8(index,buf),jar,marks);
                        else if(tag==12)check(reader.readUTF8(index+2,buf),jar,marks);
                        else if(tag==16)check(reader.readUTF8(index,buf),jar,marks);
                    }
                }catch(IOException|RuntimeException ignored){}
            }
        }catch(RuntimeException ignored){}
        int mask=7;for(String marker:marks)mask&=EARLY.get(marker);
        Set<String> possibilities=new LinkedHashSet<>();
        if(marks.size()>=2){if((mask&1)!=0)possibilities.add("1.7.7.0");if((mask&2)!=0)possibilities.add("7.1");if((mask&4)!=0)possibilities.add("7.2");}
        return new Evidence(Collections.unmodifiableSet(possibilities),Collections.unmodifiableSet(marks),marks.size()>=2&&mask==0);
    }


    private static final String OLD_FIELD="net/minecraft/client/gui/GuiTextField";
    private static final String OLD_SCREEN="net/minecraft/client/gui/GuiScreen";
    private static final String OLD_FONT="net/minecraft/client/render/FontRenderer";
    private static final String NEW_FIELD="net/minecraft/client/gui/TextFieldElement";
    private static final String NEW_SCREEN="net/minecraft/client/gui/Screen";
    private static final String NEW_FONT="net/minecraft/client/render/font/FontRenderer";
    static Map<String,String> guiAliases(ZipFile archive,Evidence evidence){
        if(!evidence.present()||evidence.conflicting())return Map.of();
        Map<String,String> out=new HashMap<>();
        for(var e:Map.of(OLD_FIELD,NEW_FIELD,OLD_SCREEN,NEW_SCREEN,OLD_FONT,NEW_FONT).entrySet())
            if(archive.getEntry(e.getKey()+".class")==null||e.getKey().equals("baguchan/better_with_aquatic/api/ISwiming"))out.put(e.getKey(),e.getValue());
        return Map.copyOf(out);
    }



    static Map<String,String> otherAliases(ZipFile archive,Evidence evidence){
        if(!evidence.present()||evidence.conflicting())return Map.of();
        Map<String,String> old=Map.ofEntries(
            Map.entry("net/minecraft/core/entity/player/EntityPlayer","net/minecraft/core/entity/player/Player"),
            Map.entry("net/minecraft/core/entity/EntityLiving","net/minecraft/core/entity/Mob"),
            Map.entry("net/minecraft/core/entity/projectile/EntityProjectile","net/minecraft/core/entity/projectile/Projectile"),
            Map.entry("net/minecraft/core/HitResult","net/minecraft/core/util/phys/HitResult"),
            Map.entry("net/minecraft/core/HitResult$HitType","net/minecraft/core/util/phys/HitResult$HitType"),
            Map.entry("net/minecraft/client/render/stitcher/TextureRegistry","net/minecraft/client/render/texture/stitcher/TextureRegistry"),
            Map.entry("net/minecraft/client/render/stitcher/IconCoordinate","net/minecraft/client/render/texture/stitcher/IconCoordinate"),
            Map.entry("net/minecraft/client/render/stitcher/AtlasStitcher","net/minecraft/client/render/texture/stitcher/AtlasStitcher"),
            Map.entry("net/minecraft/core/player/inventory/InventoryPlayer","net/minecraft/core/player/inventory/container/ContainerInventory"),
            Map.entry("net/minecraft/client/render/entity/LivingRenderer","net/minecraft/client/render/entity/MobRenderer"),
            Map.entry("net/minecraft/core/entity/EntityPathfinder","net/minecraft/core/entity/MobPathfinder"),
            Map.entry("net/minecraft/core/entity/animal/EntityWaterAnimal","net/minecraft/core/entity/animal/MobWaterAnimal"),
            Map.entry("net/minecraft/core/entity/animal/EntityAnimal","net/minecraft/core/entity/animal/MobAnimal"),
            Map.entry("net/minecraft/core/entity/monster/EntityMonster","net/minecraft/core/entity/monster/MobMonster"),
            Map.entry("net/minecraft/core/entity/monster/EntitySkeleton","net/minecraft/core/entity/monster/MobSkeleton"),
            Map.entry("net/minecraft/core/entity/monster/EntityZombie","net/minecraft/core/entity/monster/MobZombie"),
            Map.entry("net/minecraft/core/entity/monster/EntitySlime","net/minecraft/core/entity/monster/MobSlime"),
            Map.entry("net/minecraft/core/world/pathfinder/IdHashMap","com/legacybridge/bridge/LegacyPathIdMap"),
            Map.entry("net/minecraft/core/util/phys/Vec3d","com/legacybridge/bridge/LegacyEarlyVec3"),
            Map.entry("baguchan/better_with_aquatic/api/ISwiming","com/legacybridge/bridge/LegacyEarlySwimState"));
        Map<String,String> out=new HashMap<>();for(var e:old.entrySet())if(archive.getEntry(e.getKey()+".class")==null||e.getKey().equals("baguchan/better_with_aquatic/api/ISwiming"))out.put(e.getKey(),e.getValue());return Map.copyOf(out);
    }
    static byte[] normalizeOtherTypes(byte[] raw,Map<String,String> aliases){
        ClassReader reader=new ClassReader(raw);if(reader.getClassName().equals("baguchan/better_with_aquatic/api/ISwiming"))return raw;ClassWriter out=new ClassWriter(0);
        var remap=new org.objectweb.asm.commons.SimpleRemapper(aliases){@Override public String mapMethodName(String owner,String name,String desc){
            if(aliases.containsKey(owner)&&owner.equals("net/minecraft/client/render/stitcher/AtlasStitcher")&&name.equals("bindTexture")&&desc.equals("()V"))return "bind";
            return super.mapMethodName(owner,name,desc);
        }};
        reader.accept(new org.objectweb.asm.commons.ClassRemapper(new ClassVisitor(Opcodes.ASM9,out){
            @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions){
                return new MethodVisitor(Opcodes.ASM9,super.visitMethod(access,name,descriptor,signature,exceptions)){
                    @Override public void visitMethodInsn(int opcode,String owner,String name,String desc,boolean itf){
                        if(opcode==Opcodes.INVOKESTATIC&&owner.equals("net/minecraft/client/Minecraft")&&name.equals("getMinecraft")&&(desc.equals("(Ljava/lang/Class;)Lnet/minecraft/client/Minecraft;")||desc.equals("(Ljava/lang/Object;)Lnet/minecraft/client/Minecraft;"))){
                            super.visitInsn(Opcodes.POP);desc="()Lnet/minecraft/client/Minecraft;";
                        }
                        super.visitMethodInsn(opcode,owner,name,desc,itf);
                    }
                };
            }
        },remap),0);return out.toByteArray();
    }



    static byte[] adaptRendererCallback(byte[] raw,Map<String,String> ownSupers){
        final String base="net/minecraft/client/render/entity/EntityRenderer";
        final String desc="(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Entity;DDDFF)V";
        org.objectweb.asm.tree.ClassNode node=new org.objectweb.asm.tree.ClassNode();new ClassReader(raw).accept(node,0);
        if((node.access&(Opcodes.ACC_INTERFACE|Opcodes.ACC_ABSTRACT))!=0)return raw;
        String parent=node.superName;boolean reaches=false;
        for(int i=0;i<32&&parent!=null;i++){if(parent.equals(base)){reaches=true;break;}parent=ownSupers.get(parent);}
        if(!reaches||node.methods.stream().anyMatch(m->m.name.equals("render")&&m.desc.equals(desc)))return raw;
        if(node.methods.stream().noneMatch(m->m.name.equals("doRender")&&m.desc.equals(desc)&&(m.access&(Opcodes.ACC_STATIC|Opcodes.ACC_PRIVATE|Opcodes.ACC_ABSTRACT))==0))return raw;
        org.objectweb.asm.tree.MethodNode bridge=new org.objectweb.asm.tree.MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,"render",desc,null,null);
        bridge.instructions.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD,0));int slot=1;
        for(Type arg:Type.getArgumentTypes(desc)){bridge.instructions.add(new org.objectweb.asm.tree.VarInsnNode(arg.getOpcode(Opcodes.ILOAD),slot));slot+=arg.getSize();}
        bridge.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKEVIRTUAL,node.name,"doRender",desc,false));bridge.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.RETURN));node.methods.add(bridge);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);com.legacybridge.Logger.info("[bta-early] original entity renderer callback adapted: "+node.name);return writer.toByteArray();
    }
    private static final String OLD_DRAW="L"+OLD_FIELD+";drawString(L"+OLD_FONT+";Ljava/lang/String;III)V";
    private static final String NEW_DRAW="L"+NEW_FIELD+";drawStringShadow(L"+NEW_FONT+";Ljava/lang/CharSequence;III)V";
    static byte[] rewriteGuiCalls(byte[] raw,Map<String,String> aliases){
        if(aliases.isEmpty())return raw;
        org.objectweb.asm.tree.ClassNode node=new org.objectweb.asm.tree.ClassNode();
        new ClassReader(raw).accept(node,0);boolean changed=false;
        for(var method:node.methods){
            for(var insn:method.instructions){
                if(insn instanceof org.objectweb.asm.tree.MethodInsnNode call){
                    if(aliases.containsKey(OLD_FONT)&&call.owner.equals(OLD_FONT)&&call.name.equals("getStringWidth")&&call.desc.equals("(Ljava/lang/String;)I")){
                        call.name="stringWidth";call.desc="(Ljava/lang/CharSequence;)I";changed=true;
                    }
                    if(aliases.containsKey(OLD_FONT)&&call.owner.equals(OLD_FONT)&&call.name.equals("getCharWidth")&&call.desc.equals("(C)I")){
                        call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/client/LegacyEarlyGuiFont";call.name="charWidth";call.desc="(L"+NEW_FONT+";C)I";call.itf=false;changed=true;
                    }
                    if(aliases.containsKey(OLD_FIELD)&&aliases.containsKey(OLD_FONT)&&call.owner.equals(OLD_FIELD)&&call.name.equals("drawString")&&call.desc.equals("(L"+OLD_FONT+";Ljava/lang/String;III)V")){
                        call.name="drawStringShadow";call.desc="(L"+OLD_FONT+";Ljava/lang/CharSequence;III)V";changed=true;
                    }
                }
            }
            if(aliases.containsKey(OLD_FIELD)&&aliases.containsKey(OLD_FONT)){
                changed|=rewriteSelectors(method.visibleAnnotations);changed|=rewriteSelectors(method.invisibleAnnotations);
            }
        }
        if(!changed)return raw;ClassWriter out=new ClassWriter(0);node.accept(out);return out.toByteArray();
    }
    private static boolean rewriteSelectors(List<org.objectweb.asm.tree.AnnotationNode> annotations){
        boolean changed=false;if(annotations==null)return false;
        for(var a:annotations)if(a.values!=null)for(int i=1;i<a.values.size();i+=2){
            Object v=a.values.get(i);if("target".equals(a.values.get(i-1))&&OLD_DRAW.equals(v)){a.values.set(i,NEW_DRAW);changed=true;}
            else if(v instanceof org.objectweb.asm.tree.AnnotationNode n)changed|=rewriteSelectors(List.of(n));
            else if(v instanceof List<?> list)for(Object item:list)if(item instanceof org.objectweb.asm.tree.AnnotationNode n)changed|=rewriteSelectors(List.of(n));
        }return changed;
    }
    private static void check(String value,ZipFile archive,Set<String> marks){
        if(value==null)return;var match=TYPE.matcher(value);
        while(match.find()){String ref=match.group();if(EARLY.containsKey(ref)&&archive.getEntry(ref+".class")==null)marks.add(ref);}
    }
}
