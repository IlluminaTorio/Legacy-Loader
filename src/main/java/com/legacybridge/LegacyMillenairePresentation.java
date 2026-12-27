package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.IOException;








final class LegacyMillenairePresentation {
    private static final String ORIGINAL_CODE="bd7de07c9ecafa9caf61b2faaf0a5189673f767dfd40c03f41bbddc7b740955a";
    private static final String PATCH_CODE="c8ffc318104ef8fbd778f1efc3a86070753209b9c023057377d2c750fb6ee208";
    private LegacyMillenairePresentation(){}
    static BufferedImage staticAmuletIcon(LegacyContentRegistry.PendingItem p) {
        if(p==null||!p.registered||!"millenaire".equals(p.modId)||p.slug==null)return null;
        final String field;
        final String image;
        if(p.slug.matches("ml_raven_amulet(?:_[0-9]+)?")){
            field="raven_amulet";image="/gui/ML_raven_amulet.png";
        }else if(p.slug.matches("ml_dwarves_amulet(?:_[0-9]+)?")){
            field="dwarves_amulet";image="/gui/ML_dwarves_amulet.png";
        }else if(p.slug.matches("ml_yddrasil_amulet(?:_[0-9]+)?")){
            field="yddrasil_amulet";image="/gui/ML_yggdrasil_amulet.png";
        }else return null;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass("mod_Millenaire");
        if(owner==null||!owner.active()||!"millenaire".equals(owner.id))return null;
        try{
            String sha=LegacyArchiveCache.fingerprint(owner.jar.toPath());
            if(!ORIGINAL_CODE.equals(sha)&&!PATCH_CODE.equals(sha))return null;
            Class<?> type=Class.forName("mod_Millenaire",false,owner.classLoader);
            Object source=type.getField(field).get(null);
            if(source!=p.shimItem&&source!=p.btaItem)return null;
            if(!(p.shimItem instanceof net.minecraft.src.Item shim)
                    ||!BridgeRuntime.textures().ownsAnimationSlot(owner,"/gui/items.png",shim.iconIndex))return null;
            BufferedImage exact=BridgeRuntime.textures().loadImageForModStrict(owner.id,image);
            return exact!=null&&exact.getWidth()==16&&exact.getHeight()==16?exact:null;
        }catch(IOException|ReflectiveOperationException|LinkageError|RuntimeException e){
            Logger.warn("[millenaire] original static amulet icon "+field+": "+e);
            return null;
        }
    }




    static BufferedImage correctUpstreamMayanArt(LegacyModContainer owner,String requested,BufferedImage raw){
        if(owner==null||raw==null||!"millenaire".equals(owner.id))return raw;
        String path=LegacyResources.normalize(requested);
        boolean gold="blocks/ML_Mayan_Gold.png".equals(path),wah="gui/ML_wah.png".equals(path);
        if(!gold&&!wah)return raw;
        try{
            if(!ORIGINAL_CODE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath())))return raw;
            int width=raw.getWidth(),height=raw.getHeight();
            if(width!=16||height!=(gold?15:16))return raw;
            java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");
            int[] pixels=raw.getRGB(0,0,width,height,null,0,width);
            for(int argb:pixels){md.update((byte)(argb>>>16));md.update((byte)(argb>>>8));md.update((byte)argb);md.update((byte)(argb>>>24));}
            String rgba=java.util.HexFormat.of().formatHex(md.digest());
            if(!rgba.equals(gold?"f75f5e3df39cfee4279c8e03a58076518c30ec87832f5b1fceae99136f3eb172":"93b48b663c09ac562c547e62e8117d143ca4c96b02e7f292d3ebce54d53e8e37"))return raw;
            BufferedImage corrected=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
            corrected.setRGB(0,0,16,height,pixels,0,16);
            if(gold){


                int[] row={0xffc58b20,0xffc4871f,0xffc9901f,0xffd5a423,0xffddb82c,0xffe6c938,0xffead03a,0xffeacd38,0xffebc937,0xffecc738,0xffebd240,0xffead644,0xffedd949,0xffefdc4e,0xfff0dd52,0xfff8e35a};
                corrected.setRGB(0,15,16,1,row,0,16);
            }else{


                corrected.setRGB(9,11,0x00ffffff);corrected.setRGB(6,13,0x01ffffff);
                corrected.setRGB(7,13,0x00ffffff);corrected.setRGB(6,14,0x00ffffff);
            }
            Logger.info("[millenaire] exact stable upstream Mayan art correction: "+path);
            return corrected;
        }catch(IOException|java.security.NoSuchAlgorithmException e){Logger.warn("[millenaire] Mayan art correction not applied: "+e);return raw;}
    }





    private static final java.util.Set<Object> panelItems=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    static boolean internalPanel(LegacyContentRegistry.PendingBlock p){
        return p!=null&&"millenaire".equals(p.modId)&&p.shimBlock instanceof net.minecraft.src.MillenaireBlocks.Panel;
    }
    static boolean internalPanelItem(Object item){return panelItems.contains(item);}
    private static void markPanelItem(Object item){
        if(item instanceof net.minecraft.core.item.Item nativeItem){
            net.minecraft.core.item.tag.ItemTags.NOT_IN_CREATIVE_MENU.tag(nativeItem);panelItems.add(nativeItem);
        }
    }
    static void markInternalPanels(){
        for(var p:LegacyContentRegistry.blocks())if(p.registered&&internalPanel(p)&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b){
            b.withTags(net.minecraft.core.block.tag.BlockTags.NOT_IN_CREATIVE_MENU);
            markPanelItem(b.asItem());
            for(var item:LegacyContentRegistry.items())if(item.registered&&p.modId.equals(item.modId)
                    &&item.shimItem instanceof net.minecraft.src.ItemBlock source&&source.blockLegacyId==p.legacyId){
                markPanelItem(item.btaItem);markPanelItem(item.shimItem);
            }
        }
    }

}
