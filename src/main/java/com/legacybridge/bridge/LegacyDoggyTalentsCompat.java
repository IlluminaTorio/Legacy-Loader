package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemFood;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.IVehicle;
import net.minecraft.core.world.World;
import org.joml.primitives.AABBd;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

import java.lang.reflect.Method;
import java.util.*;

import static net.minecraft.core.item.Items.*;

                                                                       
                                                                                  
                                                                          
                                                                                  
public final class LegacyDoggyTalentsCompat {
    public static final int BLACKPELT=0,GUARDDOG=1,CREEPERSWEEPER=2,DOGLIGHT=3,HUNTERDOG=4,
            HELLHOUND=5,PILLOWPAW=6,WOLFMOUNT=7,PACKPUPPY=8,DOGGYDASH=9,FISHERDOG=10;
    private static final String[] KEYS={"BlackPelt","GuardDog","CreeperSweeper","DogLight","HunterDog",
            "HellHound","PillowPaw","WolfMount","PackPuppy","DoggyDash","FisherDog"};
    private static final Map<MobWolf,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final String MOD="mod_DoggyTalents";
    private LegacyDoggyTalentsCompat() {}

    public static final class State {
        public final int[] levels=new int[11];
        public final Random random=new Random();
        public String name="";
        public int skin;
        public boolean freeRoam,incapacitated;
        public final ItemStack[] pack=new ItemStack[15];
        boolean wet,shaking,creeperWarning;
        boolean ridingBounds;
        float previousFootSize,previousStepDownSize;
        public int mastery(){int n=0;for(int l:levels)n+=l;return n;}
    }

    public static boolean enabled(){
        for(Object mod:BridgeRuntime.REGISTERED_MODS)
            if(mod!=null&&MOD.equals(mod.getClass().getName()))return true;
        return false;
    }
    public static boolean active(MobWolf wolf){return enabled()&&wolf.isWolfTamed();}
    public static State state(MobWolf wolf){return STATES.computeIfAbsent(wolf,w->new State());}
    public static boolean owns(MobWolf wolf,Player owner){
        return wolf.isWolfTamed()&&owner!=null&&owner.uuid.equals(wolf.getWolfOwner());
    }
    public static int maximum(MobWolf wolf){return 20+state(wolf).levels[GUARDDOG]*4;}
    private static void feedback(MobWolf wolf,boolean positive){
        wolf.world.sendTrackedEntityStatusUpdatePacket(wolf,(byte)(positive?7:6));
        wolf.handleEntityEvent((byte)(positive?7:6),0.0F);
    }
    private static ItemStack held(Player p){return p.inventory.getCurrentItem();}
    private static void consumeHeld(Player p,ItemStack stack){
        if(p.getGamemode().hasBlockConsumption()&&--stack.stackSize<=0)
            p.inventory.setItem(p.inventory.getCurrentSlot(),null);
    }
    private static Item sourceItem(String field){
        for(Object mod:BridgeRuntime.REGISTERED_MODS)if(mod!=null&&MOD.equals(mod.getClass().getName()))try{
            Object v=mod.getClass().getField(field).get(null);
            if(v instanceof net.minecraft.src.Item)return ((net.minecraft.src.Item)v).toCore();
            if(v instanceof Item)return (Item)v;
        }catch(ReflectiveOperationException ignored){}
        return null;
    }
    private static boolean useTreat(Player player){
        Item treat=sourceItem("TrainingTreat");
        if(treat==null)return false;
                                                                                
        for(int i=0;i<36;i++){ItemStack s=player.inventory.getItem(i);
            if(s==null||s.getItem()!=treat||s.stackSize<=0)continue;
            if(player.getGamemode().hasBlockConsumption()&&--s.stackSize<=0)player.inventory.setItem(i,null);
            return true;
        }
        return false;
    }
    private static int skill(Item item){
        if(item==LEATHER)return BLACKPELT;if(item==INGOT_IRON)return GUARDDOG;
        if(item==GUNPOWDER)return CREEPERSWEEPER;if(item==Item.getItem(Blocks.GLOWSTONE.id()))return DOGLIGHT;
        if(item==FLINT)return HUNTERDOG;if(item==Item.getItem(Blocks.NETHERRACK.id()))return HELLHOUND;
        if(item==FEATHER_CHICKEN)return PILLOWPAW;if(item==SADDLE)return WOLFMOUNT;
        if(item==Item.getItem(Blocks.CHEST_LEGACY.id())||item==Item.getItem(Blocks.CHEST_PLANKS_OAK.id()))return PACKPUPPY;
                                                                                  
        if(item==INGOT_GOLD)return DOGGYDASH;if(item==STRING)return FISHERDOG;return -1;
    }
                                                       
