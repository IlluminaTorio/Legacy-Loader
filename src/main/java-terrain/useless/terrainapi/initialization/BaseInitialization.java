package useless.terrainapi.initialization;

public abstract class BaseInitialization {
    private boolean initialized;
    public final synchronized void init() {
        if (initialized) return;
        initialized=true;
        initValues();initStructure();initOre();initRandom();initBiome();
    }
    protected abstract void initValues();
    protected abstract void initStructure();
    protected abstract void initOre();
    protected abstract void initRandom();
    protected abstract void initBiome();
}
