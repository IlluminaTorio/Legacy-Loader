package com.legacybridge.bridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;

   
                                                                            
                                                    
  
                                                                
                                                                            
                                                                            
                                                                         
                                                                        
                                                                          
                                                                          
                                           
  
                     
                                                                     
                                                                          
                                                                           
                                                                  
                                                                           
                                                                          
                                                                           
                                                                
                                                                              
                                                                 
   
public final class LegacyInputBridge {

    private LegacyInputBridge() {
    }

                                              
    public static final class KeyReg {
        public final Object mod;
        public final net.minecraft.src.KeyBinding binding;
        public final boolean allowRepeat;
        public boolean lastDown;

        KeyReg(Object mod, net.minecraft.src.KeyBinding binding, boolean allowRepeat) {
            this.mod = mod;
            this.binding = binding;
            this.allowRepeat = allowRepeat;
        }
    }

    private static final List<KeyReg> keyRegs = new ArrayList<KeyReg>();
    private static Method lwjglIsKeyDown;
    private static boolean lwjglBroken;

                                                                            
    private static final String[][] KEY_MAP = {
                    {"keyBindForward", "KEY_FORWARD"},
                    {"keyBindLeft", "KEY_LEFT"},
                    {"keyBindBack", "KEY_BACK"},
                    {"keyBindRight", "KEY_RIGHT"},
                    {"keyBindJump", "KEY_JUMP"},
                    {"keyBindInventory", "KEY_INVENTORY"},
                    {"keyBindDrop", "KEY_DROP"},
                    {"keyBindChat", "KEY_CHAT"},
                    {"keyBindToggleFog", "KEY_TOGGLE_FOG"},
                    {"keyBindSneak", "KEY_SNEAK"},
    };

                                                                           
    private static Field[] shimFields;
    private static Object[] realKeys;
    private static Method realIsPressed;
    private static Method realIsPressEvent;
    private static boolean broken;
    private static boolean jumpSeenLogged;

                                             
    private static final Map<String, Boolean> logged = new HashMap<String, Boolean>();

                                                                     
    public static void tick() {
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return;
        pollCustomKeys();
        try {
            net.minecraft.src.GameSettings gs = MinecraftFieldBridge.gameSettings(null);
            if (gs == null) return;
            if (broken) return;
            if (shimFields == null && !resolve()) return;
            for (int i = 0; i < shimFields.length; i++) {
                Object shimKb = shimFields[i].get(gs);
                Object realKb = realKeys[i];
                if (shimKb == null || realKb == null) continue;
                boolean held = false;
                try {
                    held = ((Boolean) realIsPressed.invoke(realKb)).booleanValue();
                } catch (Throwable t) {
                    once("ispressed-fail", "[input] KeyBinding.isPressed failed: " + t);
                }
                                                                             
                if (realKb instanceof net.minecraft.client.option.KeyBinding nativeKey) {
                    var device=nativeKey.getInputDevice();
                    if (device==net.minecraft.client.input.InputDevice.keyboard) kbCode(shimKb,nativeKey.getKeyCode());
                    else if (device==net.minecraft.client.input.InputDevice.mouse) kbCode(shimKb,nativeKey.getKeyCode()-100);
                    else if (device==null) kbCode(shimKb,0);
                }
                boolean pressEvent = false;
                if (realIsPressEvent != null) {
                    try {
                        pressEvent = ((Boolean) realIsPressEvent.invoke(realKb)).booleanValue();
                    } catch (Throwable ignored) {
                    }
                }
                net.minecraft.src.KeyBinding kb = (net.minecraft.src.KeyBinding) shimKb;
                if ((held && !kb.pressed) || (pressEvent && !held)) kb.pressEvents++;
                kb.pressed = held;
                                                                               
                                                                           
                if (held && KEY_MAP[i][0].equals("keyBindJump") && !jumpSeenLogged) {
                        jumpSeenLogged = true;
                        Logger.info("[input] jump key seen by bridge (live sync active)");
                }
            }
        } catch (Throwable t) {
            once("tick-fail", "[input] keybind sync failed: " + t);
        }
    }

