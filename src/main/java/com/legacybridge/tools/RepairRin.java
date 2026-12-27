package com.legacybridge.tools;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;


public final class RepairRin {
 static void require(boolean v,String msg)throws IOException{if(!v)throw new IOException(msg);}
 static String text(byte[] b)throws IOException{String s=new String(b,StandardCharsets.UTF_8);return s.startsWith("\ufeff")?s.substring(1):s;}
 @SuppressWarnings("unchecked") static Map<String,Object> map(Object o,String label)throws IOException{require(o instanceof Map<?,?>,label+" must be a JSON object");return (Map<String,Object>)o;}

 static final class Json {
  final String s;int p;Json(String s){this.s=s;}
  static Object parse(String s)throws IOException{Json j=new Json(s);Object o=j.value(0);j.ws();require(j.p==s.length(),"Trailing JSON data");return o;}
  void ws(){while(p<s.length()&&" \r\n\t".indexOf(s.charAt(p))>=0)p++;}
  boolean take(char c){ws();if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
  void expect(char c)throws IOException{require(take(c),"Expected JSON character "+c+" at "+p);}
  Object value(int d)throws IOException{require(d<64,"JSON nesting limit");ws();require(p<s.length(),"Unexpected end of JSON");char c=s.charAt(p);if(c=='{'){p++;var m=new LinkedHashMap<String,Object>();if(take('}'))return m;do{String k=str();require(!m.containsKey(k),"Duplicate JSON key: "+k);expect(':');m.put(k,value(d+1));}while(take(','));expect('}');return m;}if(c=='['){p++;var a=new ArrayList<>();if(take(']'))return a;do{a.add(value(d+1));}while(take(','));expect(']');return a;}if(c=='"')return str();for(String lit:new String[]{"true","false","null"})if(s.startsWith(lit,p)){p+=lit.length();return lit.equals("null")?null:Boolean.valueOf(lit);}int start=p;while(p<s.length()&&"0123456789-+.eE".indexOf(s.charAt(p))>=0)p++;String n=s.substring(start,p);require(n.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?"),"Invalid JSON number at "+start);try{return new java.math.BigDecimal(n);}catch(NumberFormatException e){throw new IOException("Invalid number",e);}}
  String str()throws IOException{expect('"');var b=new StringBuilder();while(p<s.length()){char c=s.charAt(p++);if(c=='"')return b.toString();require(c>=32,"Unescaped control character");if(c!='\\'){b.append(c);continue;}require(p<s.length(),"Incomplete JSON escape");c=s.charAt(p++);switch(c){case '"','\\','/'->b.append(c);case 'b'->b.append('\b');case 'f'->b.append('\f');case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'u'->{require(p+4<=s.length(),"Incomplete unicode escape");try{b.append((char)Integer.parseInt(s.substring(p,p+4),16));}catch(NumberFormatException e){throw new IOException("Invalid unicode escape",e);}p+=4;}default->throw new IOException("Invalid escape");}}throw new IOException("Unclosed JSON string");}
  static String write(Object o){if(o==null)return "null";if(o instanceof String s)return quote(s);if(o instanceof Number||o instanceof Boolean)return o.toString();if(o instanceof Map<?,?> m){var j=new StringJoiner(",","{","}");for(var e:m.entrySet())j.add(quote((String)e.getKey())+":"+write(e.getValue()));return j.toString();}if(o instanceof List<?> a){var j=new StringJoiner(",","[","]");for(var v:a)j.add(write(v));return j.toString();}throw new IllegalArgumentException();}
  static String quote(String s){var b=new StringBuilder("\"");for(char c:s.toCharArray()){switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}return b.append('"').toString();}
 }
}
