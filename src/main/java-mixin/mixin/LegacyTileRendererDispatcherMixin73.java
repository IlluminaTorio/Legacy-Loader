package com.legacybridge.mixin;
import com.legacybridge.client.LegacyTileRendererAccess73;
import net.minecraft.client.render.TileEntityRenderDispatcher;
import net.minecraft.client.render.tileentity.TileEntityRenderer;
import net.minecraft.core.block.entity.TileEntity;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.legacybridge.client.LegacyDirectRenderer73;
import com.legacybridge.gl.LegacyGL11;
@Mixin(value=TileEntityRenderer.class,remap=false)
public abstract class LegacyTileRendererDispatcherMixin73 implements LegacyTileRendererAccess73 {
    @Shadow protected TileEntityRenderDispatcher renderDispatcher;
    @Shadow protected Class<? extends TileEntity> appliedClass;
    @Inject(method="bindTexture",at=@At("TAIL"))
    private void legacybridge$trackDirectTileTexture(String path,CallbackInfo ci){
        if((Object)this instanceof LegacyDirectRenderer73&&renderDispatcher!=null)
            LegacyGL11.noteExternalTexture(renderDispatcher.textureManager.loadTexture(path));
    }
    @Override public void legacybridge$setDispatcher73(TileEntityRenderDispatcher dispatcher){
        this.renderDispatcher=dispatcher;
        if(appliedClass==null)try{
            for(Class<?> c=getClass();c!=null&&c!=TileEntityRenderer.class;c=c.getSuperclass()){
                Type type=c.getGenericSuperclass();
                if(type instanceof ParameterizedType p&&p.getRawType()==TileEntityRenderer.class
                    &&p.getActualTypeArguments()[0] instanceof Class<?> tile&&TileEntity.class.isAssignableFrom(tile)){
                    appliedClass=tile.asSubclass(TileEntity.class);break;
                }
            }
        }catch(LinkageError|TypeNotPresentException ignored){}
    }
}
