  
                             
   
                                        
                                            
                                                     
                                         
                                               
                                                     
                                               
   
package com.legacybridge;

import com.legacybridge.Logger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Frame;
import org.objectweb.asm.tree.analysis.Interpreter;
import org.objectweb.asm.tree.analysis.SourceInterpreter;
import org.objectweb.asm.tree.analysis.SourceValue;

public final class LegacyMillenaireHeights {
    private static final String WORLD = "net/minecraft/core/world/World";
    private static final String INFO = "MLWorldInfo";
    private static final Set<String> HEIGHT_FIELDS = new HashSet<String>(Arrays.asList("topGround", "constructionHeight", "spaceAbove"));
    private static final Set<String> TYPES = new HashSet<String>(Arrays.asList("MLWorldInfo", "MLHelper", "MLAStarPathing", "MLBuildingPlan", "MLTileEntityBuilding"));
    private static final Set<String> CHECKED_HELPERS = new HashSet<String>(Arrays.asList("getBlock", "getBlockMeta", "setBlock", "setBlockAndMetadata", "setBlockMetadata"));

    private LegacyMillenaireHeights() {
    }

                                                                                  
    public static int chunkX(net.minecraft.core.world.chunk.Chunk chunk){return chunk.pos.x;}
    public static int chunkZ(net.minecraft.core.world.chunk.Chunk chunk){return chunk.pos.z;}
    public static int legacyChunkBlock(net.minecraft.core.world.chunk.Chunk chunk,int x,int y,int z){
        int id=LegacyIdMap.blockLegacy(chunk.getBlockId(new net.minecraft.core.world.pos.ChunkTilePos(x,y,z)));
        Object[] a=net.minecraft.src.Block.blocksList;
        return id>0 && (a==null||id>=a.length||a[id]==null)?0:id;
    }

                                                                                    
    private static int remapChunkReads(MethodNode m){
        if(!m.name.equals("updateChunk")||!m.desc.equals("(II)V"))return 0;
        String chunk="net/minecraft/core/world/chunk/Chunk", bridge="com/legacybridge/LegacyMillenaireHeights";
        int nx=0,nz=0,nb=0;
        for(AbstractInsnNode i:m.instructions.toArray()){
            if(i instanceof FieldInsnNode f&&f.getOpcode()==180&&f.owner.equals(chunk)&&f.desc.equals("I")){
                if(f.name.equals("xPosition"))nx++;else if(f.name.equals("zPosition"))nz++;
            }else if(i instanceof MethodInsnNode c&&c.getOpcode()==182&&c.owner.equals(chunk)&&c.name.equals("getBlockID")&&c.desc.equals("(III)I"))nb++;
        }
        if(nx!=1||nz!=1||nb!=7)return 0;
        for(AbstractInsnNode i:m.instructions.toArray()){
            if(i instanceof FieldInsnNode f&&f.getOpcode()==180&&f.owner.equals(chunk)&&f.desc.equals("I")&&(f.name.equals("xPosition")||f.name.equals("zPosition")))
                m.instructions.set(i,new MethodInsnNode(184,bridge,f.name.equals("xPosition")?"chunkX":"chunkZ","(L"+chunk+";)I",false));
            else if(i instanceof MethodInsnNode c&&c.getOpcode()==182&&c.owner.equals(chunk)&&c.name.equals("getBlockID")&&c.desc.equals("(III)I"))
                m.instructions.set(i,new MethodInsnNode(184,bridge,"legacyChunkBlock","(L"+chunk+";III)I",false));
        }
        return nx+nz+nb;
    }

    private static final Set<String> namesReported=java.util.Collections.synchronizedSet(new HashSet<>());
                                                                              
                                                                               
                                                                                
