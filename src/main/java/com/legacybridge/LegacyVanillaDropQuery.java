package com.legacybridge;
import java.util.Random;
                                                                             
                                                                          
                                                                        
                                                                            
public final class LegacyVanillaDropQuery{
    private LegacyVanillaDropQuery(){}
    public static int id(int legacy,Random r){
        return switch(legacy){
            case 1->4;                            
            case 2->3;                     
            case 3,4,5,7,12,14,15,22,24,45,48->legacy;
            case 13->r.nextInt(10)==0?318:13;      
            case 16->263;case 21->351;case 56->264;      
            case 73,74->331;      
            case 78,80->332;case 82->337;            
            default->-1;                                                          
        };
    }
    public static int count(int legacy,Random r){
        return switch(legacy){
            case 21->4+r.nextInt(5);
            case 73,74->4+r.nextInt(2);
            case 78->0;
            case 80,82->4;
            default->-1;
        };
    }
}
