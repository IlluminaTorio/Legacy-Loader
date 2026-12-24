package net.minecraft.src;

import com.legacybridge.LegacyIdMap;

import java.util.Random;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.pos.TilePos;

public class WorldGenMinable extends WorldGenerator {
        private final int legacyId;
        private final int count;

                                                                      
        private static final java.util.concurrent.atomic.AtomicLong DIAG_CALLS =
                        new java.util.concurrent.atomic.AtomicLong();
        private static final java.util.concurrent.atomic.AtomicLong DIAG_PLACED =
                        new java.util.concurrent.atomic.AtomicLong();
        private static final java.util.concurrent.atomic.AtomicLong DIAG_STONEHITS =
                        new java.util.concurrent.atomic.AtomicLong();
        private static final java.util.concurrent.atomic.AtomicLong DIAG_TRIES =
                        new java.util.concurrent.atomic.AtomicLong();
        private static final java.util.concurrent.atomic.AtomicLong DIAG_READFAIL =
                        new java.util.concurrent.atomic.AtomicLong();
        private static volatile boolean DIAG_FIRST_LOGGED = false;
                                                                              
                                                                                
                                                                          
        private static final java.util.List<int[]> DIAG_SPOTS =
                        java.util.Collections.synchronizedList(new java.util.ArrayList<int[]>());

                                                                           
                                                                         
                                                                              
                                                                      
                                           
        public static final java.util.Map<Long, java.util.List<int[]>> CHUNK_SPOTS =
                        new java.util.concurrent.ConcurrentHashMap<Long, java.util.List<int[]>>();
                                                                                 
        public static final java.util.Set<String> WORLD_SEEN =
                        java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
                                                                                      
        public static final java.util.List<int[]> CALL_SITES =
                        java.util.Collections.synchronizedList(new java.util.ArrayList<int[]>());

        private static final float[] SINE=new float[65536];
        static {for(int i=0;i<SINE.length;i++)SINE[i]=(float)Math.sin(i*Math.PI*2/65536.0);}
        private static float sin(float v){return SINE[(int)(v*10430.378f)&65535];}
        private static float cos(float v){return SINE[(int)(v*10430.378f+16384f)&65535];}
        public WorldGenMinable(int id, int count) {
                this.legacyId = id;
                this.count = count;
        }

        public WorldGenMinable(int id, int count, Material material) {
                this(id, count);
        }

