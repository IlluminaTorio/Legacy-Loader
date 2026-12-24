package net.minecraft.src;

import com.legacybridge.LegacyArmorBridge;
import com.legacybridge.LegacyModContainer;


   
                                                                     
  
                                                                         
                                                                            
                                                             
  
                                                                             
                                                                           
                                                                            
                                                                             
                                                 
   
public class ItemArmor extends Item implements net.minecraft.core.item.IArmorItem {
                                                                         
        private static int damageReduce(int slot) { return switch(slot) { case 1 -> 8; case 2 -> 6; default -> 3; }; }
                                                                
        private static int damageBase(int slot) { return switch(slot) { case 0 -> 11; case 1 -> 16; case 2 -> 15; default -> 13; }; }

        protected EnumArmorMaterial material;
        protected final int armorType;
        protected final int renderIndex;

                                                                                  
                                                        
                                                                                
                                                                             
                                                                     
                             
                                                                                  
                                                                   
                                                                               
                                                                   
        public ItemArmor(int legacyId, int armorLevel, int renderIndex, int armorType) {
                super(legacyId);
                this.armorType = clamp(armorType, 0, 3);
                this.renderIndex = renderIndex;
                this.damageReduceAmount = damageReduce(this.armorType);
                try { super.setMaxDamage((damageBase(this.armorType) * 3) << armorLevel); } catch (Throwable ignored) {}
                try { super.setMaxStackSize(1); } catch (Throwable ignored) {}
        }

                                                                                   
                                                                              
                                                                  
        public ItemArmor(int legacyId, EnumArmorMaterial material, int renderIndex, int armorType) {
                this(legacyId, material != null ? 0 : 0, renderIndex, armorType);
                this.material = material;
                if (material != null) {
                        this.damageReduceAmount = material.getDamageReduceAmount(clamp(armorType, 0, 3));
                        try { super.setMaxDamage(material.getDurability() * damageBase(clamp(armorType, 0, 3)) >> 1); } catch (Throwable ignored) {}
                }
        }

                                                                  
        public ItemArmor(int legacyId, EnumArmorMaterial material) {
                this(legacyId, material, 0, 0);
        }

        private static int clamp(int v, int lo, int hi) {
                return v < lo ? lo : (v > hi ? hi : v);
        }

        public EnumArmorMaterial getArmorMaterialLegacy() {
                return this.material;
        }

        public int getArmorPiece() {
                return this.armorType;
        }

        public int getRenderIndex() {
                return this.renderIndex;
        }

                                     

                                                                             
                                                                                 
        public int damageReduceAmount;

                                                   

        @Override
        public net.minecraft.core.item.Item asItem() {
                return this;
        }

        @Override
        public net.minecraft.core.enums.IArmorShape getArmorShape() {
                try {
                        net.minecraft.core.enums.HumanArmorShape[] v = net.minecraft.core.enums.HumanArmorShape.values();
                                                                              
                        int idx = this.armorType >= 0 && this.armorType < v.length ? this.armorType : 3;
                        return v[idx];
                } catch (Throwable t) {
                        return null;
                }
        }

        @Override
        public net.minecraft.core.item.material.ArmorMaterial getArmorMaterial() {
                                                                             
                                                                           
                                                             
                                                                             
                                                                              
                                                                         
                                                                            
                                                         
                try {
                        var special=com.legacybridge.LegacySpecialArmorCompat.material(this,owningMod());
                        if(special!=null)return special;
                        var power=com.legacybridge.LegacyPowerArmorCompat.material(this,owningMod());
                        if(power!=null)return power;
                        var moon=com.legacybridge.LegacyMoonArmorCompat.material(this,owningMod());
                        if(moon!=null)return moon;
                        var foodArmor=com.legacybridge.LegacyNewFoodArmorCompat.material(this,owningMod());
                        if(foodArmor!=null)return foodArmor;
                        var emeraldTools=com.legacybridge.LegacyEmeraldToolsCompat.material(this,owningMod());
                        if(emeraldTools!=null)return emeraldTools;
                        return LegacyArmorBridge.materialFor(this.renderIndex, this.damageReduceAmount, owningMod());
                } catch (Throwable t) {
                        return net.minecraft.core.item.material.ArmorMaterial.IRON;
                }
        }

                                                                                
                                                                       
        private LegacyModContainer owningMod() {
                try {
                        String modId = null;
                        for (com.legacybridge.LegacyContentRegistry.PendingItem p
                                        : com.legacybridge.LegacyContentRegistry.items()) {
                                if (p.btaItem == this) { modId = p.modId; break; }
                        }
                        if (modId == null) return null;
                        for (LegacyModContainer c : com.legacybridge.LegacyBridge.get().getModManager().getLoaded()) {
                                if (modId.equals(c.id)) return c;
                        }
                } catch (Throwable t) {
                }
                return null;
        }


        
                                                                             
                                                                      
                                                                     
                                                                             
                                                                        
                                                                            
                                                         
        private com.legacybridge.LegacyConfigManager.ArmorStats patchedArmorStats() {
                try {
                        com.legacybridge.LegacyModContainer owner = owningMod();
                        String modId = owner != null ? owner.id : null;
                        return com.legacybridge.LegacyArmorBridge.patchedStatsFor(modId, this);
                } catch (Throwable ignored) {
                }
                return null;
        }

        @Override
        public int armorPieceProtection() {
                com.legacybridge.LegacyConfigManager.ArmorStats st = patchedArmorStats();
                if (st != null) return st.points;
                return this.damageReduceAmount;
        }

        @Override
        public float getArmorPieceProtectionPercentage() {
                com.legacybridge.LegacyConfigManager.ArmorStats st = patchedArmorStats();
                if (st != null && st.absorptionPercent > 0) return st.absorptionPercent / 100.0F;
                if(st==null&&com.legacybridge.LegacyCobbleArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyRedsArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyDirtArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyBirthstonesCompat.isArchive(owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyDyedArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyCamoArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyWoolArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacySpecialArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyPowerArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacySwatArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
        if(st==null&&com.legacybridge.LegacyMoonArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyNewFoodArmorCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                if(st==null&&com.legacybridge.LegacyEmeraldToolsCompat.directWeight(this,owningMod()))return this.damageReduceAmount/20.0F;
                return this.damageReduceAmount * 0.04F;
        }

                                                                          
        public int legacyUnpatchedMaxDamage(){return super.getMaxDamage();}
                                                
        @Override
        public int getMaxDamage() {
                com.legacybridge.LegacyConfigManager.ArmorStats st = patchedArmorStats();
                if (st != null && st.durability > 0) return st.durability;
                return super.getMaxDamage();
        }

                                                                                          
    public Item a(String name) {
        setItemName(name);
        return this;
    }
}
