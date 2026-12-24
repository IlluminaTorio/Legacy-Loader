package net.minecraft.src;

import net.minecraft.core.achievement.stat.Stat;
import net.minecraft.core.util.collection.NamespaceID;

   
                                                                           
                                                                           
                                                                           
                     
   
public class StatisticList {

                                                                         
    public static final Stat[] C = new Stat[32768];

                                                                   
    public static final Stat[] E = new Stat[32768];

    private static Stat make(String kind, int id) {
        try {
            return new Stat(NamespaceID.fromPool("legacybridge", kind + "_" + id),
                    "stat.legacybridge." + kind + "." + id);
        } catch (Throwable t) {
            return null;
        }
    }

    static {
        for (int i = 0; i < 4096; i++) {
            C[i] = make("mine", i);
            E[i] = make("use", i);
        }
    }

    private StatisticList() {
    }
}
