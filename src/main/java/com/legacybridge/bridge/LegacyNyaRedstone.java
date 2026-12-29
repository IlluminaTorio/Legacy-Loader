package com.legacybridge.bridge;
import com.legacybridge.LegacyWorldSourceAccess;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicWireRedstone;
import net.minecraft.src.BlockLogicLegacy;
import net.minecraft.src.IBlockAccess;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.lang.reflect.Method;
public final class LegacyNyaRedstone {
    private static final String WORLD="net/minecraft/core/world/World", BRIDGE="com/legacybridge/bridge/LegacyNyaRedstone";
    private static final String PROVIDER="net.danygames2014.nyalib.block.RedstoneLevelProvider";
    private record Provider(Method weak,Method strong){}
    private static final ClassValue<Provider> PROVIDERS=new ClassValue<>(){
        protected Provider computeValue(Class<?> type){
            try{
                Class<?> api=Class.forName(PROVIDER,false,type.getClassLoader());
                if(!api.isAssignableFrom(type))return new Provider(null,null);
                return new Provider(api.getMethod("getSidePowerLevel",IBlockAccess.class,int.class,int.class,int.class,int.class),api.getMethod("getSideStrongPowerLevel",World.class,int.class,int.class,int.class,int.class));
            }catch(ClassNotFoundException|NoSuchMethodException|LinkageError absent){return new Provider(null,null);}
        }
    };
    private LegacyNyaRedstone(){}
    private static int clamp(int n){return Math.max(0,Math.min(15,n));}
    private static int source(Block<?> block,World world,TilePos p,Side side,boolean strong){
        if(!(block.getLogic() instanceof BlockLogicLegacy logic)||logic.legacyBlock==null)return -1;
        Object target=logic.legacyBlock;Provider provider=PROVIDERS.get(target.getClass());Method method=strong?provider.strong:provider.weak;
        if(method==null)return -1;
        try{
            Object access=strong?world:(world instanceof IBlockAccess?(IBlockAccess)(Object)world:new LegacyWorldSourceAccess(world));
            return clamp(((Number)method.invoke(target,access,p.x,p.y,p.z,side.id)).intValue());
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original NyaLib redstone provider failed",e);}
    }
    private static boolean loaded(World w,TilePos p){return w!=null&&p.y>=0&&p.y<w.getHeightBlocks()&&w.isBlockLoaded(p);}
    private static int direct(World w,TilePos p,Side side){
        if(!loaded(w,p))return 0;Block<?> block=w.getBlockType(p);if(block==null||block==Blocks.AIR)return 0;
        int source=source(block,w,p,side,true);if(source>=0)return source;
        if(!w.hasDirectSignal(p,side))return 0;
        return block.getLogic() instanceof BlockLogicWireRedstone?clamp(w.getBlockData(p)&15):15;
    }
    private static int maxDirect(World w,TilePos p,Side exclude){
        int max=0;TilePos neighbor=new TilePos();
        for(Side side:Side.sides){if(side==exclude)continue;p.add(side.direction(),neighbor);max=Math.max(max,direct(w,neighbor,side));if(max==15)return max;}
        return max;
    }
    private static int weak(World w,TilePos p,Side side){
        if(!loaded(w,p))return 0;Block<?> block=w.getBlockType(p);if(block==null||block==Blocks.AIR)return 0;
        int level=0;
        if(block==Blocks.PUMPKIN_REDSTONE)level=maxDirect(w,p,Side.fromId(w.getBlockData(p)));
        else if(w.isBlockNormalCube(p)&&block!=Blocks.BLOCK_REDSTONE&&block!=Blocks.MATCHER&&block!=Blocks.MATCHER_ACTIVE)level=maxDirect(w,p,null);
        int source=source(block,w,p,side,false);if(source>=0)return Math.max(level,source);
        if(block.isEmittingSignal(w,p,side))level=Math.max(level,block.getLogic() instanceof BlockLogicWireRedstone?clamp(w.getBlockData(p)&15):15);
        return level;
    }
    public static int getStrongPowerLevelOnSide(World w,int x,int y,int z,int side){return direct(w,new TilePos(x,y,z),Side.fromId(side));}
    public static int getPowerLevelOnSide(World w,int x,int y,int z,int side){return weak(w,new TilePos(x,y,z),Side.fromId(side));}
    public static int getStrongPowerLevel(World w,int x,int y,int z){return maxDirect(w,new TilePos(x,y,z),null);}
    public static int getPowerLevel(World w,int x,int y,int z){
        int max=0;TilePos p=new TilePos(x,y,z),neighbor=new TilePos();
        for(Side side:Side.sides){p.add(side.direction(),neighbor);max=Math.max(max,weak(w,neighbor,side));if(max==15)return max;}
        return max;
    }
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);var node=new ClassNode();reader.accept(node,0);boolean changed=false;
        for(var m:node.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals(WORLD)){
            boolean side=c.name.equals("getPowerLevelOnSide")||c.name.equals("getStrongPowerLevelOnSide");
            boolean all=c.name.equals("getPowerLevel")||c.name.equals("getStrongPowerLevel");
            if(!(side&&c.desc.equals("(IIII)I")||all&&c.desc.equals("(III)I")))continue;
            c.setOpcode(Opcodes.INVOKESTATIC);c.owner=BRIDGE;c.desc="(L"+WORLD+";"+c.desc.substring(1);c.itf=false;changed=true;
        }
        if(!changed)return raw;ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