    public static Boolean interact(MobWolf wolf,Player player){
        if(!active(wolf))return null;
        if(!owns(wolf,player))return null;
        State s=state(wolf);ItemStack stack=held(player);Item item=stack==null?null:stack.getItem();
        if(item==sourceItem("DoggyCaddy"))return carrierNative(stack,wolf,player);
        if(item==STICK){return invokeGui("openStats",wolf,player);}
        if(!s.incapacitated&&s.levels[PACKPUPPY]>0&&player.isSneaking()){
                                                                             
                                                                                
            if(ctrlHeld()||item==null)return invokeGui("openPack",wolf,player);
        }
        if(!s.incapacitated&&s.levels[PACKPUPPY]>0&&ctrlHeld())return invokeGui("openPack",wolf,player);
        if(item==Item.getItem(Blocks.BLOCK_LAPIS.id())){s.skin=(s.skin+1)%9;feedback(wolf,true);return true;}
        if(item==BONE&&!s.incapacitated){s.freeRoam=true;wolf.setWolfSitting(false);wolf.setTarget(null);wolf.setPathToEntity(null);return true;}
        if(item==TOOL_SHEARS&&wolf.getHealth()==maximum(wolf)&&!s.incapacitated){
            if(s.random.nextInt(32)==0){wolf.setWolfTamed(false);wolf.setWolfOwner(null);wolf.setWolfSitting(false);s.freeRoam=false;feedback(wolf,true);}
            else feedback(wolf,false);return true;
        }
        if(item==FOOD_CAKE&&s.incapacitated){consumeHeld(player,stack);s.incapacitated=false;wolf.setHealthRaw(maximum(wolf));wolf.setWolfSitting(true);feedback(wolf,true);return true;}
        if(s.incapacitated){return true;}                                                       
        int skill=skill(item);
        if(skill>=0&&s.levels[skill]<5&&useTreat(player)){
            int old=s.levels[skill],mastery=s.mastery();
            boolean success=s.random.nextInt(1+mastery+old*(mastery-old))==0;
            if(success){s.levels[skill]++;wolf.setPathToEntity(null);wolf.setTarget(null);wolf.setHealthRaw(maximum(wolf));wolf.setWolfSitting(true);}
            feedback(wolf,success);return true;
        }
        if(item instanceof ItemFood&&((ItemFood)item).getIsWolfsFavoriteMeat()){
            if(wolf.getHealth()<maximum(wolf)){consumeHeld(player,stack);wolf.heal(maximum(wolf)/4);return true;}
            if(s.levels[DOGLIGHT]>0){consumeHeld(player,stack);wolf.dropItem(new ItemStack(Blocks.TORCH_COAL,s.levels[DOGLIGHT]*2),0.0F);return true;}
        }
        if(!player.isSneaking()&&s.levels[WOLFMOUNT]>0&&item==null&&wolf.getPassenger()==null){
            s.freeRoam=false;wolf.setWolfSitting(false);wolf.setTarget(null);wolf.setPathToEntity(null);
            player.startRiding((IVehicle)(Object)wolf);return true;
        }
                                                                            
        s.freeRoam=false;
        return null;
    }
    private static boolean ctrlHeld(){
        try{
            Class<?> gui=Class.forName("com.legacybridge.bridge.LegacyDoggyGui");
            return Boolean.TRUE.equals(gui.getMethod("ctrlHeld").invoke(null));
        }catch(Throwable ignored){return false;}
    }
    private static boolean invokeGui(String name,MobWolf wolf,Player player){
        try{
            Class<?> type=Class.forName("com.legacybridge.bridge.LegacyDoggyGui");
            return Boolean.TRUE.equals(type.getMethod(name,MobWolf.class,Player.class).invoke(null,wolf,player));
        }catch(Throwable t){Logger.warn("[doggy] "+name+" failed: "+t);return false;}
    }
    public static String texture(MobWolf wolf,String vanilla){
        if(!active(wolf)||state(wolf).skin==0)return vanilla;
        try{
            Class<?> type=Class.forName("com.legacybridge.bridge.LegacyDoggyGui");
            Object tex=type.getMethod("texture",MobWolf.class,String.class).invoke(null,wolf,vanilla);
            return tex instanceof String?(String)tex:vanilla;
        }catch(Throwable ignored){return vanilla;}
    }

                                                                               
                                                                                
                                                                              
                                                                           
