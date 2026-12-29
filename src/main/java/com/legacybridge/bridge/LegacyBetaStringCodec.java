package com.legacybridge.bridge;
import java.io.*;
public final class LegacyBetaStringCodec {
 private LegacyBetaStringCodec(){}
 public static void write(String value,DataOutputStream out)throws IOException{
  if(value.length()>32767)throw new IOException("String too big");
  out.writeShort(value.length());out.writeChars(value);
 }
 public static String read(DataInputStream in,int max)throws IOException{
  int n=in.readShort();
  if(n<0||n>max)throw new IOException("Invalid original Beta string length: "+n+" (maximum "+max+")");
  StringBuilder value=new StringBuilder(n);for(int i=0;i<n;i++)value.append(in.readChar());return value.toString();
 }
}
