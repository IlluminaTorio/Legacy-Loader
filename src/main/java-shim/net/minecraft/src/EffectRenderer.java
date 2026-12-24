package net.minecraft.src;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import java.util.ArrayList;
import java.util.List;
                                                                               
                                                                               
public class EffectRenderer {
    protected World worldObj;
    private final List<?>[] fxLayers=new List<?>[]{new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()};
    private final RenderEngine renderer;
    private final java.util.Random rand=new java.util.Random();
    public EffectRenderer(World world,RenderEngine renderEngine){worldObj=world;renderer=renderEngine;}
    public void addEffect(EntityFX particle){if(particle!=null)com.legacybridge.client.LegacyModParticle.enqueue(particle);}
    public void addEffect(Entity entity){if(entity instanceof EntityFX p)addEffect(p);else if(entity!=null)com.legacybridge.client.LegacyModParticle.unsupported(entity);}
    public void renderParticles(Entity camera,float partialTick){}                                   
    public void renderLitParticles(Entity camera,float partialTick){}
    public void updateEffects(){}                            
    public void clearAllEffects(World world){worldObj=world;}
    public void clearEffects(World world){clearAllEffects(world);}
    public String getStatistics(){return com.legacybridge.client.LegacyModParticle.statistics();}
    public void addBlockDestroyEffects(int x,int y,int z,int id,int meta){com.legacybridge.client.LegacyModParticle.destroy(x,y,z);}
    public void addBlockHitEffects(int x,int y,int z,int side){com.legacybridge.client.LegacyModParticle.crack(x,y,z,side);}
}