        public boolean generate(net.minecraft.core.world.World world, Random random, int x, int y, int z) {
                int btaId = com.legacybridge.LegacyWorldGen.resolveOreBlockId(legacyId);
                if (!DIAG_FIRST_LOGGED) {
                        DIAG_FIRST_LOGGED = true;
                        com.legacybridge.Logger.info("[worldgen] first WorldGenMinable call: legacyId=" + legacyId
                                        + " -> btaId=" + btaId + " count=" + count + " at " + x + "/" + y + "/" + z
                                        + " world=" + (world == null ? "null" : world.getClass().getName()));
                }
                WORLD_SEEN.add(world.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(world)));
                if (CALL_SITES.size() < 64) {
                        CALL_SITES.add(new int[]{x, y, z, legacyId});
                }
                Block<?> target=Blocks.getBlock(btaId);
                if(target==null||count<=0)return false;
                int placed=0,tries=0;
                long call=DIAG_CALLS.incrementAndGet();
                                                                            
                                                                          
                                                                           
                                                                              
                float angle=random.nextFloat()*(float)Math.PI;
                double x0=(float)(x+8)+sin(angle)*count/8f,x1=(float)(x+8)-sin(angle)*count/8f;
                double z0=(float)(z+8)+cos(angle)*count/8f,z1=(float)(z+8)-cos(angle)*count/8f;
                double y0=y+random.nextInt(3)+2,y1=y+random.nextInt(3)+2;
                for(int i=0;i<=count;i++){
                    double t=(double)i/count,cx=x0+(x1-x0)*t,cy=y0+(y1-y0)*t,cz=z0+(z1-z0)*t;
                    double radius=((double)(sin((float)i*(float)Math.PI/(float)count)+1f)*random.nextDouble()*count/16.0+1.0)/2.0;
                    for(int px=(int)Math.floor(cx-radius);px<=(int)Math.floor(cx+radius);px++){
                        double dx=(px+.5-cx)/radius;if(dx*dx>=1)continue;
                        for(int py=Math.max(0,(int)Math.floor(cy-radius));py<=Math.min(127,(int)Math.floor(cy+radius));py++){
                            double dy=(py+.5-cy)/radius;if(dx*dx+dy*dy>=1)continue;
                            for(int pz=(int)Math.floor(cz-radius);pz<=(int)Math.floor(cz+radius);pz++){
                                double dz=(pz+.5-cz)/radius;if(dx*dx+dy*dy+dz*dz>=1)continue;
                                tries++;
                                TilePos pos=new TilePos(px,py,pz);Block<?> cur=world.getBlockType(pos);
                                if(cur!=Blocks.STONE&&cur!=Blocks.BASALT&&cur!=Blocks.LIMESTONE&&cur!=Blocks.GRANITE&&cur!=Blocks.MARBLE
                                                &&!(cur==Blocks.PERMAFROST&&com.legacybridge.LegacyOreHostCompat.tagged(target)))continue;
                                DIAG_STONEHITS.incrementAndGet();
                                int hostMeta=com.legacybridge.LegacyOreHostCompat.metadata(target,cur);
                                boolean ok=hostMeta==0?world.setBlockType(pos,target):world.setBlockTypeData(pos,target,hostMeta);Block<?> back=world.getBlockType(pos);
                                if(!ok||back!=target){DIAG_READFAIL.incrementAndGet();continue;}
                                placed++;
                                synchronized(DIAG_SPOTS){if(DIAG_SPOTS.size()>=256)DIAG_SPOTS.remove(0);DIAG_SPOTS.add(new int[]{px,py,pz,btaId});}
                                long ck=((long)(px>>4)<<32)|((pz>>4)&0xffffffffL);
                                java.util.List<int[]> lst=CHUNK_SPOTS.computeIfAbsent(ck,k->new java.util.ArrayList<>());
                                synchronized(lst){if(lst.size()<4096)lst.add(new int[]{px,py,pz,btaId});}
                            }
                        }
                    }
                }
                                                                          
                                                                               
                                                                           
                                                                        
                if(count==1&&placed==0&&com.legacybridge.LegacyToolsNStuffCompat.singleEmerald(target)){
                        int px=(int)Math.floor(x0),py=(int)Math.floor(y0),pz=(int)Math.floor(z0);
                        if(py>=0&&py<=127){
                                tries++;TilePos pos=new TilePos(px,py,pz);Block<?> cur=world.getBlockType(pos);
                                if(cur==Blocks.STONE||cur==Blocks.BASALT||cur==Blocks.LIMESTONE||cur==Blocks.GRANITE||cur==Blocks.MARBLE||cur==Blocks.PERMAFROST&&com.legacybridge.LegacyOreHostCompat.tagged(target)){
                                        DIAG_STONEHITS.incrementAndGet();
                                        int meta=com.legacybridge.LegacyOreHostCompat.metadata(target,cur);
                                        boolean ok=meta==0?world.setBlockType(pos,target):world.setBlockTypeData(pos,target,meta);
                                        if(ok&&world.getBlockType(pos)==target){placed++;synchronized(DIAG_SPOTS){if(DIAG_SPOTS.size()>=256)DIAG_SPOTS.remove(0);DIAG_SPOTS.add(new int[]{px,py,pz,btaId});}
                                                long ck=((long)(px>>4)<<32)|((pz>>4)&0xffffffffL);var lst=CHUNK_SPOTS.computeIfAbsent(ck,k->new java.util.ArrayList<>());synchronized(lst){if(lst.size()<4096)lst.add(new int[]{px,py,pz,btaId});}
                                        }else DIAG_READFAIL.incrementAndGet();
                                }
                        }
                }
                DIAG_TRIES.addAndGet(tries);
                DIAG_PLACED.addAndGet(placed);
                if (call % 256 == 0) {
                        com.legacybridge.Logger.info("[worldgen] WorldGenMinable stats: calls=" + call
                                        + " placed=" + DIAG_PLACED.get() + " stoneHits=" + DIAG_STONEHITS.get()
                                        + " readFails=" + DIAG_READFAIL.get()
                                        + " tried=" + DIAG_TRIES.get() + " lastLegacy=" + legacyId
                                        + " lastBta=" + btaId);
                }
                return true;
        }
}
