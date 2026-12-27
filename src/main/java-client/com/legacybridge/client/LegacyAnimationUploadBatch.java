package com.legacybridge.client;




final class LegacyAnimationUploadBatch<T> implements AutoCloseable {
    interface Backend<T>{int current();void bind(T texture);void restore(int id);}
    private final Backend<T> backend;
    private boolean started;
    private int prior;
    private T bound;
    LegacyAnimationUploadBatch(Backend<T> backend){this.backend=backend;}
    void bind(T texture){
        if(!started){prior=backend.current();started=true;}
        if(bound!=texture){backend.bind(texture);bound=texture;}
    }
    @Override public void close(){if(started){started=false;bound=null;backend.restore(prior);}}
}
