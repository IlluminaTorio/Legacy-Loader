package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.WeakHashMap;import java.util.zip.ZipFile;
import net.minecraft.core.item.ItemStack;
                                                                                                                      
public final class LegacyChainCompat{
 private LegacyChainCompat(){}
 private static final WeakHashMap<LegacyModContainer,Boolean> exact=new WeakHashMap<>();
 private static synchronized boolean original(LegacyModContainer c){return c!=null&&"chain".equals(c.id)&&exact.computeIfAbsent(c,m->{try(var zip=new ZipFile(m.jar)){String root=m.classRoot==null?"":m.classRoot;var e=zip.getEntry(root+"mod_Chain.class");return e!=null&&"4478cc2fb71422c3f5c36c2f96eb408b08b0875ee7f1ee3fa4adbec63d8723de".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,e))));}catch(Exception|LinkageError e){return false;}});}
 public static boolean recipeWildcard(String mod,Object input,ItemStack stack){if(!"chain".equals(mod)||input!=net.minecraft.src.Block.cloth||stack==null||stack.getItem()!=net.minecraft.core.block.Blocks.WOOL.asItem())return false;for(var c:LegacyModManager.loaded())if(c.active()&&original(c))return true;return false;}
}