    public static boolean carrierNative(ItemStack stack,Entity target,Player player){
        if(!enabled()||stack==null||player==null)return false;
        CompoundTag data=stack.getData();
        if(data==null)data=new CompoundTag();
        if(data.getBooleanOrDefault("DoggyCarrierFull",false)){
            CompoundTag mobData=data.getCompound("DoggyCarrierEntity");
            Entity restored=EntityDispatcher.getInstance().createEntityFromNBT(mobData,player.world);
            if(!(restored instanceof Mob)||restored instanceof Player)return false;
            restored.moveTo(player.x+1.0,player.y,player.z,player.yRot,0);
            if(!restored.isFree(0,0,0))return false;
            if(!player.world.entityJoinedWorld(restored))return false;
            data.putBoolean("DoggyCarrierFull",false);data.putCompound("DoggyCarrierEntity",new CompoundTag());
            stack.setData(data);return true;
        }
        if(!(target instanceof Mob)||target instanceof Player||!((Mob)target).isAlive()
                ||target.world!=player.world||player.distanceToSqr(target)>36.0
                ||target.getPassenger()!=null||target.isPassenger())return false;
                                                                      
        if(target instanceof MobWolf&&((MobWolf)target).isWolfTamed()&&!owns((MobWolf)target,player))return false;
        CompoundTag mobData=new CompoundTag();
        if(!target.save(mobData))return false;
        data.putBoolean("DoggyCarrierFull",true);data.putCompound("DoggyCarrierEntity",mobData);
        stack.setData(data);target.remove();return true;
    }
    public static net.minecraft.src.ItemStack carrier(net.minecraft.src.ItemStack stack,World world,Player issuer){
        if(stack==null||issuer==null)return stack;
        Entity aimed=null;
        try{
            Object mc=BridgeRuntime.findMinecraftInstance();
            if(mc!=null){Object hit=mc.getClass().getField("objectMouseOver").get(mc);
                if(hit instanceof net.minecraft.core.util.phys.HitResult.Entity)aimed=((net.minecraft.core.util.phys.HitResult.Entity)hit).entity;}
        }catch(Throwable ignored){}
        ItemStack core=stack.backing==null?stack.toCore():stack.backing;
        carrierNative(core,aimed,issuer);
        return stack;
    }

                                                                          
    public static net.minecraft.src.ItemStack command(net.minecraft.src.ItemStack stack,World world,Player issuer,int command){
        if(!enabled()||world==null||issuer==null)return stack;
        AABBd box=new AABBd(issuer.x-16,issuer.y-4,issuer.z-16,issuer.x+17,issuer.y+5,issuer.z+17);
        for(Object obj:world.getEntitiesWithinAABB(MobWolf.class,box)){
            if(!(obj instanceof MobWolf))continue;
            MobWolf wolf=(MobWolf)obj;if(!owns(wolf,issuer))continue;
            State s=state(wolf);
            if(command==1&&(s.levels[BLACKPELT]<3||wolf.isWolfSitting()||s.incapacitated))continue;
            if(command==2&&(s.levels[HUNTERDOG]<3||wolf.isWolfSitting()||s.incapacitated))continue;
            s.freeRoam=false;
            if(command==1||command==2){
                Entity target=nearest(command==1?issuer:wolf,command);
                wolf.setWolfSitting(false);wolf.setTarget(target);
            }else{
                wolf.setPathToEntity(null);wolf.setTarget(null);
                wolf.setWolfSitting(command==3||command==5&&wolf.getHealth()!=maximum(wolf)||s.incapacitated);
            }
        }
        return stack;
    }
    private static Entity nearest(Entity center,int command){
        AABBd box=new AABBd(center.x-10,center.y-10,center.z-10,center.x+10,center.y+10,center.z+10);
        Entity best=null;double d=100.0;
        for(Object obj:center.world.getEntitiesWithinAABB(Mob.class,box)){
            if(!(obj instanceof Mob))continue;
            Mob e=(Mob)obj;String type=e.getClass().getSimpleName();
            boolean ok=command==1?(type.equals("MobZombie")||type.equals("MobSkeleton")||type.equals("MobSpider"))
                    :(type.equals("MobPig")||type.equals("MobChicken")||type.equals("MobCow"));
            double dist=center.distanceToSqr(e);if(ok&&e.isAlive()&&dist<d){best=e;d=dist;}
        }
        return best;
    }
    public static void onTick(MobWolf wolf){
        if(!active(wolf)){State old=STATES.get(wolf);if(old!=null)restoreRideBounds(wolf,old);return;}
        State s=state(wolf);
        if(!(wolf.getPassenger() instanceof Player)||s.incapacitated)restoreRideBounds(wolf,s);
        if(s.incapacitated){wolf.setHealthRaw(1);wolf.setWolfSitting(true);wolf.setTarget(null);wolf.setPathToEntity(null);return;}
        boolean nowWet=wolf.isInWaterOrRain();
        if(nowWet)s.wet=true;
        boolean shaking=wolf.getWolfShaking();
        if(s.wet&&s.shaking&&!shaking&&!nowWet){
            if(s.random.nextInt(15)<s.levels[FISHERDOG]*2){
                Item fish=s.random.nextInt(15)<s.levels[HELLHOUND]*2?FOOD_FISH_COOKED:FOOD_FISH_RAW;
                wolf.dropItem(new ItemStack(fish,1),0.0F);
            }s.wet=false;
        }
        s.shaking=shaking;
        if(s.levels[CREEPERSWEEPER]>0&&!wolf.isWolfSitting()&&!(wolf.getTarget() instanceof Mob)&&wolf.getHealth()>1){
            AABBd box=new AABBd(wolf.x-30,wolf.y-4,wolf.z-30,wolf.x+31,wolf.y+5,wolf.z+31);
            boolean near=false;for(Object e:wolf.world.getEntitiesWithinAABB(Mob.class,box))
                if(e.getClass().getSimpleName().equals("MobCreeper")){near=true;break;}
            s.creeperWarning=near&&s.random.nextInt(10)<=s.levels[CREEPERSWEEPER]*2;
        }else s.creeperWarning=false;
        if(wolf.getPassenger() instanceof Player)ride(wolf,(Player)wolf.getPassenger(),s);
    }
    private static void restoreRideBounds(MobWolf wolf,State s){
        if(!s.ridingBounds)return;
        wolf.footSize=s.previousFootSize;
        wolf.stepDownSize=s.previousStepDownSize;
        s.ridingBounds=false;
    }
    private static void ride(MobWolf wolf,Player rider,State s){
        if(s.levels[WOLFMOUNT]<=0||wolf.isInWater()&&s.levels[FISHERDOG]!=5){restoreRideBounds(wolf,s);rider.startRiding(null);return;}
        try{
            float forward,strafe;
            boolean jump;
            try {
                Object input=rider.getClass().getField("input").get(rider);
                forward=input.getClass().getField("moveForward").getFloat(input);
                strafe=input.getClass().getField("moveStrafe").getFloat(input);
                jump=input.getClass().getField("jump").getBoolean(input);
            } catch (NoSuchFieldException noClientInput) {
                                                                         
                                                                                 
                                                                               
                                                                
                java.lang.reflect.Field f=Mob.class.getDeclaredField("moveForward");
                java.lang.reflect.Field st=Mob.class.getDeclaredField("moveStrafing");
                java.lang.reflect.Field j=Mob.class.getDeclaredField("isJumping");
                f.setAccessible(true);st.setAccessible(true);j.setAccessible(true);
                forward=f.getFloat(rider);strafe=st.getFloat(rider);jump=j.getBoolean(rider);
            }
            double yaw=Math.toRadians(rider.yRot);
            double speed=(3+s.levels[DOGGYDASH]+2*s.levels[WOLFMOUNT])*(wolf.onGround?1.0:0.5)*0.1;
            wolf.yRot=rider.yRot;
            wolf.xd=(strafe*Math.cos(yaw)-forward*Math.sin(yaw))*speed;
            wolf.zd=(forward*Math.cos(yaw)+strafe*Math.sin(yaw))*speed;
                                                                     
                                                                         
                                                                         
            if(!s.ridingBounds){
                s.previousFootSize=wolf.footSize;
                s.previousStepDownSize=wolf.stepDownSize;
                s.ridingBounds=true;
            }
            wolf.footSize=1.0F;
            wolf.stepDownSize=1.0F;
            if(wolf.onGround&&jump)wolf.yd=0.5+(2*s.levels[WOLFMOUNT]+3*s.levels[PILLOWPAW])/60.0;
        }catch(Throwable ignored){}
    }
    public static int damage(MobWolf wolf,int damage,DamageType type){
        if(!active(wolf))return damage;State s=state(wolf);
        if(s.incapacitated)return 0;
        if(type==DamageType.FALL&&(s.levels[PILLOWPAW]==5||damage<=3*s.levels[PILLOWPAW]))return 0;
        if(type==DamageType.FIRE&&s.random.nextInt(6)<=s.levels[HELLHOUND])return 0;
        if(damage>=wolf.getHealth()-1){
            s.incapacitated=true;wolf.setWolfSitting(true);wolf.setTarget(null);wolf.setPathToEntity(null);return Math.max(0,wolf.getHealth()-1);
        }
        return damage;
    }
    public static boolean bite(MobWolf wolf,Entity target,int normal,DamageType type){
        if(!active(wolf))return target.hurt(wolf,normal,type);
        State s=state(wolf);if(s.incapacitated)return false;
        int damage=s.levels[BLACKPELT]==0?4:5+s.levels[BLACKPELT];
        boolean success=target.hurt(wolf,damage,type);
        if(success&&s.random.nextInt(500)<damage*s.levels[HUNTERDOG]*2){
            Item meat=s.random.nextInt(15)<s.levels[HELLHOUND]*2?FOOD_PORKCHOP_COOKED:FOOD_PORKCHOP_RAW;
            wolf.dropItem(new ItemStack(meat,1),0.0F);
        }
        if(success&&s.levels[HELLHOUND]==5)target.remainingFireTicks=Math.max(target.remainingFireTicks,600);
        return success;
    }
    public static boolean warnsOfCreeper(MobWolf wolf){return active(wolf)&&state(wolf).creeperWarning;}
    public static boolean canAttack(MobWolf wolf){return !active(wolf)||!state(wolf).incapacitated;}
    public static double leap(MobWolf wolf,double vanilla){return active(wolf)?(10+state(wolf).levels[DOGGYDASH])/40.0:vanilla;}

