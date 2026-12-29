package com.legacybridge.bridge;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.BridgeRuntime;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import java.lang.invoke.*;
import java.util.*;
import java.util.function.BiFunction;

public final class LegacyScopedPresentationText {
    private LegacyScopedPresentationText(){}
    private static final ClassValue<Boolean> VERIFIED_TOOLTIP=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> declaring){
            var owner=BridgeRuntime.ownerOfClass(declaring.getName());
            return owner!=null&&"babric".equals(owner.kind)&&declaring.getClassLoader()==owner.classLoader&&
                LegacyScopedPresentationTransform.verifiedTooltipOwner(declaring.getName(),owner.jar);
        }
    };
    private static boolean client(){return FabricLoader.getInstance().getEnvironmentType()==EnvType.CLIENT;}
    static String renderLiteral(String source,String key,BiFunction<String,String,String> lookup){
        return source==null||key==null||key.isEmpty()?source:lookup.apply(key,source);
    }
    public static String literal(String source,String key){
        return client()?renderLiteral(source,key,LegacyContentRegistry::localizedExternalKey):source;
    }
    static String renderConcat(String source,String recipe,String mapping,BiFunction<String,String,String> lookup){
        if(source==null||recipe==null||mapping==null||source.length()>8192)return source;
        String[] parts=recipe.split("\u0001",-1),keys=mapping.split("\u0000",-1);
        if(parts.length!=keys.length||parts.length<2||parts.length>10)return source;


        if(!source.startsWith(parts[0])||!source.endsWith(parts[parts.length-1]))return source;
        int pos=parts[0].length();StringBuilder out=new StringBuilder(renderLiteral(parts[0],keys[0],lookup));
        for(int i=1;i<parts.length;i++){
            int next;
            if(i==parts.length-1)next=source.length()-parts[i].length();
            else {if(parts[i].isEmpty()&&keys[i].isEmpty())continue;if(parts[i].isEmpty())return source;next=source.indexOf(parts[i],pos);if(next>=0&&source.indexOf(parts[i],next+parts[i].length())>=0)return source;}
            if(next<pos)return source;
            out.append(source,pos,next).append(renderLiteral(parts[i],keys[i],lookup));pos=next+parts[i].length();
        }
        return pos==source.length()?out.toString():source;
    }
    public static String concat(String source,String recipe,String mapping){
        return client()?renderConcat(source,recipe,mapping,LegacyContentRegistry::localizedExternalKey):source;
    }
    public static String[] tooltip(String[] original,String owner){
        return client()?ScopedPresentationText.tooltip(owner,original,LegacyContentRegistry::localizedExternalKey):original;
    }
    public static void bnbClientSend(Object player,String source){
        if(!client()||source==null||!(player instanceof net.minecraft.core.entity.player.Player p))return;


        p.sendMessage(source.length()>8192?source:renderBnb(source,LegacyContentRegistry::localizedExternalKey));
    }
    static String renderBnb(String source,BiFunction<String,String,String> lookup){
        String[] lines=source.split("\n",-1);
        for(int i=0;i<lines.length;i++){
            String line=lines[i];var match=ScopedPresentationText.bnb(line);
            if(match!=null){lines[i]=match.render(lookup);continue;}
            for(String cmd:new String[]{"biome <biome_name>","weather <weather_type> §8[length]§r","help"}){
                String prefix="  /bnb "+cmd+": ";
                String desc=cmd.startsWith("biome")?"find the closest biome location":"shows list of available commands";
                if(line.equals(prefix+desc))lines[i]=prefix+lookup.apply("legacybridge.hardcoded.bnb."+(cmd.startsWith("biome")?"biome_desc":"help_desc"),desc);
            }
        }
        return String.join("\n",lines);
    }


    public static List<String> ordinaryTooltip(net.minecraft.core.item.ItemStack stack,String text){
        if(!client()||stack==null||text==null||text.isEmpty())return List.of();
        var physical=stack.getItem();if(physical==null||net.minecraft.core.item.Item.getItem(physical.id)!=physical)return List.of();
        try{
            for(var p:LegacyContentRegistry.items()){
                if(!p.registered||!p.stationNamed||p.btaItem!=physical||p.shimItem==null)continue;
                Object source=p.shimItem;Class<?> cls=source.getClass();
                var owner=BridgeRuntime.ownerOfClass(cls.getName());
                if(owner==null||!p.modId.equals(owner.id)||!"babric".equals(owner.kind)||owner.classLoader!=cls.getClassLoader())return List.of();
                var m=cls.getMethod("getTooltip",net.minecraft.src.ItemStack.class,String.class);
                if(m.getReturnType()!=String[].class||java.lang.reflect.Modifier.isStatic(m.getModifiers()))return List.of();
                Class<?> declaring=m.getDeclaringClass();
                if(BridgeRuntime.ownerOfClass(declaring.getName())!=owner||declaring.getClassLoader()!=owner.classLoader||
                    !VERIFIED_TOOLTIP.get(declaring))return List.of();
                var view=net.minecraft.src.ItemStack.of(stack.copy());if(view==null||view.getItem()!=source)return List.of();
                var fn=MethodHandles.publicLookup().findVirtual(cls,"getTooltip",MethodType.methodType(String[].class,net.minecraft.src.ItemStack.class,String.class));
                String[] lines=(String[])fn.invoke(source,view,text);
                if(lines==null||lines.length<2||lines.length>32||!text.equals(lines[0]))return List.of();
                List<String> result=new ArrayList<>();for(String line:lines){if(line==null||line.length()>1024)return List.of();result.add(line);}
                return List.copyOf(result);
            }
        }catch(Throwable failure){return List.of();}
        return List.of();
    }
}
