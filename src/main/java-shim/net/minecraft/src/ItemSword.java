package net.minecraft.src;

   
                                              
  
                                                                          
                                                                                
                                                              
                                                                         
                                                                        
                                                                    
   
public class ItemSword extends ItemTool {
	public int weaponDamage;
	protected final EnumToolMaterial toolMaterial;

	public ItemSword(int legacyId, EnumToolMaterial material) {
		super(legacyId, 1, material, new Block[0]);
		this.toolMaterial = material;
		this.maxStackSize = 1;
		if (material != null) {
			setMaxDamage(material.getMaxUses());
			this.weaponDamage = 4 + 2 * material.getDamageVsEntity();
			this.efficiencyOnProperMaterialField = 1.5F;
		}
	}

	                                                                 
	@Override
	public int getDamageVsEntity(net.minecraft.core.entity.Entity entity) {
		return this.weaponDamage;
	}

	                                                                       
	@Override public float getStrVsBlock(ItemStack stack, Block block) {
		return block != null && block.legacyId == Block.web.legacyId ? 15.0F : 1.5F;
	}

	@Override public boolean canHarvestBlock(Block block) {
		return block != null && block.legacyId == Block.web.legacyId;
	}

	@Override public boolean onBlockDestroyed(ItemStack stack,int x,int y,int z,int side,net.minecraft.core.entity.Mob mob) {
		stack.damageItem(2,mob);
		return true;
	}

	@Override public boolean isFull3D() { return true; }

	                                                              
	@Override
	public boolean hitEntity(ItemStack stack, net.minecraft.core.entity.Mob target,
	                net.minecraft.core.entity.Mob attacker) {
		stack.damageItem(1, attacker);
		return true;
	}

                                                                                          
    public Item a(String name) {
        setItemName(name);
        return this;
    }
}