    private static void kbCode(Object shim,int code) { ((net.minecraft.src.KeyBinding)shim).keyCode=code; }

                                                                              
    private static boolean resolve() {
        try {
            Class<?> kbClass = Class.forName("net.minecraft.client.option.KeyBinding");
            realIsPressed = kbClass.getMethod("isPressed");
            try {
                realIsPressEvent = kbClass.getMethod("isPressEvent");
            } catch (NoSuchMethodException ignored) {
            }
            shimFields = new Field[KEY_MAP.length];
            realKeys = new Object[KEY_MAP.length];
            boolean any = false;
            for (int i = 0; i < KEY_MAP.length; i++) {
                Field shimF = net.minecraft.src.GameSettings.class.getField(KEY_MAP[i][0]);
                shimF.setAccessible(true);
                shimFields[i] = shimF;
                try {
                    Field realF;
                    try { realF = Class.forName("net.minecraft.client.option.GameSettings").getField(KEY_MAP[i][1]); }
                    catch (NoSuchFieldException oldLayout) { realF = kbClass.getField(KEY_MAP[i][1]); }
                    realF.setAccessible(true);
                    realKeys[i] = realF.get(null);
                    if (realKeys[i] != null) any = true;
                } catch (NoSuchFieldException e) {
                    once("missing-" + KEY_MAP[i][1],
                                    "[input] BTA has no " + KEY_MAP[i][1] + " static - "
                                                    + KEY_MAP[i][0] + " stays unsynced");
                }
            }
            if (!any) {
                broken = true;
                Logger.warn("[input] no BTA keybind statics resolved - keybind sync disabled");
                return false;
            }
            Logger.info("[input] keybind sync active for " + KEY_MAP.length + " legacy keys");
            return true;
        } catch (Throwable t) {
            broken = true;
            Logger.warn("[input] keybind sync unavailable: " + t);
            return false;
        }
    }

                                                                                

                                                                          
                                                                          
    public static void unregister(ClassLoader loader, String name) {
        synchronized (keyRegs) {
            keyRegs.removeIf(k -> k.mod.getClass().getClassLoader() == loader && name.equals(k.mod.getClass().getName()));
        }
    }

    public static void registerKey(Object mod, net.minecraft.src.KeyBinding binding, boolean allowRepeat) {
        if (mod == null || binding == null) return;
        synchronized (keyRegs) {
            for (KeyReg r : keyRegs) {
                if (r.mod == mod && r.binding == binding) return;
            }
            keyRegs.add(new KeyReg(mod, binding, allowRepeat));
        }
        Logger.info("[input] RegisterKey: " + mod.getClass().getSimpleName() + " -> "
                        + binding.keyDescription + " (code " + binding.keyCode
                        + ", repeat=" + allowRepeat + ")");
    }

                                                                              
    private static void pollCustomKeys() {
        if (keyRegs.isEmpty()) return;
        Object[] regs;
        synchronized (keyRegs) {
            regs = keyRegs.toArray();
        }
        for (Object o : regs) {
            KeyReg r = (KeyReg) o;
            boolean down = lwjglKeyDown(r.binding.keyCode);
            r.binding.pressed = down;
            boolean fire = r.allowRepeat ? down : (down && !r.lastDown);
            if (down && !r.lastDown) r.binding.pressEvents++;
            r.lastDown = down;
            if (fire) dispatchKeyEvent(r);
        }
    }