    public static String itemName(int id,int meta){
        var stack=new net.minecraft.src.ItemStack(id,1,meta);
        var items=net.minecraft.src.Item.itemsList;
        if(id>=0&&id<items.length&&items[id]!=null){
            String translated=net.minecraft.src.StringTranslate.getInstance().translateNamedKey(items[id].getItemNameIS(stack));
            if(translated!=null&&!translated.isBlank())return translated;
        }
        var actual=stack.toCore();
        if(actual!=null&&actual.getItem()!=null){
            String display=actual.getItem().getTranslatedName(actual);
            if(display!=null&&!display.isBlank()){
                if(namesReported.add(id+":"+meta))Logger.info("[millenaire] item name legacy "+id+":"+meta+" -> "+actual.getItem().namespaceID+" ("+display+")");
                return display;
            }
        }
        if(namesReported.add(id+":"+meta))Logger.warn("[millenaire] unresolved actual legacy trade item "+id+":"+meta);
        return "[Missing item "+id+":"+meta+"]";
    }
    private static int remapItemName(MethodNode m){
        if(!m.name.equals("getItemName")||!m.desc.equals("(II)Ljava/lang/String;")||(m.access&8)==0)return 0;
        int table=0,translate=0;
        for(AbstractInsnNode i:m.instructions.toArray()){
            if(i instanceof FieldInsnNode f&&f.getOpcode()==178&&f.owner.equals("net/minecraft/src/Item")&&f.name.equals("itemsList")&&f.desc.equals("[Lnet/minecraft/src/Item;"))table++;
            else if(i instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/src/StringTranslate")&&c.name.equals("translateNamedKey")&&c.desc.equals("(Ljava/lang/String;)Ljava/lang/String;"))translate++;
        }
        if(table!=1||translate!=1)return 0;
        m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();
        m.instructions.add(new VarInsnNode(21,0));m.instructions.add(new VarInsnNode(21,1));
        m.instructions.add(new MethodInsnNode(184,"com/legacybridge/LegacyMillenaireHeights","itemName","(II)Ljava/lang/String;",false));m.instructions.add(new InsnNode(176));return 1;
    }

    static byte[] remap(byte[] byArray) {
        ClassReader classReader = new ClassReader(byArray);
        String string = classReader.getClassName();
        if (!TYPES.contains(string)) {
            return byArray;
        }
        ClassNode classNode = new ClassNode();
        classReader.accept(classNode, 0);
        int n = 0;
        for (MethodNode object2 : classNode.methods) {
            if (object2.instructions.size() == 0) continue;
            if (string.equals(INFO)) n += remapChunkReads(object2);
            if (string.equals("MLHelper")) n += remapItemName(object2);
            try {
                n += LegacyMillenaireHeights.remapMethod(string, object2);
            }
            catch (AnalyzerException analyzerException) {
                throw new IllegalStateException("Could not verify Millenaire height migration at " + string + "." + object2.name, analyzerException);
            }
        }
        if (string.equals(INFO)) {
            for (FieldNode fieldNode : classNode.fields) {
                if (!HEIGHT_FIELDS.contains(fieldNode.name) || !fieldNode.desc.equals("[[B")) continue;
                fieldNode.desc = "[[I";
                ++n;
            }
        }
        if (n == 0) {
            return byArray;
        }
        ClassWriter classWriter = new ClassWriter(classReader, 1);
        classNode.accept(classWriter);
        Logger.info("[millenaire] Terrain height migrations " + string + ": " + n);
        return classWriter.toByteArray();
    }

    private static int remapMethod(String string, MethodNode methodNode) throws AnalyzerException {
        int n;
        AbstractInsnNode abstractInsnNode2;
        Frame[] frameArray;
        AbstractInsnNode[] abstractInsnNodeArray = methodNode.instructions.toArray();
        boolean bl = false;
        AbstractInsnNode[] abstractInsnNodeArray2 = abstractInsnNodeArray;
        int n2 = abstractInsnNodeArray.length;
        int n3 = 0;
        while (n3 < n2) {
            AbstractInsnNode candidate = abstractInsnNodeArray2[n3];
            if (candidate instanceof FieldInsnNode && LegacyMillenaireHeights.isHeight((FieldInsnNode)candidate)) {
                bl = true;
                break;
            }
            ++n3;
        }
        frameArray = bl ? new Analyzer((Interpreter)new SourceInterpreter()).analyze(string, methodNode) : null;
        IdentityHashMap<AbstractInsnNode, Integer> identityHashMap = new IdentityHashMap<AbstractInsnNode, Integer>();
        if (bl) {
            n2 = 0;
            while (n2 < abstractInsnNodeArray.length) {
                identityHashMap.put(abstractInsnNodeArray[n2], n2);
                ++n2;
            }
        }
        ArrayList<AbstractInsnNode> arrayList = new ArrayList<AbstractInsnNode>();
        if (bl) {
            int n4 = 0;
            while (n4 < abstractInsnNodeArray.length) {
                abstractInsnNode2 = abstractInsnNodeArray[n4];
                Frame frame = frameArray[n4];
                if (frame != null && (abstractInsnNode2.getOpcode() == 51 || abstractInsnNode2.getOpcode() == 84)) {
                    n = frame.getStackSize() - (abstractInsnNode2.getOpcode() == 51 ? 2 : 3);
                    if (n >= 0 && LegacyMillenaireHeights.fromHeight((SourceValue)frame.getStack(n), identityHashMap, frameArray, new HashSet<AbstractInsnNode>())) {
                        arrayList.add(abstractInsnNode2);
                    }
                }
                ++n4;
            }
        }
        int n5 = 0;
        for (AbstractInsnNode candidate : arrayList) {
            methodNode.instructions.set(candidate, new InsnNode(candidate.getOpcode() == 51 ? 46 : 79));
            ++n5;
        }
        AbstractInsnNode[] abstractInsnNodeArray3 = abstractInsnNodeArray;
        n = abstractInsnNodeArray.length;
        int n6 = 0;
        while (n6 < n) {
            InsnList insnList;
            abstractInsnNode2 = abstractInsnNodeArray3[n6];
            if (abstractInsnNode2 instanceof FieldInsnNode && LegacyMillenaireHeights.isHeight((FieldInsnNode)abstractInsnNode2)) {
                ((FieldInsnNode)abstractInsnNode2).desc = "[[I";
                ++n5;
            } else if (string.equals(INFO) && abstractInsnNode2 instanceof MultiANewArrayInsnNode && ((MultiANewArrayInsnNode)abstractInsnNode2).desc.equals("[[B")) {
                ((MultiANewArrayInsnNode)abstractInsnNode2).desc = "[[I";
                ++n5;
            } else if (string.equals(INFO) && abstractInsnNode2 instanceof TypeInsnNode && ((TypeInsnNode)abstractInsnNode2).desc.equals("[[B")) {
                ((TypeInsnNode)abstractInsnNode2).desc = "[[I";
                ++n5;
            } else if (string.equals(INFO) && abstractInsnNode2 instanceof MethodInsnNode && ((MethodInsnNode)abstractInsnNode2).owner.equals("[[B")) {
                ((MethodInsnNode)abstractInsnNode2).owner = "[[I";
                ++n5;
            } else if (string.equals(INFO) && methodNode.name.equals("updateChunk")) {
                if (abstractInsnNode2.getOpcode() == 145) {
                    methodNode.instructions.remove(abstractInsnNode2);
                    ++n5;
                } else if (abstractInsnNode2 instanceof IntInsnNode && ((IntInsnNode)abstractInsnNode2).operand == 127) {
                    insnList = new InsnList();
                    insnList.add(new VarInsnNode(25, 0));
                    insnList.add(new FieldInsnNode(180, INFO, "world", "Lnet/minecraft/core/world/World;"));
                    LegacyMillenaireHeights.addLimit(insnList, 1);
                    methodNode.instructions.insertBefore(abstractInsnNode2, insnList);
                    methodNode.instructions.remove(abstractInsnNode2);
                    ++n5;
                }
            } else if (string.equals("MLHelper") && methodNode.desc.startsWith("(Lnet/minecraft/core/world/World;")) {
                if (CHECKED_HELPERS.contains(methodNode.name) && abstractInsnNode2 instanceof LdcInsnNode && Double.valueOf(128.0).equals(((LdcInsnNode)abstractInsnNode2).cst)) {
                    insnList = new InsnList();
                    insnList.add(new VarInsnNode(25, 0));
                    LegacyMillenaireHeights.addLimit(insnList, 0);
                    insnList.add(new InsnNode(135));
                    methodNode.instructions.insertBefore(abstractInsnNode2, insnList);
                    methodNode.instructions.remove(abstractInsnNode2);
                    ++n5;
                } else if (methodNode.name.equals("findTopSoilBlock") && abstractInsnNode2 instanceof IntInsnNode && ((IntInsnNode)abstractInsnNode2).operand == 126) {
                    insnList = new InsnList();
                    insnList.add(new VarInsnNode(25, 0));
                    LegacyMillenaireHeights.addLimit(insnList, 2);
                    methodNode.instructions.insertBefore(abstractInsnNode2, insnList);
                    methodNode.instructions.remove(abstractInsnNode2);
                    ++n5;
                }
            }
            ++n6;
        }
        return n5;
    }

    private static boolean isHeight(FieldInsnNode fieldInsnNode) {
        return fieldInsnNode.owner.equals(INFO) && fieldInsnNode.desc.equals("[[B") && HEIGHT_FIELDS.contains(fieldInsnNode.name);
    }

    private static boolean fromHeight(SourceValue sourceValue, Map<AbstractInsnNode, Integer> map, Frame<SourceValue>[] frameArray, Set<AbstractInsnNode> set) {
        if (sourceValue == null || sourceValue.insns.isEmpty()) {
            return false;
        }
        for (AbstractInsnNode abstractInsnNode : sourceValue.insns) {
            if (!set.add(abstractInsnNode)) continue;
            if (abstractInsnNode instanceof FieldInsnNode && LegacyMillenaireHeights.isHeight((FieldInsnNode)abstractInsnNode)) {
                return true;
            }
            Integer n = map.get(abstractInsnNode);
            if (n == null || frameArray[n] == null) continue;
            Frame<SourceValue> frame = frameArray[n];
            int n2 = frame.getStackSize();
            int n3 = abstractInsnNode.getOpcode();
            if ((n3 == 50 || n3 == 92) && n2 >= 2 && LegacyMillenaireHeights.fromHeight((SourceValue)frame.getStack(n2 - 2), map, frameArray, set)) {
                return true;
            }
            if ((n3 == 192 || n3 == 58 || n3 == 89) && n2 >= 1 && LegacyMillenaireHeights.fromHeight((SourceValue)frame.getStack(n2 - 1), map, frameArray, set)) {
                return true;
            }
            if (n3 != 25 || !LegacyMillenaireHeights.fromHeight((SourceValue)frame.getLocal(((VarInsnNode)abstractInsnNode).var), map, frameArray, set)) continue;
            return true;
        }
        return false;
    }

    private static void addLimit(InsnList insnList, int n) {
        insnList.add(new MethodInsnNode(182, WORLD, "getHeightBlocks", "()I", false));
        if (n > 0) {
            insnList.add(new InsnNode(n == 1 ? 4 : 5));
            insnList.add(new InsnNode(100));
        }
    }
}

