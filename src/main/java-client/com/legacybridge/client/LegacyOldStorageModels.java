package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;
import net.minecraft.client.render.block.model.*;
public final class LegacyOldStorageModels{
 public static void apply(){
  if(!LegacyOldStorageCompat.active())return;var dispatcher=BlockModelDispatcher.getInstance();if(dispatcher==null)return;
  String[] names={"steel","gold","diamond"};int[] ids={42,41,57};for(int i=0;i<3;i++)if(VanillaBlocks.byLegacyId(ids[i]) instanceof Block<?> b){
   BlockModelStandard model=new BlockModelStandard(b);String base="legacybridge:block/oldstorage_"+names[i]+"_";
   model.setTex(base+"top",Side.TOP);model.setTex(base+"bottom",Side.BOTTOM);model.setTex(base+"side",Side.NORTH,Side.SOUTH,Side.EAST,Side.WEST);
   dispatcher.addDispatch(b,model);
  }
 }
}