    private static boolean lwjglKeyDown(int code) {
        if (lwjglBroken) return false;
        try {
            if (lwjglIsKeyDown == null) {
                Class<?> kb = Class.forName("org.lwjgl.input.Keyboard");
                lwjglIsKeyDown = kb.getMethod("isKeyDown", int.class);
            }
            Object r = lwjglIsKeyDown.invoke(null, Integer.valueOf(code));
            return r instanceof Boolean && ((Boolean) r).booleanValue();
        } catch (Throwable t) {
            lwjglBroken = true;
            once("lwjgl", "[input] LWJGL keyboard unavailable - custom keybinds dead: " + t);
            return false;
        }
    }

                                                                         
    private static final Set<String> keyEventAbsent = new HashSet<String>();
    private static final Map<String, Method> keyEventCache = new HashMap<String, Method>();

                                                                               
    private static void dispatchKeyEvent(KeyReg r) {
        Class<?> c = r.mod.getClass();
        Method m = keyEventCache.get(c.getName());
        if (m == null && keyEventAbsent.contains(c.getName())) return;
        if (m == null) {
            outer: for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
                for (Method mm : k.getDeclaredMethods()) {
                    String n = mm.getName().toLowerCase();
                    if (!(n.equals("keybindingevent") || n.equals("keyboardevent"))) continue;
                    Class<?>[] ps = mm.getParameterTypes();
                    boolean ok = ps.length >= 1 && ps.length <= 2;
                    for (Class<?> p : ps) {
                        String pn = p.getName();
                        if (!pn.equals("net.minecraft.src.KeyBinding")
                                        && !pn.endsWith(".Player") && !pn.equals("boolean")) {
                            ok = false;
                            break;
                        }
                    }
                    if (ok) {
                        mm.setAccessible(true);
                        m = mm;
                        break outer;
                    }
                }
            }
            if (m == null) {
                keyEventAbsent.add(c.getName());
                return;
            }
            keyEventCache.put(c.getName(), m);
        }
        try {
            Class<?>[] ps = m.getParameterTypes();
            Object[] args = new Object[ps.length];
            int bi = -1;
            for (int i = 0; i < ps.length; i++) {
                if (ps[i].getName().equals("net.minecraft.src.KeyBinding")) {
                    args[i] = r.binding;
                    bi = i;
                } else if (ps[i].getName().endsWith(".Player")) {
                    args[i] = currentPlayer();
                }
            }
            if (bi < 0) return;                                            
            m.invoke(r.mod, args);
        } catch (Throwable t) {
            once("keyevent-" + c.getName(), "[input] key event dispatch failed on " + c.getName() + ": " + t);
        }
    }

    private static Object currentPlayer() {
        try {
            Object mc = BridgeRuntime.findMinecraftInstance();
            if (mc == null) return null;
            return mc.getClass().getField("thePlayer").get(mc);
        } catch (Throwable t) {
            return null;
        }
    }

                                                                             

                                                                             
    private static final ClassValue<List<Method>> armorTickCache=new ClassValue<>() {
        @Override protected List<Method> computeValue(Class<?> type){
            List<Method> found=new ArrayList<>();
            for(Class<?> c=type;c!=null&&c!=Object.class;c=c.getSuperclass()){
                List<Method> declared=new ArrayList<>();
                Method[] methods;try{methods=c.getDeclaredMethods();}catch(LinkageError unavailable){continue;}
                for(Method m:methods){
                    if(m.getName().equals("onArmorTickUpdate")&&m.getReturnType()==void.class&&
                            !java.lang.reflect.Modifier.isStatic(m.getModifiers())&&
                            (m.getParameterCount()==2||m.getParameterCount()==3)&&m.trySetAccessible())declared.add(m);
                }
                declared.sort(java.util.Comparator.comparingInt(Method::getParameterCount).reversed());
                found.addAll(declared);
            }
            return List.copyOf(found);
        }
    };
    private static int armorTickCalls;

                                                                          
                                                                               
    public static void armorTick(net.minecraft.core.entity.player.Player player) {
        if(player==null||player.world==null||!player.isAlive()||BridgeRuntime.REGISTERED_MODS.isEmpty())return;
        if(player.world.isClientSide){
            try{
                Object mc=BridgeRuntime.findMinecraftInstance();
                if(mc==null||mc.getClass().getField("thePlayer").get(mc)!=player)return;
            }catch(ReflectiveOperationException|LinkageError unavailable){return;}
        }
        try {
            for(int i=0;i<player.getNumArmorSlots();i++){
                var stack=player.getItemInArmorSlot(player.getArmorSlotByIndex(i));
                if(stack==null||stack.stackSize<=0||!(stack.getItem() instanceof net.minecraft.src.Item item))continue;
                for(Method hook:armorTickCache.get(item.getClass())){
                    Class<?>[] params=hook.getParameterTypes();
                    if(!params[0].isInstance(player.world))continue;
                    Object[] args=null;
                    net.minecraft.src.ItemStack legacyView=null;
                    if(params.length==2&&params[1].isInstance(player))args=new Object[]{player.world,player};
                    else if(params.length==3){
                        int pi=params[1].isInstance(player)?1:params[2].isInstance(player)?2:-1;
                        if(pi<0)continue;
                        int si=3-pi;
                        Object slotStack;
                        if(params[si].isInstance(stack))slotStack=stack;
                        else if(params[si].isAssignableFrom(net.minecraft.src.ItemStack.class)){legacyView=net.minecraft.src.ItemStack.of(stack);slotStack=legacyView;}
                        else continue;
                        args=new Object[3];args[0]=player.world;args[pi]=player;args[si]=slotStack;
                    }
                    if(args==null)continue;
                    try{
                        hook.invoke(item,args);armorTickCalls++;
                    }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                        once("armortick-"+item.getClass().getName(),"[armor-tick] "+item.getClass().getName()+" threw: "+failure);
                    }finally{if(legacyView!=null)legacyView.syncToBacking();}
                                                                                    
                    break;
                }
            }
        } catch(Throwable failure){once("armortick-fail","[armor-tick] dispatch failed: "+failure);}
    }

                                                                           
    public static void armorTick() {
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return;
        try{
            Object mc=BridgeRuntime.findMinecraftInstance();
            if(mc!=null&&mc.getClass().getField("thePlayer").get(mc) instanceof net.minecraft.core.entity.player.Player player)armorTick(player);
        }catch(ReflectiveOperationException|LinkageError unavailable){}
    }

    private static void once(String key, String message) {
        if (logged.put(key, Boolean.TRUE) == null) Logger.warn(message);
    }

    public static int armorTickDispatches() {
        return armorTickCalls;
    }
}
