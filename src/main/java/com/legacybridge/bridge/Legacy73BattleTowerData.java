package com.legacybridge.bridge;
import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class Legacy73BattleTowerData {
    private Legacy73BattleTowerData(){}
    static byte[] resource(String name, byte[] raw){
        if(!name.equals("assets/betterbattletowers/recipes/blast_furnace.json"))return raw;
        JsonArray recipes=JsonParser.parseString(new String(raw,StandardCharsets.UTF_8)).getAsJsonArray();
        if(recipes.size()!=1)return raw;
        JsonObject recipe=recipes.get(0).getAsJsonObject();
        if(!"minecraft:blast_furnace/obsidian_to_slab".equals(recipe.get("name").getAsString())||recipe.has("a")||!recipe.has("input"))return raw;
        recipe.add("a",recipe.remove("input"));
        return recipes.toString().getBytes(StandardCharsets.UTF_8);
    }


    public static Object towerProperties(Gson gson,String raw,java.lang.reflect.Type type){
        var root=JsonParser.parseString(raw).getAsJsonArray();
        String missing="minecraft:block/cobble_netherrack_igneous";

        try {
            var namespace=net.minecraft.core.util.collection.NamespaceID.fromPool(missing);
            if(namespace!=null&&net.minecraft.core.block.Blocks.blockMap.containsKey(namespace))return gson.fromJson(raw,type);
        } catch(net.minecraft.core.util.HardIllegalArgumentException absent) {   }
        JsonArray chosen=null;int index=-1;int hits=0;
        for(JsonElement biome:root){var obj=biome.getAsJsonObject();if(!"minecraft:overworld.hell".equals(obj.get("biome").getAsString()))continue;
            for(JsonElement prop:obj.getAsJsonArray("tower_properties")){
                var variant=prop.getAsJsonObject();if(!"netherrack".equals(variant.get("golem_type").getAsString()))continue;
                JsonArray decorations=variant.getAsJsonArray("tower_decoration");
                for(int n=0;n<decorations.size();n++){
                    var d=decorations.get(n).getAsJsonObject();
                    if(missing.equals(d.getAsJsonObject("decoration").get("id").getAsString())&&Math.abs(d.get("weight").getAsDouble()-0.4)<0.00001){chosen=decorations;index=n;hits++;}
                }
            }
        }
        if(hits!=1||chosen==null||chosen.size()!=4)return gson.fromJson(raw,type);
        chosen.remove(index);
        com.legacybridge.Logger.warn("[bta73] Better Than Battle Towers 4.1a: omitted one unavailable igneous netherrack decoration (original weight 0.4); original other decoration weights unchanged");
        return gson.fromJson(root,type);
    }
    static byte[] transform(String name, byte[] raw){
        if(name.equals("jamdoggie/betterbattletowers/BattleTowerMod.class"))return earlyTowerData(raw);
        if(name.equals("jamdoggie/betterbattletowers/worldgen/structures/WorldFeatureTower.class")){
            ClassNode tower=new ClassNode();new ClassReader(raw).accept(tower,0);boolean changed=false;
            for(MethodNode method:tower.methods)for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/core/world/biome/Biome")&&call.name.equals("hasSurfaceSnow")&&call.desc.equals("()Z")){
                method.instructions.insertBefore(call,new FieldInsnNode(Opcodes.GETSTATIC,"net/minecraft/core/world/biome/BiomeTags","HAS_SURFACE_SNOW","Lnet/minecraft/core/data/tag/Tag;"));call.name="hasTag";call.desc="(Lnet/minecraft/core/data/tag/Tag;)Z";changed=true;
            }
            for(MethodNode method:tower.methods)for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.GETFIELD&&field.owner.equals("net/minecraft/core/world/biome/Biome")&&field.name.equals("blockedWeathers")&&field.desc.equals("[Lnet/minecraft/core/world/weather/Weather;")){
                AbstractInsnNode next=field.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                if(next instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("java/util/Arrays")&&call.name.equals("asList")&&call.desc.equals("([Ljava/lang/Object;)Ljava/util/List;")){field.desc="Ljava/util/List;";method.instructions.remove(call);changed=true;}
            }
            if(!changed)return raw;ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);tower.accept(writer);return writer.toByteArray();
        }
        if(name.equals("jamdoggie/betterbattletowers/worldgen/data/loader/TowerDataLoader.class")){
            ClassNode loader=new ClassNode();new ClassReader(raw).accept(loader,0);
            for(MethodNode method:loader.methods)if(method.name.equals("init")&&method.desc.equals("()V"))for(AbstractInsnNode insn:method.instructions){
                if(insn instanceof MethodInsnNode call&&call.owner.equals("com/google/gson/Gson")&&call.name.equals("fromJson")&&call.desc.equals("(Ljava/lang/String;Ljava/lang/reflect/Type;)Ljava/lang/Object;")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/Legacy73BattleTowerData";call.name="towerProperties";call.desc="(Lcom/google/gson/Gson;Ljava/lang/String;Ljava/lang/reflect/Type;)Ljava/lang/Object;";call.itf=false;
                    ClassWriter writer=new ClassWriter(0);loader.accept(writer);return writer.toByteArray();
                }
            }
            return raw;
        }
        if(!name.equals("jamdoggie/betterbattletowers/worldgen/data/adapter/LootEntryJsonAdapter.class"))return raw;
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        for(MethodNode m:node.methods)if(m.name.equals("deserialize")&&m.desc.endsWith("Ljamdoggie/betterbattletowers/worldgen/data/loot/LootEntry;")){
            for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call&&call.owner.equals("com/google/gson/JsonObject")&&call.name.equals("get")&&call.desc.equals("(Ljava/lang/String;)Lcom/google/gson/JsonElement;")&&call.getPrevious() instanceof LdcInsnNode ldc&&"loot".equals(ldc.cst)){
                m.instructions.insert(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/Legacy73BattleTowerData","loot","(Lcom/google/gson/JsonElement;)Lcom/google/gson/JsonElement;",false));
                ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
            }
        }return raw;
    }


    private static byte[] earlyTowerData(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        MethodNode init=null,generate=null;for(MethodNode m:node.methods){if(m.name.equals("afterGameStart")&&m.desc.equals("()V"))init=m;else if(m.name.equals("generateTower")&&m.desc.equals("(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/chunk/Chunk;)V"))generate=m;}
        if(init==null||generate==null)return raw;
        String[] sequence={"jamdoggie/betterbattletowers/entity/golem/GolemVariants","jamdoggie/betterbattletowers/worldgen/data/loader/LootDataLoader","jamdoggie/betterbattletowers/worldgen/data/loader/TowerDataLoader","jamdoggie/betterbattletowers/worldgen/data/loader/TowerDataDefault"};
        int i=0,returns=0;for(AbstractInsnNode insn:init.instructions){if(insn.getOpcode()<0)continue;if(insn instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&i<sequence.length&&c.owner.equals(sequence[i])&&c.name.equals("init")&&c.desc.equals("()V")){i++;continue;}if(insn.getOpcode()==Opcodes.RETURN){returns++;continue;}return raw;}
        if(i!=sequence.length||returns!=1)return raw;
        AbstractInsnNode field=null;for(AbstractInsnNode insn:generate.instructions)if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals(node.name)&&f.name.equals("TOWER")&&f.desc.equals("Lnet/minecraft/core/WeightedRandomBag;")){if(field!=null)return raw;field=insn;}
        if(field==null||node.fields.stream().anyMatch(f->f.name.equals("lb$towerDataReady"))||node.methods.stream().anyMatch(m->m.name.equals("lb$loadTowerData")||m.name.equals("lb$ensureTowerData")))return raw;
        init.name="lb$loadTowerData";init.access=Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC;init.localVariables=null;
        node.fields.add(new FieldNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,"lb$towerDataReady","Z",null,null));
        MethodNode ensure=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNCHRONIZED|Opcodes.ACC_SYNTHETIC,"lb$ensureTowerData","()V",null,null);
        LabelNode done=new LabelNode();InsnList ins=ensure.instructions;ins.add(new FieldInsnNode(Opcodes.GETSTATIC,node.name,"lb$towerDataReady","Z"));ins.add(new JumpInsnNode(Opcodes.IFNE,done));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,node.name,"lb$loadTowerData","()V",false));ins.add(new InsnNode(Opcodes.ICONST_1));ins.add(new FieldInsnNode(Opcodes.PUTSTATIC,node.name,"lb$towerDataReady","Z"));ins.add(done);ins.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));ins.add(new InsnNode(Opcodes.RETURN));node.methods.add(ensure);
        MethodNode entry=new MethodNode(Opcodes.ACC_PUBLIC,"afterGameStart","()V",null,null);entry.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,node.name,"lb$ensureTowerData","()V",false));entry.instructions.add(new InsnNode(Opcodes.RETURN));node.methods.add(entry);
        generate.instructions.insertBefore(field,new MethodInsnNode(Opcodes.INVOKESTATIC,node.name,"lb$ensureTowerData","()V",false));
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    public static JsonElement loot(JsonElement element){
        if(element==null||!element.isJsonObject())return element;
        JsonElement stack=element.getAsJsonObject().get("stack");
        if(stack==null||!stack.isJsonObject())return element;
        JsonElement id=stack.getAsJsonObject().get("id");
        if(id==null||!id.isJsonPrimitive())return element;
        String old=id.getAsString();
        if(!old.equals("minecraft:item/sulphur")&&!old.equals("minecraft:item/bucket_lava"))return element;
        JsonObject copy=element.getAsJsonObject().deepCopy();
        JsonObject out=copy.getAsJsonObject("stack");
        if(old.equals("minecraft:item/sulphur"))out.addProperty("id","minecraft:item/sulfur");
        else{
            if(out.has("tag")||out.has("meta"))return element;
            out.addProperty("id","minecraft:item/bucket_iron");
            out.add("tag",JsonParser.parseString("{\"State\":{\"type\":\"TAG_String\",\"value\":\"minecraft:lava\"},\"Charges\":{\"type\":\"TAG_Int\",\"value\":1}}"));
        }
        return copy;
    }
}
