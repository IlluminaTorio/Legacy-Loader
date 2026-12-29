package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.net.packet.PacketCustomPayload;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;




public final class LegacyVisualState {
    public static final String CHANNEL="LB73:Visual";
    private static final String TAG="lbVisual1";
    private static final int LIMIT=512;
    private static final String MO_SHA="699e0fffb97e081a492f0983ba356f2f51376f27c48c49346e38ae3abab29273";
    private static final String HORSE_SHA="6776d8cca639f89ef9c2bcb3d12fa301870f4a62b4263ca05843cb2daa049ee8";
    private static final String NETHER_SHA="b3096478e1596bb8c8e2088a6ffefca9a772cd1fd195a98349d7ceb940c322f8";
    private static final String SPIDER_SHA="67a626b28e73657ae0e5021f9d03f9269edab7c5a0d3661d4dc43276ef846c99";
    private static final String WHIRLY_SHA="1cc066971c9fb5c9c18f62809974f47c65418fb1d826aaa5a27823af832374c5";
    private static final String CLOUD_SHA="a027cec94a9b932ea2e5900595e8d3f202619adc66ede87330718b2694c8eab5";
    private static final String COW_SHA="8910d6e4f53a1eaaabc075a993c6558b263ed033fedefaf406f3961e43028ece";
    private static final String MOA_SHA="8694a09dde78aedaeaee1ff0339fce21028dc5d13ffa373f565c7cae422e40e9";
    private static final String PHYG_SHA="d4eb3811a7d02b34d59cbd00ab08ff33fcb72c9a8019089493115169d5055328";
    private static final String AETHER_SHA="ce61528130eda2482d65ee0a6c50e810688563d2dc51acefd8076b0d2498d2b9";
    private static final String BED_SHA="5481e13510527c00f5e26122858227cfc0889a0709b7a7276ba18a5bb6c6755f";
    private LegacyVisualState(){}



    public abstract static class Snapshot {
        private volatile byte[] packed;
        private Snapshot() {}
        public abstract boolean same(Snapshot other);
        abstract byte[] pack();
        private byte[] payload() {
            byte[] data=packed;
            if(data==null)packed=data=pack();
            return data;
        }
    }
    private static final class HorseSnapshot extends Snapshot {
        final int type, flags, ageBits, cap;
        final String name;
        HorseSnapshot(int type,int flags,int ageBits,int cap,String name){this.type=type;this.flags=flags;this.ageBits=ageBits;this.cap=cap;this.name=name;}
        boolean matches(int t,int f,int a,int c,String n){return type==t&&flags==f&&ageBits==a&&cap==c&&name.equals(n);}
        @Override public boolean same(Snapshot other){return other instanceof HorseSnapshot o&&matches(o.type,o.flags,o.ageBits,o.cap,o.name);}
        @Override byte[] pack(){


            var bytes=new ByteArrayOutputStream(10+name.length()*3);
            try(var out=new DataOutputStream(bytes)){
                out.writeByte(1);out.writeByte(1);out.writeByte(type);out.writeByte(flags);out.writeInt(ageBits);out.writeShort(cap);out.writeUTF(name);
            }catch(IOException impossible){throw new IllegalStateException(impossible);}
            return bytes.toByteArray();
        }
    }
    private static final class BedSnapshot extends Snapshot {
        final int colour,flags,levelBits;
        BedSnapshot(int colour,int flags,int levelBits){this.colour=colour;this.flags=flags;this.levelBits=levelBits;}
        boolean matches(int c,int f,int l){return colour==c&&flags==f&&levelBits==l;}


