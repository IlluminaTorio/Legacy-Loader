package com.legacybridge.client;
import com.legacybridge.bridge.LegacyNfcCheeseland;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.util.helper.DyeColor;
public final class LegacyNfcPortalClient {
    private static Object player,world;
    private static int dwell,cooldown,dimension;
    private LegacyNfcPortalClient(){}
    public static void tick(Minecraft m){
        if(!LegacyNfcCheeseland.active()||m.currentWorld==null||m.thePlayer==null||!m.thePlayer.isAlive()){player=world=null;dwell=0;return;}
        Player p=m.thePlayer;boolean remote=m.isMultiplayerWorld();
        if(world!=m.currentWorld||player!=p||dimension!=p.dimension){boolean arrival=player!=null&&dimension!=p.dimension&&dwell>0;player=p;world=m.currentWorld;dimension=p.dimension;dwell=0;cooldown=10;if(arrival)visual(p,79,80);}
        boolean touch=LegacyNfcCheeseland.touchingPortal(p);
        if(cooldown>0){cooldown=touch?10:cooldown-1;dwell=0;return;}
        if(!touch){dwell=Math.max(0,dwell-4);return;}
        int before=dwell;dwell=Math.min(80,dwell+1);visual(p,before,dwell);
        if(remote||dwell<80)return;
        dwell=0;cooldown=10;m.usePortal(LegacyNfcCheeseland.target(p),null);
        if(m.thePlayer!=null)visual(m.thePlayer,79,80);
    }
    private static void visual(Player p,int before,int after){
        p.portalID=Blocks.PORTAL_NETHER.id();p.portalColor=DyeColor.PURPLE;p.prevTimeInPortal=before/80f;p.timeInPortal=after/80f;
    }
}
