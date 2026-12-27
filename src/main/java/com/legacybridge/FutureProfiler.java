package com.legacybridge;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;



public final class FutureProfiler {
    private FutureProfiler(){}
    public static volatile boolean enabled;
    private record Section(String path,long start){}
    private static final ThreadLocal<ArrayDeque<Section>> scopes=ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<Map<String,Long>> elapsed=ThreadLocal.withInitial(LinkedHashMap::new);
    public static void reset(){scopes.get().clear();elapsed.get().clear();}
    public static void startSection(String name){
        if(!enabled)return;var stack=scopes.get();var previous=stack.peek();
        stack.push(new Section(previous==null?name:previous.path()+"."+name,System.nanoTime()));
    }
    public static void endSection(){
        if(!enabled)return;var section=scopes.get().poll();
        if(section!=null)elapsed.get().merge(section.path(),Math.max(0,System.nanoTime()-section.start()),Long::sum);
    }
    public static void endStartSection(String name){endSection();startSection(name);}
    public static Map<String,Long> timings(){return Map.copyOf(elapsed.get());}
}
