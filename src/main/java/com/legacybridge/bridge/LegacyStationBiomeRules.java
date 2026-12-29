package com.legacybridge.bridge;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.WorldChunkManager;
import net.minecraft.core.world.World;
import java.lang.reflect.Method;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyStationBiomeRules implements Opcodes {
    private static final String BIOME="net/minecraft/src/BiomeGenBase",B="L"+BIOME+";";
    private static final String STATION="net/modificationstation/stationapi/api/worldgen/biome/StationBiome";
    private static final String COLOR="Lnet/modificationstation/stationapi/api/worldgen/biome/BiomeColorProvider;";
    private static final String RULE="Lnet/modificationstation/stationapi/api/worldgen/surface/SurfaceRule;";
    private static final String STATE="Lnet/modificationstation/stationapi/api/block/BlockState;";
    private static final String WORLD="Lnet/minecraft/core/world/World;";
    private static final String SELF="com/legacybridge/bridge/LegacyStationBiomeRules";
    private static final Map<BiomeGenBase,Data> DATA=Collections.synchronizedMap(new WeakHashMap<>());
    private static final class Data {
        final List<Object> rules=new ArrayList<>();
        final Object[] colors=new Object[3];
        boolean precipitation=true,snow=false,noDimensionFeatures;
        int min=40,max=128,particleMin=-1,particleMax=-1;
        boolean emissive=false;
        Object ambience;
    }
    private record RuleHooks(Method can,Method apply){}
    private static final ClassValue<RuleHooks> RULE_HOOKS=new ClassValue<>(){
        protected RuleHooks computeValue(Class<?> type){
            try{
                var loader=type.getClassLoader();
                Class<?> rule=Class.forName("net.modificationstation.stationapi.api.worldgen.surface.SurfaceRule",false,loader);
                Class<?> state=Class.forName("net.modificationstation.stationapi.api.block.BlockState",false,loader);
                if(!rule.isAssignableFrom(type))throw new IllegalStateException("Unexpected source biome surface rule");
                return new RuleHooks(rule.getMethod("canApply",World.class,int.class,int.class,int.class,state),rule.getMethod("apply",World.class,int.class,int.class,int.class));
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station surface rule API",e);}
        }
    };
    private LegacyStationBiomeRules(){}
    private static Data d(BiomeGenBase b){return DATA.computeIfAbsent(Objects.requireNonNull(b),ignored->new Data());}
    public static void addSurfaceRule(BiomeGenBase b,Object rule){d(b).rules.add(Objects.requireNonNull(rule));}
    public static void setPrecipitation(BiomeGenBase b,boolean value){d(b).precipitation=value;}
    public static void setSnow(BiomeGenBase b,boolean value){d(b).snow=value;}
    public static void setNoDimensionFeatures(BiomeGenBase b,boolean value){d(b).noDimensionFeatures=value;}
    public static boolean isNoDimensionFeatures(BiomeGenBase b){return d(b).noDimensionFeatures;}
    public static boolean noSurfaceRules(BiomeGenBase b){return d(b).rules.isEmpty();}
    public static boolean precipitation(BiomeGenBase b){return d(b).precipitation;}
    public static boolean snow(BiomeGenBase b){return d(b).snow;}
    public static void setMinHeight(BiomeGenBase b,int value){d(b).min=value;}
    public static void setMaxHeight(BiomeGenBase b,int value){d(b).max=value;}
    public static int getMinHeight(BiomeGenBase b){return d(b).min;}
    public static int getMaxHeight(BiomeGenBase b){return d(b).max;}
    public static List<Object> rules(BiomeGenBase b){return List.copyOf(d(b).rules);}
    public static void setGrassColorProvider(BiomeGenBase b,Object value){d(b).colors[0]=Objects.requireNonNull(value);}
    public static void setLeavesColor(BiomeGenBase b,Object value){d(b).colors[1]=Objects.requireNonNull(value);}
    public static void setFogColor(BiomeGenBase b,Object value){d(b).colors[2]=Objects.requireNonNull(value);}
    public static Object colorProvider(BiomeGenBase b,int k,Class<?> source){
        Object provider=d(b).colors[k];if(provider!=null)return provider;
        try{
            Class<?> type=Class.forName("net.modificationstation.stationapi.impl.worldgen.BiomeColorsImpl",true,source.getClassLoader());
            return type.getField(new String[]{"DEFAULT_GRASS_COLOR","DEFAULT_LEAVES_COLOR","DEFAULT_FOG_COLOR"}[k]).get(null);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original default biome color",e);}
    }
    public static int color(BiomeGenBase b,int k,WorldChunkManager manager,int x,int z,Class<?> source){
        Object provider=colorProvider(b,k,source);
        try{
            Class<?> api=Class.forName("net.modificationstation.stationapi.api.worldgen.biome.BiomeColorProvider",false,provider.getClass().getClassLoader());
            return ((Number)api.getMethod("getColor",WorldChunkManager.class,int.class,int.class).invoke(provider,manager,x,z)).intValue();
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original source biome color",e);}
    }
    public static void applySurfaceRules(BiomeGenBase biome,World world,int x,int y,int z,Object state){applyRules(d(biome).rules,world,x,y,z,state);}
    static void applyRules(List<Object> rules,World world,int x,int y,int z,Object state){
        for(Object rule:rules){
            try{
                RuleHooks hooks=RULE_HOOKS.get(rule.getClass());
                if(Boolean.TRUE.equals(hooks.can.invoke(rule,world,x,y,z,state))){hooks.apply.invoke(rule,world,x,y,z);return;}
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original source surface rule "+rule.getClass().getName(),e);}
        }
    }
    public static BiomeGenBase bnb_setBiomeAmbience(BiomeGenBase b,Object id){d(b).ambience=id;return b;}
    public static BiomeGenBase bnb_setParticleProperties(BiomeGenBase b,int min,int max,boolean emissive){var d=d(b);d.particleMin=min;d.particleMax=max;d.emissive=emissive;return b;}
    public static int bnb_getParticleTexture(BiomeGenBase b,Random random){var d=d(b);return d.particleMin<0?-1:random.nextInt(d.particleMax-d.particleMin+1)+d.particleMin;}
    public static boolean bnb_getParticleEmissive(BiomeGenBase b){return d(b).emissive;}
    private static final Map<String,String> BASIC=Map.of("setPrecipitation","(Z)V","setSnow","(Z)V","setNoDimensionFeatures","(Z)V","isNoDimensionFeatures","()Z","noSurfaceRules","()Z","setMinHeight","(I)V","setMaxHeight","(I)V","getMinHeight","()I","getMaxHeight","()I");
    private static int kind(String name){return switch(name){case "getGrassColor"->0;case "getLeavesColor"->1;case "getFogColor"->2;default->-1;};}
    private static boolean setter(String name){return name.equals("setGrassColorProvider")||name.equals("setLeavesColor")||name.equals("setFogColor");}
    private static String staticDesc(String descriptor){return "("+B+descriptor.substring(1);}
    private static void route(MethodInsnNode c,String name,String descriptor){c.setOpcode(INVOKESTATIC);c.owner=SELF;c.name=name;c.desc=descriptor;c.itf=false;}
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;Set<Integer> wrappers=new TreeSet<>();
        for(var m:node.methods)for(var i:m.instructions.toArray()){
            if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals(BIOME)){
                int k=kind(c.name);
                if(BASIC.getOrDefault(c.name,"").equals(c.desc)){route(c,c.name,staticDesc(c.desc));changed=true;}
                else if(setter(c.name)&&c.desc.equals("("+COLOR+")V")){route(c,c.name,"("+B+"Ljava/lang/Object;)V");changed=true;}
                else if(c.name.equals("addSurfaceRule")&&c.desc.equals("("+RULE+")V")){route(c,c.name,"("+B+"Ljava/lang/Object;)V");changed=true;}
                else if(c.name.equals("applySurfaceRules")&&c.desc.equals("("+WORLD+"III"+STATE+")V")){route(c,c.name,"("+B+WORLD+"IIILjava/lang/Object;)V");changed=true;}
                else if(k>=0&&c.desc.equals("()"+COLOR)){c.setOpcode(INVOKESTATIC);c.owner=node.name;c.name="ll$biomeColor"+k;c.desc="("+B+")"+COLOR;c.itf=(node.access&ACC_INTERFACE)!=0;wrappers.add(k);changed=true;}
            }else if(i instanceof InvokeDynamicInsnNode indy){
                for(int n=0;n<indy.bsmArgs.length;n++)if(indy.bsmArgs[n] instanceof Handle h){
                    int k=kind(h.getName());
                    if((h.getOwner().equals(STATION)||h.getOwner().equals(BIOME))&&k>=0&&h.getDesc().equals("()"+COLOR)){
                        indy.bsmArgs[n]=new Handle(H_INVOKESTATIC,node.name,"ll$biomeColor"+k,"("+B+")"+COLOR,(node.access&ACC_INTERFACE)!=0);wrappers.add(k);changed=true;
                    }else if((h.getOwner().equals(BIOME)||h.getOwner().equals(STATION)&&indy.desc.startsWith("("+B))&&h.getName().equals("addSurfaceRule")&&h.getDesc().equals("("+RULE+")V")){
                        indy.bsmArgs[n]=new Handle(H_INVOKESTATIC,SELF,"addSurfaceRule","("+B+"Ljava/lang/Object;)V",false);changed=true;
                    }
                }
            }
        }
        for(int k:wrappers){
            var m=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,"ll$biomeColor"+k,"("+B+")"+COLOR,null,null);
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new LdcInsnNode(k));m.instructions.add(new LdcInsnNode(Type.getObjectType(node.name)));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,SELF,"colorProvider","("+B+"ILjava/lang/Class;)Ljava/lang/Object;",false));
            m.instructions.add(new TypeInsnNode(CHECKCAST,COLOR.substring(1,COLOR.length()-1)));m.instructions.add(new InsnNode(ARETURN));node.methods.add(m);
        }
        if(!changed)return raw;var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    public static byte[] bnbTransform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false;
        if(node.name.equals("paulevs/bnb/world/biome/BNBBiomeSource")){
            String desc="(II)"+B,grid="(["+B+"IIII)["+B;
            if(node.methods.stream().anyMatch(m->m.name.equals("getBiomeGenAt")&&m.desc.equals(desc))||node.methods.stream().noneMatch(m->m.name.equals("loadBlockGeneratorData")&&m.desc.equals(grid)))throw new IllegalStateException("Unexpected original BNB biome source query");
            var m=new MethodNode(ACC_PUBLIC,"getBiomeGenAt",desc,null,null);
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new InsnNode(ACONST_NULL));m.instructions.add(new VarInsnNode(ILOAD,1));m.instructions.add(new VarInsnNode(ILOAD,2));
            m.instructions.add(new InsnNode(ICONST_1));m.instructions.add(new InsnNode(ICONST_1));m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,node.name,"loadBlockGeneratorData",grid,false));
            m.instructions.add(new InsnNode(ICONST_0));m.instructions.add(new InsnNode(AALOAD));m.instructions.add(new InsnNode(ARETURN));m.maxStack=6;m.maxLocals=3;node.methods.add(m);changed=true;
        }
        for(var m:node.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals(BIOME)){
            if(c.name.equals("bnb_setBiomeAmbience")&&c.desc.endsWith(")"+B)){route(c,c.name,"("+B+"Ljava/lang/Object;)"+B);changed=true;}
            else if(c.name.equals("bnb_setParticleProperties")&&c.desc.equals("(IIZ)"+B)){route(c,c.name,staticDesc(c.desc));changed=true;}
            else if(c.name.equals("bnb_getParticleTexture")&&c.desc.equals("(Ljava/util/Random;)I")){route(c,c.name,staticDesc(c.desc));changed=true;}
            else if(c.name.equals("bnb_getParticleEmissive")&&c.desc.equals("()Z")){route(c,c.name,staticDesc(c.desc));changed=true;}
        }
        if(!changed)return raw;var writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
