package net.minecraft.src;
                                                                                   
public class InventoryCrafting extends Container implements IInventory {
    private final Container eventHandler;
    private final int width,height;
    private final ItemStack[] contents;
    public InventoryCrafting(){this(null,3,3);}
    public InventoryCrafting(Container owner,int width,int height){
        if(width<1||height<1||width>16||height>16)throw new IllegalArgumentException("craft grid");
        this.eventHandler=owner;this.width=width;this.height=height;this.contents=new ItemStack[width*height];
    }
    public int getWidth(){return width;}
    public int getHeight(){return height;}
    public int getSizeInventory(){return contents.length;}
    @Override public ItemStack getStackInSlot(int i){return i>=0&&i<contents.length?contents[i]:null;}
    public ItemStack getStackInRowAndColumn(int x,int y){return x>=0&&x<width&&y>=0&&y<height?contents[x+width*y]:null;}
    public String getInvName(){return "Crafting";}
    public int getInventoryStackLimit(){return 64;}
    public ItemStack decrStackSize(int i,int amount){
      ItemStack stack=getStackInSlot(i);if(stack==null||amount<=0)return null;
      ItemStack take;if(stack.stackSize<=amount){take=stack;contents[i]=null;}
      else take=stack.splitStack(amount);
      onInventoryChanged();return take;
    }
    public void setInventorySlotContents(int i,ItemStack stack){if(i<0||i>=contents.length)return;contents[i]=stack;onInventoryChanged();}
    public void onInventoryChanged(){if(eventHandler!=null)eventHandler.onCraftMatrixChanged(this);}
    public boolean isUseableByPlayer(net.minecraft.core.entity.player.Player p){return true;}
    public boolean canInteractWith(net.minecraft.core.entity.player.Player p){return true;}
}
