package com.legacybridge.bridge;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public final class LegacyRetroBlocksDependency {
 private static final String ARCHIVE="0bc2a610e7ad995f36bad88cf0d98f292b128d7f55dfd3972a08c55d87306704", METADATA="709620c53bba1d251450a3d3e20cdfff9c2829c027f0bee1ab0ca781001b6884";
 private static final String KEY="bhcreative:event_bus", LISTENER="io.github.comodo811.retroblocks.events.CreativeListener";
 private LegacyRetroBlocksDependency(){}
 private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}}

 public static byte[] project(File archive,byte[] original)throws IOException{
  if(archive==null||original==null||archive.length()!=57080L||!METADATA.equals(hash(original)))return original;
  byte[] bytes;try(var in=Files.newInputStream(archive.toPath())){bytes=in.readNBytes(57081);}
  if(bytes.length!=57080||!ARCHIVE.equals(hash(bytes)))return original;
  JsonObject root=JsonParser.parseString(new String(original,StandardCharsets.UTF_8)).getAsJsonObject();
  if(!"retroblocks".equals(root.get("id").getAsString())||!"1.0.0".equals(root.get("version").getAsString()))return original;
  JsonObject deps=root.getAsJsonObject("depends"),eps=root.getAsJsonObject("entrypoints");
  var listeners=eps.getAsJsonArray(KEY);
  if(!">=0.4.9".equals(deps.get("bhcreative").getAsString())||listeners.size()!=1||!LISTENER.equals(listeners.get(0).getAsString()))return original;
  deps.remove("bhcreative");eps.remove(KEY);
  return root.toString().getBytes(StandardCharsets.UTF_8);
 }
}
