package com.legacybridge;

public final class LegacyVanillaItemIcons {
    private LegacyVanillaItemIcons(){}
    private static final int[] CELLS={
        82,98,114,5,10,21,37,7,55,23,39,66,64,80,96,112,
        65,81,97,113,67,83,99,115,53,71,72,68,84,100,116,8,
        24,40,128,129,130,131,132,9,25,41,0,16,32,48,1,17,
        33,49,2,18,34,50,3,19,35,51,4,20,36,52,6,87,
        88,26,11,42,43,74,75,76,135,104,44,56,14,136,103,77,
        22,57,27,58,59,30,151,167,12,54,69,70,73,89,90,78,
        28,13,29,45,86,92,60,93
    };
    public static int cell(int id){
        if(id>=256&&id<256+CELLS.length)return CELLS[id-256];
        return id==2256?240:id==2257?241:0;
    }
}
