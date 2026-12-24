package net.minecraft.src;

   
                                                                    
                                                                               
   
public interface IChunkProvider {
                                       
        boolean chunkExists(int x, int z);

                                                                   
        net.minecraft.core.world.chunk.Chunk provideChunk(int x, int z);

                                         
        default void populateChunk(int x, int z) { populate(this, x, z); }

        default net.minecraft.core.world.chunk.Chunk prepareChunk(int x, int z) { return provideChunk(x, z); }
        void populate(IChunkProvider source, int x, int z);
        boolean unload100OldestChunks();

                                                                   
        boolean saveChunks(boolean all, IProgressUpdate progress);
        default boolean saveChunks(boolean all, Object progress) {
                return saveChunks(all, progress instanceof IProgressUpdate p ? p : null);
        }

                                 
        boolean canSave();

                                                     
        String makeString();
}
