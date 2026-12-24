package com.legacybridge;

                                                                                      
public final class LegacyBetaBlockTextures {
    private static final int[][] TABLE=read();
    private static int[][] read(){
        int[][] table=new int[97][];
        try(var in=LegacyBetaBlockTextures.class.getResourceAsStream("/legacybridge/beta-block-textures.tsv");
            var r=new java.io.BufferedReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8))){
            for(String line;(line=r.readLine())!=null;){
                String[] parts=line.split("\\t");if(parts.length!=97)continue;
                int id=Integer.parseInt(parts[0]);int[] a=new int[96];
                for(int i=0;i<96;i++)a[i]=Integer.parseInt(parts[i+1]);
                if(id>0&&id<table.length)table[id]=a;
            }
        }catch(Exception e){Logger.warn("Cannot read stock Beta block texture table: "+e);}
        return table;
    }
    public static int get(int id,int side,int meta,int fallback){
        if(id<=0||id>=TABLE.length||TABLE[id]==null||side<0||side>5)return fallback;
        int n=TABLE[id][(meta&15)*6+side];return n>=0?n:fallback;
    }
}
