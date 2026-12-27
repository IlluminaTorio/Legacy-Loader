package com.legacybridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.Container;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;


public final class FutureLegacyMenus {
    private FutureLegacyMenus(){}
    private static final WeakHashMap<Player,WeakReference<Container>> selected=new WeakHashMap<>();
    public static synchronized void set(Player player,Object source){
        if(player==null)return;
        if(source instanceof Container c)selected.put(player,new WeakReference<>(c));
        else selected.remove(player);
    }
    public static synchronized Container current(Player player){
        var ref=selected.get(player);var c=ref==null?null:ref.get();
        return c!=null?c:com.legacybridge.bridge.LegacyNativeMenuViews.current(player);
    }
    public static synchronized void close(Player player,Container menu){
        var ref=selected.get(player);if(ref!=null&&ref.get()==menu)selected.remove(player);
    }
    private static synchronized Container selected(Player player){
        var ref=selected.get(player);return ref==null?null:ref.get();
    }
    public static net.minecraft.src.ItemStack click(net.minecraft.client.player.controller.PlayerController controller,
            int window,int slot,int button,boolean shift,Player player){
        if(player==null||player.world==null||com.legacybridge.bridge.LegacyEngineBridge.spIsRemote(player.world))return null;
        Container menu=selected(player);


        if(menu==null||menu.windowId!=window)return null;
        return menu.slotClick(slot,button,shift,player);
    }
    public static void closeInventory(net.minecraft.client.player.controller.PlayerController controller,int window,Player player){
        Container menu=selected(player);
        if(menu==null){if(controller!=null&&player!=null)controller.handleCloseInventory(window,player);return;}
        if(menu.windowId!=window)return;
        try{menu.lb$returnCursor(player);}finally{close(player,menu);}
    }
    public static void closeScreen(Player player,Object screen){
        Container menu=selected(player);if(menu==null||screen==null)return;
        var a=BridgeRuntime.ownerOfClass(menu.getClass().getName());var b=BridgeRuntime.ownerOfClass(screen.getClass().getName());
        if(a!=null&&a.future!=null&&a==b){
            try{menu.lb$returnCursor(player);}finally{close(player,menu);}
        }
    }



    static byte[] remap(byte[] mapped){
        var r=new org.objectweb.asm.ClassReader(mapped);var c=new org.objectweb.asm.tree.ClassNode();r.accept(c,0);
        boolean changed=false;String player="net/minecraft/core/entity/player/Player",menu="Lnet/minecraft/core/player/inventory/menu/MenuAbstract;";
        String legacy="Lnet/minecraft/src/Container;",target="com/legacybridge/FutureLegacyMenus";
        for(var m:c.methods)for(var i:m.instructions.toArray()){
            if(i instanceof org.objectweb.asm.tree.FieldInsnNode f&&f.owner.equals(player)&&f.name.equals("containerMenu")&&f.desc.equals(menu)){
                if(f.getOpcode()==org.objectweb.asm.Opcodes.PUTFIELD)
                    m.instructions.set(f,new org.objectweb.asm.tree.MethodInsnNode(org.objectweb.asm.Opcodes.INVOKESTATIC,target,"set","(L"+player+";Ljava/lang/Object;)V",false));
                else if(f.getOpcode()==org.objectweb.asm.Opcodes.GETFIELD)
                    m.instructions.set(f,new org.objectweb.asm.tree.MethodInsnNode(org.objectweb.asm.Opcodes.INVOKESTATIC,target,"current","(L"+player+";)"+legacy,false));
                else continue;
                changed=true;
            }else if(i instanceof org.objectweb.asm.tree.MethodInsnNode call&&call.owner.equals("com/legacybridge/bridge/LegacyNativeMenuViews")&&call.name.equals("current")&&call.desc.equals("(L"+player+";)"+legacy)){
                call.owner=target;changed=true;
            }else if(i instanceof org.objectweb.asm.tree.MethodInsnNode call){
                String ctrl="net/minecraft/client/player/controller/PlayerController";
                if(call.owner.equals("com/legacybridge/bridge/LegacyClientBridge")&&call.name.equals("handleMouseClick")&&call.desc.equals("(L"+ctrl+";IIIZL"+player+";)Lnet/minecraft/src/ItemStack;")){
                    call.owner=target;call.name="click";changed=true;
                }else if(call.owner.equals(ctrl)&&call.name.equals("handleCloseInventory")&&call.desc.equals("(IL"+player+";)V")){
                    call.owner=target;call.name="closeInventory";call.desc="(L"+ctrl+";IL"+player+";)V";call.setOpcode(org.objectweb.asm.Opcodes.INVOKESTATIC);changed=true;
                }
            }
        }
        if(!changed)return mapped;var writer=new org.objectweb.asm.ClassWriter(r,0);c.accept(writer);return writer.toByteArray();
    }
}
