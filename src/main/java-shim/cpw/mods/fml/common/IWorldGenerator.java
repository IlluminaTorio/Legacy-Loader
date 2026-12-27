package cpw.mods.fml.common;

public interface IWorldGenerator {
    void generate(java.util.Random random,int chunkX,int chunkZ,Object... data);
}
