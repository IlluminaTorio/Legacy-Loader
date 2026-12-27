package com.legacybridge.bridge;
import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.core.entity.IArmorWearing;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.collection.NamespaceID;
public final class Legacy73ArmorSkin {
    private Legacy73ArmorSkin(){}
    public record Skin(String texture,int argb){}
    private record Api(Method query,Method texture,Method color){}
    private static final ClassValue<Optional<Api>> APIS=new ClassValue<>(){
        @Override protected Optional<Api> computeValue(Class<?> type){
            try{
                for(Class<?> c=type;c!=null;c=c.getSuperclass())for(Class<?> iface:c.getInterfaces()){
                    Method q;
                    try{q=iface.getMethod("getArmorTextures",ItemStack.class);}catch(NoSuchMethodException absent){continue;}
                    Class<?> result=q.getReturnType();
                    if(!result.isArray())continue;
                    Class<?> entry=result.getComponentType();
                    Method t=entry.getMethod("getArmorTexture"),v=entry.getMethod("getColor");
                    if(t.getReturnType()!=NamespaceID.class||v.getReturnType()!=int.class)continue;
                    return Optional.of(new Api(q,t,v));
                }
            }catch(ReflectiveOperationException|LinkageError|SecurityException ex){}
            return Optional.empty();
        }
    };
    public static Skin resolve(Mob mob,int layer){
        if(!(mob instanceof Player)||layer<1||layer>4||!(mob instanceof IArmorWearing wearing))return null;
        ItemStack stack=wearing.getItemInArmorSlot(HumanArmorShape.values()[layer-1]);
        if(stack==null||stack.getItem()==null)return null;
        Api api=APIS.get(stack.getItem().getClass()).orElse(null);if(api==null)return null;
        try{
            Object[] skins=(Object[])api.query.invoke(stack.getItem(),stack);
            if(skins==null||skins.length!=1||skins[0]==null)return null;
            NamespaceID id=(NamespaceID)api.texture.invoke(skins[0]);
            if(id==null||!id.namespace().matches("[a-z0-9_.-]+")||!id.value().matches("[a-z0-9_./-]+")||id.value().contains(".."))return null;
            String path="assets/"+id.namespace()+"/textures/armor/"+id.value()+"_"+(layer==3?2:1)+".png";
            if(stack.getItem().getClass().getClassLoader().getResource(path)==null)return null;
            return new Skin("/"+path,(Integer)api.color.invoke(skins[0]));
        }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return null;}
    }
}
