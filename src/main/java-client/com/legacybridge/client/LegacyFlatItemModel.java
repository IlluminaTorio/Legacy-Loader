package com.legacybridge.client;

import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.core.item.Item;




public class LegacyFlatItemModel extends ItemModelStandard {
    private net.minecraft.src.Item tintSource;
    public LegacyFlatItemModel(Item item){super(item);}
    public void setSourceTint(net.minecraft.src.Item source){tintSource=source;}
    @Override public int getColorFromMeta(int damage){
        if(tintSource!=null){
            try{return 0xff000000|(tintSource.getColorFromDamage(damage)&0xffffff);}
            catch(RuntimeException|LinkageError unsupported){}
        }
        return super.getColorFromMeta(damage);
    }
}
