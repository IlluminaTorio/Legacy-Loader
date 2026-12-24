package net.minecraft.src;

   
                                                                           
                                                                            
                                                   
   
public final class EnumCreatureType {

    public static final EnumCreatureType MONSTER = new EnumCreatureType("monster");
    public static final EnumCreatureType CREATURE = new EnumCreatureType("creature");
    public static final EnumCreatureType WATER_CREATURE = new EnumCreatureType("water");
    public static final EnumCreatureType AMBIENT = new EnumCreatureType("ambient");

    private final String name;

    private EnumCreatureType(String name) {
        this.name = name;
    }

    public String creatureTypeName() {
        return name;
    }

    public String toString() {
        return name;
    }

                                     

                                  
        public static final EnumCreatureType monster = new EnumCreatureType("monster");
                                   
        public static final EnumCreatureType creature = new EnumCreatureType("creature");
                                        
        public static final EnumCreatureType waterCreature = new EnumCreatureType("waterCreature");

}
