package net.minecraft.src;

   
                                                                       
                                                                  
                          
   
public class ChunkProviderLoadOrGenerate implements IChunkProvider {
                                               
        public void setCurrentChunkOver(int x, int z) {
        }

        public boolean chunkExists(int x, int z) {
                return true;
        }

        public net.minecraft.core.world.chunk.Chunk provideChunk(int x, int z) {
                return null;
        }

        public void populateChunk(int x, int z) {
        }

        public boolean saveChunks(boolean all, IProgressUpdate progress) {
                return false;
        }

        public boolean unload100OldestChunks() { return false; }
        public void populate(IChunkProvider source, int x, int z) { populateChunk(x, z); }

        public boolean canSave() {
                return true;
        }

        public String makeString() {
                return "RandomLevelSource";
        }
}
