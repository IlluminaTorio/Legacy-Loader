package net.minecraft.src;

   
                                                                   
   
public interface IWorldAccess {
                                               
        void markBlockNeedsUpdate(int blockId);

                                                         
        void markBlockRangeNeedsUpdate(int x1, int y1, int z1, int x2, int y2, int z2);

                                              
        void obtainEntitySkin(net.minecraft.core.entity.Entity entity);

                                               
        void releaseEntitySkin(net.minecraft.core.entity.Entity entity);
}