    public static void save(MobWolf wolf,CompoundTag tag){
        if(!enabled())return;State s=state(wolf);CompoundTag data=new CompoundTag();
        for(int i=0;i<KEYS.length;i++)data.putInt(KEYS[i],s.levels[i]);
        data.putString("WolfName",s.name);data.putInt("DoggyTex",s.skin);
        data.putBoolean("Playing",s.freeRoam);data.putBoolean("Incapacitated",s.incapacitated);
        for(int i=0;i<s.pack.length;i++)if(s.pack[i]!=null&&s.pack[i].stackSize>0)data.putCompound("Pack"+i,s.pack[i].writeToNBT(new CompoundTag()));
        tag.putCompound("LegacyDoggyTalents",data);
    }
    public static void load(MobWolf wolf,CompoundTag tag){
        if(!enabled()||!tag.containsKey("LegacyDoggyTalents"))return;
        State s=state(wolf);CompoundTag data=tag.getCompound("LegacyDoggyTalents");
        for(int i=0;i<KEYS.length;i++)s.levels[i]=Math.max(0,Math.min(5,data.getIntegerOrDefault(KEYS[i],0)));
        s.name=data.getStringOrDefault("WolfName","");s.skin=Math.max(0,Math.min(8,data.getIntegerOrDefault("DoggyTex",0)));
        s.freeRoam=data.getBooleanOrDefault("Playing",false);s.incapacitated=data.getBooleanOrDefault("Incapacitated",false);
        for(int i=0;i<s.pack.length;i++)s.pack[i]=data.containsKey("Pack"+i)?ItemStack.readItemStackFromNbt(data.getCompound("Pack"+i)):null;
        if(s.incapacitated)wolf.setHealthRaw(1);
        if(!s.name.isEmpty())wolf.setNickname(s.name);
    }

                                                                                
                                                                             
                                                              
    public static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);int command=switch(r.getClassName()){
            case "AttackEmblem"->1;case "HuntEmblem"->2;case "HaltEmblem"->3;
            case "MarchEmblem"->4;case "CheckupEmblem"->5;case "DoggyCaddy"->6;default->0;};
        if(command==0)return bytes;
        ClassNode node=new ClassNode();r.accept(node,0);
        for(MethodNode m:node.methods)if(m.name.equals("a")&&m.desc.equals("(Liz;Lfd;Lgs;)Liz;")){
            m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
            m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,2));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,3));
            if(command==6){
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyDoggyTalentsCompat","carrier","(Lnet/minecraft/src/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/src/ItemStack;",false));
            }else{
                m.instructions.add(new InsnNode(Opcodes.ICONST_0+command));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyDoggyTalentsCompat","command","(Lnet/minecraft/src/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;I)Lnet/minecraft/src/ItemStack;",false));
            }
            m.instructions.add(new InsnNode(Opcodes.ARETURN));m.maxStack=4;m.maxLocals=4;
            ClassWriter w=new ClassWriter(0);node.accept(w);return w.toByteArray();
        }
        return bytes;
    }
}
