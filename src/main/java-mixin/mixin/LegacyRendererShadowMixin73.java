package com.legacybridge.mixin;
import com.legacybridge.client.LegacyRendererShadowAccess73;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.core.entity.Entity;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.legacybridge.client.LegacyDirectRenderer73;
import org.spongepowered.asm.mixin.*;
@Mixin(value=EntityRenderer.class,remap=false)
public abstract class LegacyRendererShadowMixin73 implements LegacyRendererShadowAccess73 {
    @Shadow @Final @Mutable private float shadowSize;
    @Shadow protected EntityRendererDispatcher renderDispatcher;
    @Shadow protected Class<? extends Entity> appliedClass;
    @Override public void legacybridge$setDispatcher73(EntityRendererDispatcher dispatcher){
        this.renderDispatcher=dispatcher;
        if(appliedClass==null)try{
            for(Class<?> c=getClass();c!=null&&c!=EntityRenderer.class;c=c.getSuperclass()){
                Type type=c.getGenericSuperclass();
                if(type instanceof ParameterizedType p&&p.getRawType()==EntityRenderer.class
                    &&p.getActualTypeArguments()[0] instanceof Class<?> entity&&Entity.class.isAssignableFrom(entity)){
                    appliedClass=entity.asSubclass(Entity.class);break;
                }
            }
        }catch(LinkageError|TypeNotPresentException ignored){}
    }
    @Inject(method="bindTexture",at=@At("TAIL"))
    private void legacybridge$trackDirectTexture(String path,CallbackInfo ci){
        if((Object)this instanceof LegacyDirectRenderer73&&renderDispatcher!=null)
            com.legacybridge.gl.LegacyGL11.noteExternalTexture(renderDispatcher.textureManager.loadTexture(path));
    }
    @Override public float legacybridge$getShadowSize73(){return shadowSize;}
    @Override public void legacybridge$setShadowSize73(float value){shadowSize=value;}
}