        @Override public boolean same(Snapshot other){return other instanceof BedSnapshot o&&colour==o.colour&&flags==o.flags;}
        @Override byte[] pack(){return new byte[]{1,2,(byte)colour,(byte)flags,(byte)(levelBits>>>24),(byte)(levelBits>>>16),(byte)(levelBits>>>8),(byte)levelBits};}
    }
    private static final class SpiderSnapshot extends Snapshot {
        final byte variant;
        SpiderSnapshot(int variant){this.variant=(byte)variant;}
        @Override public boolean same(Snapshot other){return other instanceof SpiderSnapshot o&&variant==o.variant;}
        @Override byte[] pack(){return new byte[]{1,3,variant};}
    }
    private static final Snapshot SPIDER_NORMAL=new SpiderSnapshot(0),SPIDER_DIRT=new SpiderSnapshot(1);
    private static final class WhirlySnapshot extends Snapshot {
        final boolean smoke;
        WhirlySnapshot(boolean smoke){this.smoke=smoke;}
        @Override public boolean same(Snapshot other){return other instanceof WhirlySnapshot w&&smoke==w.smoke;}
        @Override byte[] pack(){return new byte[]{1,4,(byte)(smoke?1:0)};}
    }
    private static final Snapshot WHIRLY_EXPLODE=new WhirlySnapshot(false),WHIRLY_SMOKE=new WhirlySnapshot(true);


