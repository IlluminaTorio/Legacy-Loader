package com.legacybridge;

import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALCCapabilities;
import org.lwjgl.openal.ALCapabilities;
import java.nio.ByteBuffer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.IntBuffer;
import java.util.concurrent.atomic.AtomicBoolean;






public final class FutureOpenAL {
    private FutureOpenAL(){}
    private record Session(long device,long context,ALCapabilities previousAL,ALCCapabilities previousALC,boolean borrowed){}
    private static final ThreadLocal<Session> sessions=new ThreadLocal<>();
    private static final ThreadLocal<Boolean> denied=new ThreadLocal<>();
    private static final ThreadLocal<Integer> errors=new ThreadLocal<>();
    private static final AtomicBoolean logged=new AtomicBoolean();
    private static final int INVALID_OPERATION=0xa004;
    private static ALCapabilities previousAL(){try{return AL.getCapabilities();}catch(RuntimeException|LinkageError bad){return null;}}
    private static ALCCapabilities previousALC(){try{return ALC.getCapabilities();}catch(RuntimeException|LinkageError bad){return null;}}
    public static void create(){
        if(sessions.get()!=null)return;
        denied.remove();errors.remove();long device=0,context=0;
        ALCapabilities before=previousAL();ALCCapabilities beforeC=previousALC();
        try{
            long current=ALC10.alcGetCurrentContext();
            if(current!=0){
                if(before==null)throw new IllegalStateException("Native OpenAL context is not accessible from this thread");
                sessions.set(new Session(0,current,before,beforeC,true));return;
            }
            if(before!=null)throw new IllegalStateException("A native OpenAL capability is already owned on another context");
            device=ALC10.alcOpenDevice((ByteBuffer)null);
            if(device==0)throw new IllegalStateException("No OpenAL device available");
            ALCCapabilities caps=ALC.createCapabilities(device);
            context=ALC10.alcCreateContext(device,(IntBuffer)null);
            if(context==0||!ALC10.alcMakeContextCurrent(context))throw new IllegalStateException("OpenAL context creation failed");
            AL.createCapabilities(caps);
            sessions.set(new Session(device,context,before,beforeC,false));
        }catch(RuntimeException|LinkageError failure){
            try{if(context!=0){if(ALC10.alcGetCurrentContext()==context)ALC10.alcMakeContextCurrent(0);ALC10.alcDestroyContext(context);}if(device!=0)ALC10.alcCloseDevice(device);}catch(RuntimeException|LinkageError ignored){}
            if(device!=0)restore(before,beforeC);
            denied.set(true);errors.set(INVALID_OPERATION);
            if(logged.compareAndSet(false,true))Logger.warn("[future/audio] legacy OpenAL device unavailable: "+failure);
            throw new IllegalStateException("Legacy OpenAL context unavailable",failure);
        }
    }
    private static void restore(ALCapabilities al,ALCCapabilities alc){
        try{AL.setCurrentProcess(al);}catch(RuntimeException|LinkageError ignored){}
        try{ALC.setCapabilities(alc);}catch(RuntimeException|LinkageError ignored){}
    }
    public static void destroy(){
        Session s=sessions.get();sessions.remove();denied.remove();errors.remove();
        if(s==null||s.borrowed())return;
        try{
            if(ALC10.alcGetCurrentContext()==s.context())ALC10.alcMakeContextCurrent(0);
            ALC10.alcDestroyContext(s.context());ALC10.alcCloseDevice(s.device());
        }catch(RuntimeException|LinkageError bad){Logger.warn("[future/audio] temporary context release: "+bad);}
        finally{restore(s.previousAL(),s.previousALC());}
    }
    private static boolean usable(){
        if(Boolean.TRUE.equals(denied.get()))return false;
        try{return ALC10.alcGetCurrentContext()!=0&&AL.getCapabilities()!=null;}
        catch(RuntimeException|LinkageError unavailable){return false;}
    }
    public static boolean isCreated(){return usable();}
    public static void alGenSources(IntBuffer buffer){
        if(!usable()){errors.set(INVALID_OPERATION);return;}
        AL10.alGenSources(buffer);
    }
    public static void alDeleteSources(IntBuffer buffer){
        if(!usable()){errors.set(INVALID_OPERATION);return;}
        AL10.alDeleteSources(buffer);
    }
    public static int alGetError(){
        Integer error=errors.get();errors.remove();
        if(error!=null)return error;
        return usable()?AL10.alGetError():INVALID_OPERATION;
    }

    static byte[] remap(byte[] mapped){
        ClassReader r=new ClassReader(mapped);ClassNode c=new ClassNode();r.accept(c,0);boolean changed=false;
        for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC){
            boolean lifecycle=call.owner.equals("org/lwjgl/openal/AL")&&((call.name.equals("create")||call.name.equals("destroy"))&&call.desc.equals("()V")||call.name.equals("isCreated")&&call.desc.equals("()Z"));
            boolean safe=call.owner.equals("org/lwjgl/openal/AL10")&&((call.name.equals("alGenSources")||call.name.equals("alDeleteSources"))&&call.desc.equals("(Ljava/nio/IntBuffer;)V")||call.name.equals("alGetError")&&call.desc.equals("()I"));
            if(lifecycle||safe){call.owner="com/legacybridge/FutureOpenAL";changed=true;}
        }
        if(!changed)return mapped;ClassWriter w=new ClassWriter(r,0);c.accept(w);return w.toByteArray();
    }
}
