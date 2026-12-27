package forge;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ItemStack;
import net.minecraft.src.MovingObjectPosition;
import net.minecraft.src.RenderGlobal;

public final class ForgeHooksClient {
    private static final List<IHighlightHandler> HIGHLIGHTS = new ArrayList<>();
    private static final Set<Class<?>> FAILED_HIGHLIGHTS = new HashSet<>();

    private ForgeHooksClient() {}

    static void registerHighlightHandler(IHighlightHandler handler) {
        if (handler != null) HIGHLIGHTS.add(handler);
    }

    public static boolean hasHighlightHandlers() {
        return !HIGHLIGHTS.isEmpty();
    }

    public static boolean onBlockHighlight(RenderGlobal renderer, Player player, MovingObjectPosition target,
                                           int pass, ItemStack held, float partialTick) {
        for (IHighlightHandler handler : HIGHLIGHTS) {
            if (FAILED_HIGHLIGHTS.contains(handler.getClass())) continue;
            try {
                if (handler.onBlockHighlight(renderer, player, target, pass, held, partialTick)) return true;
            } catch (RuntimeException | LinkageError error) {
                FAILED_HIGHLIGHTS.add(handler.getClass());
                com.legacybridge.Logger.warn("Legacy highlight callback " + handler.getClass().getName() + " failed: " + error);
            }
        }
        return false;
    }

    public static void onTextureLoad(String texture) {
    }

    public static String getTexture(String fallback,Object object) {
        if(object instanceof ITextureProvider provider && provider.getTextureFile()!=null) return provider.getTextureFile();
        return fallback;
    }
    public static void overrideTexture(Object object) {
        String path=getTexture(null,object);
        if(path!=null)MinecraftForgeClient.bindTexture(path);
    }
}