    private static final class SnapshotSlot {
        volatile Snapshot current;
        SnapshotSlot(Snapshot state){current=state;}
    }
    private interface Schema {
        byte id();
        Snapshot capture(Entity e,boolean initialize,Snapshot prior) throws ReflectiveOperationException,IOException;
        void apply(Entity e,DataInputStream in,boolean spawn) throws ReflectiveOperationException,IOException;
    }
    private static final ClassValue<Schema> SCHEMAS=new ClassValue<>() {
        @Override protected Schema computeValue(Class<?> c) {
            if (!(c.getClassLoader() instanceof LegacyClassLoader)) return null;
            String hash=switch(c.getName()){case "EntityHorse"->HORSE_SHA;case "EntityKittyBed"->BED_SHA;case "EntityNetherSpider"->SPIDER_SHA;case "Whirly"->WHIRLY_SHA;case "EntityCloudParachute"->CLOUD_SHA;case "EntityFlyingCow"->COW_SHA;case "EntityPhyg"->PHYG_SHA;case "EntityMoa"->MOA_SHA;default->null;};
            if(hash==null)return null;
            try {
                var owner=BridgeRuntime.ownerOfClass(c.getName());
                boolean spider=c.getName().equals("EntityNetherSpider"),whirly=c.getName().equals("Whirly"),cloud=c.getName().equals("EntityCloudParachute"),saddle=c.getName().equals("EntityFlyingCow")||c.getName().equals("EntityPhyg"),moa=c.getName().equals("EntityMoa");
                if(owner==null||!((whirly||cloud||saddle||moa)?AETHER_SHA:spider?NETHER_SHA:MO_SHA).equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()))||(!whirly&&!cloud&&!saddle&&!moa&&!(spider?"nether":"mocreatures").equals(owner.id)))return null;
                try(var z=LegacyArchiveLayout.open(owner.jar)){
                    var entry=z.getEntry(owner.classRoot+c.getName()+".class");
                    if(entry==null)return null;
                    try(var in=z.getInputStream(entry)){
                        if(!hash.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()))))return null;
                    }
                }
                return moa?new Moa(c):saddle?new Saddle(c):cloud?new Cloud(c):whirly?new Whirly():spider?new Spider():c.getName().equals("EntityHorse")?new Horse(c):new Bed(c);
            }catch(ReflectiveOperationException|IOException|java.security.NoSuchAlgorithmException|RuntimeException|LinkageError bad){return null;}
        }
    };
    public static boolean supported(Entity e){return e!=null&&SCHEMAS.get(e.getClass())!=null;}
    public static Snapshot capture(Entity e,boolean initialize){
        if(e==null)return null;Schema s=SCHEMAS.get(e.getClass());if(s==null)return null;

        LegacyEntityState owner=s instanceof Spider?null:e instanceof LegacyEntityState state?state:null;
        SnapshotSlot slot=owner==null?null:(SnapshotSlot)owner.lb$legacyAttachment(SnapshotSlot.class);
        Snapshot prior=slot==null?null:slot.current;
        Snapshot current;
        try{current=s.capture(e,initialize,prior);}catch(ReflectiveOperationException|IOException|RuntimeException bad){current=null;}
        if(current!=prior&&owner!=null){


            if(slot!=null)slot.current=current;
            else owner.lb$setLegacyAttachment(SnapshotSlot.class,new SnapshotSlot(current));
        }
        return current;
    }
    public static CompoundTag spawnTag(Entity e){
        Snapshot state=capture(e,true);if(state==null)return null;
        CompoundTag tag=new CompoundTag();tag.putByteArray(TAG,state.payload().clone());return tag;
    }
    public static void applySpawn(Entity e,CompoundTag tag){
        if(tag!=null&&tag.containsKey(TAG))try{apply(e,tag.getByteArray(TAG),true);}catch(RuntimeException malformed){}
    }


    public static PacketCustomPayload updatePacket(int id,Snapshot state){
        if(state==null)return null;
        byte[] data=state.payload();if(data.length>LIMIT)return null;
        byte[] bytes=new byte[4+data.length];
        bytes[0]=(byte)(id>>>24);bytes[1]=(byte)(id>>>16);bytes[2]=(byte)(id>>>8);bytes[3]=(byte)id;
        System.arraycopy(data,0,bytes,4,data.length);
        return new PacketCustomPayload(CHANNEL,bytes);
    }
    public static boolean applyUpdate(Entity e,byte[] packet){
        if(e==null||e.world==null||!e.world.isClientSide||packet==null||packet.length<6||packet.length>4+LIMIT)return false;
        if(java.nio.ByteBuffer.wrap(packet).getInt()!=e.id)return false;
        return apply(e,Arrays.copyOfRange(packet,4,packet.length),false);
    }
    private static boolean apply(Entity e,byte[] bytes,boolean spawn){
        if(e==null||e.world==null||!e.world.isClientSide||bytes==null||bytes.length<2||bytes.length>LIMIT)return false;
        Schema s=SCHEMAS.get(e.getClass());if(s==null)return false;
        try(var in=new DataInputStream(new ByteArrayInputStream(bytes))){
            if(in.readUnsignedByte()!=1||in.readUnsignedByte()!=s.id())return false;
            s.apply(e,in,spawn);return true;
        }catch(ReflectiveOperationException|IOException|RuntimeException bad){return false;}
    }
    private static Field field(Class<?> c,String name,Class<?> type)throws NoSuchFieldException{
        Field f=c.getDeclaredField(name);
        if(f.getType()!=type||java.lang.reflect.Modifier.isStatic(f.getModifiers())||java.lang.reflect.Modifier.isFinal(f.getModifiers()))throw new NoSuchFieldException(name);
        f.setAccessible(true);return f;
    }
    private static String boundedName(String s){
        if(s==null)return "";


        int end=Math.min(s.length(),96);
        if(end<s.length()&&end>0&&Character.isHighSurrogate(s.charAt(end-1)))end--;
        return s.substring(0,end);
    }
    private static boolean bit(int flags,int i){return (flags&(1<<i))!=0;}
    private static int flag(boolean b,int i){return b?1<<i:0;}
    private static void end(DataInputStream in)throws IOException{if(in.available()!=0)throw new IOException("trailing state");}
    private static final class Horse implements Schema {
        final Field type,chosen,rideable,adult,age,chest,animated,display,name,maxHealth;
        final Method choose,setType;
        Horse(Class<?> c)throws ReflectiveOperationException{
            type=field(c,"typeint",int.class);chosen=field(c,"typechosen",boolean.class);rideable=field(c,"rideable",boolean.class);
            adult=field(c,"adult",boolean.class);age=field(c,"b",float.class);chest=field(c,"chestedhorse",boolean.class);
            animated=field(c,"horseboolean",boolean.class);display=field(c,"displayname",boolean.class);name=field(c,"name",String.class);maxHealth=field(c,"maxhealth",int.class);
            choose=c.getMethod("chooseType");setType=c.getMethod("setType",int.class);
        }
        public byte id(){return 1;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior)throws ReflectiveOperationException,IOException{


            if(initialize&&!chosen.getBoolean(e)&&!e.world.isClientSide)choose.invoke(e);
            int t=type.getInt(e), cap=maxHealth.getInt(e);float a=age.getFloat(e);
            if(t<1||t>8||cap<1||cap>512||!Float.isFinite(a)||a<0||a>4)return null;
            boolean visible=display.getBoolean(e);
            int flags=flag(rideable.getBoolean(e),0)|flag(adult.getBoolean(e),1)|flag(chest.getBoolean(e),2)|flag(animated.getBoolean(e),3)|flag(visible,4);
            String visibleName=visible?boundedName((String)name.get(e)):"";
            int aBits=Float.floatToIntBits(a);
            if(prior instanceof HorseSnapshot p&&p.matches(t,flags,aBits,cap,visibleName))return p;
            return new HorseSnapshot(t,flags,aBits,cap,visibleName);
        }
        public void apply(Entity e,DataInputStream in,boolean spawn)throws ReflectiveOperationException,IOException{
            int t=in.readUnsignedByte(),flags=in.readUnsignedByte();float a=in.readFloat();int cap=in.readUnsignedShort();String n=in.readUTF();end(in);

            if(t<1||t>8||(flags&~31)!=0||!Float.isFinite(a)||a<0||a>4||cap<1||cap>512||n.length()>96||(!bit(flags,4)&&!n.isEmpty()))throw new IOException("invalid horse state");
            Mob mob=(Mob)e;int old=mob.getHealth();
            if(!chosen.getBoolean(e)||type.getInt(e)!=t)setType.invoke(e,t);
            if(!spawn)mob.setHealthRaw(Math.min(old,cap));
            maxHealth.setInt(e,cap);rideable.setBoolean(e,bit(flags,0));adult.setBoolean(e,bit(flags,1));
            age.setFloat(e,a);chest.setBoolean(e,bit(flags,2));animated.setBoolean(e,bit(flags,3));
            display.setBoolean(e,bit(flags,4));name.set(e,bit(flags,4)?n:"");
        }
    }
    private static final class Bed implements Schema {
        final Field colour,food,milk,picked,level;
        Bed(Class<?> c)throws ReflectiveOperationException{colour=field(c,"sheetcolour",int.class);food=field(c,"hasFood",boolean.class);milk=field(c,"hasMilk",boolean.class);picked=field(c,"pickedUp",boolean.class);level=field(c,"milklevel",float.class);}
        public byte id(){return 2;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior)throws IllegalAccessException,IOException{
            int c=colour.getInt(e);float l=level.getFloat(e);if(c<0||c>15||!Float.isFinite(l)||l<0||l>2.01f)return null;
            int flags=flag(food.getBoolean(e),0)|flag(milk.getBoolean(e),1)|flag(picked.getBoolean(e),2);
            int lBits=Float.floatToIntBits(l);
            if(prior instanceof BedSnapshot p&&p.matches(c,flags,lBits))return p;
            return new BedSnapshot(c,flags,lBits);
        }
        public void apply(Entity e,DataInputStream in,boolean spawn)throws IllegalAccessException,IOException{
            int c=in.readUnsignedByte(),flags=in.readUnsignedByte();float l=in.readFloat();end(in);
            if(c>15||(flags&~7)!=0||!Float.isFinite(l)||l<0||l>2.01f)throw new IOException("invalid bed state");
            colour.setInt(e,c);food.setBoolean(e,bit(flags,0));milk.setBoolean(e,bit(flags,1));picked.setBoolean(e,bit(flags,2));level.setFloat(e,l);
        }
    }


    private static final class Spider implements Schema {
        public byte id(){return 3;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior){
            String texture=NetherCraftRemap.selectTexture("",(Mob)e);
            int variant=texture.equals("/mob/netherspider.png")?0:texture.equals("/mob/netherdirtspider.png")?1:-1;
            if(variant<0)return null;
            return variant==0?SPIDER_NORMAL:SPIDER_DIRT;
        }
        public void apply(Entity e,DataInputStream in,boolean spawn)throws IOException,IllegalAccessException{
            int variant=in.readUnsignedByte();end(in);if(variant>1)throw new IOException("invalid spider variant");
            Mob mob=(Mob)e;int cap=variant==0?40:35;
            NetherCraftRemap.setTexture(mob,variant==0?"/mob/netherspider.png":"/mob/netherdirtspider.png");
            NetherCraftRemap.setVisualCap(mob,cap);com.legacybridge.bridge.LegacyEntityBridge.setMoveSpeed(mob,variant==0?.8f:.7f);
        }
    }

    private static final class Whirly implements Schema {
        public byte id(){return 4;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior){return com.legacybridge.bridge.LegacyEntityBridge.legacyTarget((Mob)e)==null?WHIRLY_EXPLODE:WHIRLY_SMOKE;}
        public void apply(Entity e,DataInputStream in,boolean spawn)throws IOException{
            int mode=in.readUnsignedByte();end(in);if(mode>1)throw new IOException("invalid Whirly particle mode");
            LegacyAetherWhirlyRemoteVisuals.mode(e,mode==1);
        }
    }

    private static final class SaddleSnapshot extends Snapshot {
        final boolean saddled;
        SaddleSnapshot(boolean saddled){this.saddled=saddled;}
        public boolean same(Snapshot other){return other instanceof SaddleSnapshot s&&saddled==s.saddled;}
        byte[] pack(){return new byte[]{1,6,(byte)(saddled?1:0)};}
    }
    private static final Snapshot UNSADDLED=new SaddleSnapshot(false),SADDLED=new SaddleSnapshot(true);
    private static final class Saddle implements Schema {
        final Field saddle;final String textureBase;
        Saddle(Class<?> type)throws ReflectiveOperationException{saddle=field(type,"getSaddled",boolean.class);textureBase=type.getName().equals("EntityFlyingCow")?"/aether/mobs/Mob_FlyingCow":"/aether/mobs/Mob_FlyingPig";}
        public byte id(){return 6;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior)throws ReflectiveOperationException{return saddle.getBoolean(e)?SADDLED:UNSADDLED;}
        public void apply(Entity e,DataInputStream in,boolean spawn)throws ReflectiveOperationException,IOException{
            int v=in.readUnsignedByte();end(in);if(v>1)throw new IOException("invalid source saddle");saddle.setBoolean(e,v==1);

            com.legacybridge.bridge.LegacyEntityBridge.legacyMobTexture((Mob)e,textureBase+(v==1?"Saddle.png":"Base.png"));
        }
    }



    private static final class MoaSnapshot extends Snapshot {
        final int colour,flags,jumps;
        MoaSnapshot(int colour,int flags,int jumps){this.colour=colour;this.flags=flags;this.jumps=jumps;}
        public boolean same(Snapshot other){return other instanceof MoaSnapshot m&&m.colour==colour&&m.flags==flags&&m.jumps==jumps;}
        byte[] pack(){return new byte[]{1,7,(byte)colour,(byte)flags,(byte)jumps};}
    }
    private static final class Moa implements Schema {
        final Field colour,id,baby,grown,saddle,remaining,maxJumps;
        final Method lookup,originalTexture;
        Moa(Class<?> type)throws ReflectiveOperationException{
            Class<?> sourceColour=Class.forName("MoaColour",false,type.getClassLoader());
            colour=field(type,"colour",sourceColour);id=field(sourceColour,"ID",int.class);
            baby=field(type,"baby",boolean.class);grown=field(type,"grown",boolean.class);saddle=field(type,"saddled",boolean.class);remaining=field(type,"jrem",int.class);maxJumps=field(sourceColour,"jumps",int.class);
            lookup=sourceColour.getMethod("getColour",int.class);originalTexture=sourceColour.getMethod("getTexture",boolean.class);
        }
        public byte id(){return 7;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior)throws ReflectiveOperationException{
            Object variant=colour.get(e);if(variant==null)return null;int c=id.getInt(variant);if(c<0||c>2)return null;
            int flags=(baby.getBoolean(e)?1:0)|(grown.getBoolean(e)?2:0)|(saddle.getBoolean(e)?4:0);
            int maximum=maxJumps.getInt(variant);if(maximum<0||maximum>8)return null;
            int jumps=Math.max(0,Math.min(maximum,remaining.getInt(e)));
            if(prior instanceof MoaSnapshot m&&m.colour==c&&m.flags==flags&&m.jumps==jumps)return prior;
            return new MoaSnapshot(c,flags,jumps);
        }
        public void apply(Entity e,DataInputStream in,boolean spawn)throws ReflectiveOperationException,IOException{
            int c=in.readUnsignedByte(),flags=in.readUnsignedByte();int jumps=in.available()==0?-1:in.readUnsignedByte();end(in);if(c>2||flags>7)throw new IOException("invalid original Moa state");
            Object variant=lookup.invoke(null,c);if(variant==null||id.getInt(variant)!=c)throw new IOException("absent original Moa colour");
            if(jumps>maxJumps.getInt(variant)||jumps>8)throw new IOException("invalid source jump budget");
            boolean saddled=(flags&4)!=0;
            String texture=(String)originalTexture.invoke(variant,saddled);
            String expected="/aether/mobs/"+(c==0?"Blue":c==1?"Black":"White")+(saddled?"MoaSaddle.png":"Moa.png");
            if(!expected.equals(texture))throw new IOException("unverified source Moa texture");
            colour.set(e,variant);baby.setBoolean(e,(flags&1)!=0);grown.setBoolean(e,(flags&2)!=0);saddle.setBoolean(e,saddled);if(jumps>=0)remaining.setInt(e,jumps);
            com.legacybridge.bridge.LegacyEntityBridge.legacyMobTexture((Mob)e,texture);
        }
    }

    private static final class CloudSnapshot extends Snapshot {
        final int owner;final boolean gold;
        CloudSnapshot(int owner,boolean gold){this.owner=owner;this.gold=gold;}
        @Override public boolean same(Snapshot other){return other instanceof CloudSnapshot s&&owner==s.owner&&gold==s.gold;}
        @Override byte[] pack(){return new byte[]{1,5,(byte)(owner>>>24),(byte)(owner>>>16),(byte)(owner>>>8),(byte)owner,(byte)(gold?1:0)};}
    }
    private static final class Cloud implements Schema {
        final Field owner,gold;
        Cloud(Class<?> c)throws ReflectiveOperationException{owner=c.getDeclaredField("entityUsing");owner.setAccessible(true);gold=field(c,"gold",boolean.class);}
        public byte id(){return 5;}
        public Snapshot capture(Entity e,boolean initialize,Snapshot prior)throws ReflectiveOperationException{
            Object a=owner.get(e);if(!(a instanceof Entity target)||target.world!=e.world||target.isRemoved()||target.id<0)return null;
            boolean g=gold.getBoolean(e);if(prior instanceof CloudSnapshot s&&s.owner==target.id&&s.gold==g)return prior;
            return new CloudSnapshot(target.id,g);
        }
        public void apply(Entity e,DataInputStream in,boolean spawn)throws IOException{
            int id=in.readInt(),gold=in.readUnsignedByte();end(in);if(id<0||gold>1)throw new IOException("invalid cloud owner");
            LegacyAetherCloudRemoteVisuals.state(e,id,gold==1);
        }
    }

}
