package net.minecraft.src;

import java.util.List;

   
                                                                  
                                                                         
                                                                        
                                             
   
public class GuiContainer extends GuiScreen {
                                                                     
                                                                                   
                                                                              
        public Container inventorySlots;

        protected int xSize = 176;
        protected int ySize = 166;
        protected int guiLeft;
        protected int guiTop;
        private boolean dbgSize;

                                                                                 
                                                                              
                                                                     
                                    public int a;
                                    public int i;
                                             public Object j;
                                                                       public Object l;
                                                                                         
        public net.minecraft.src.RenderItem itemRenderer;

        public GuiContainer() {
        }

        public GuiContainer(Container container) {
                this.inventorySlots = container;
        }

                                          
        public Container container() {
                return inventorySlots instanceof Container ? (Container) inventorySlots : null;
        }

        @Override
        public void initGui() {
                this.guiLeft = (this.width - this.xSize) / 2;
                this.guiTop = (this.height - this.ySize) / 2;
                this.a = xSize;
                this.i = ySize;
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTick) {
                drawDefaultBackground();
                                                                                  
                                                                                 
                this.a = xSize;
                this.i = ySize;
                this.j = inventorySlots;
                if (!dbgSize) {
                        dbgSize = true;
                        com.legacybridge.Logger.info("[gui] drawScreen size w=" + width + " h=" + height
                                        + " xSize=" + xSize + " ySize=" + ySize
                                        + " cls=" + getClass().getName());
                }
                try {
                        Object ir = com.legacybridge.LegacyGuiBridge.getItemRenderer();
                        if (ir != null) {
                                this.l = ir;
                                if (ir instanceof net.minecraft.src.RenderItem) this.itemRenderer = (net.minecraft.src.RenderItem) ir;
                        }
                } catch (Throwable ignored) {
                }
                                                                               
                                                                             
                int beforeWidth=xSize,beforeHeight=ySize;
                drawGuiContainerBackgroundLayer(partialTick);
                                                                         
                                                                          
                                                                       
                                                                             
                if(xSize==beforeWidth&&this.a!=beforeWidth)xSize=this.a;
                if(ySize==beforeHeight&&this.i!=beforeHeight)ySize=this.i;
                this.guiLeft = (this.width - this.xSize) / 2;
                this.guiTop = (this.height - this.ySize) / 2;
                this.a = xSize;
                this.i = ySize;
                int left = guiLeft, top = guiTop;

                                                                                   
                                                                                  
                super.drawScreen(mouseX, mouseY, partialTick);

                                                                  
                Container cont = container();
                if (cont != null) {
                        Slot hoveredSlot = null;
                        for (int s = 0; s < cont.slots.size(); s++) {
                                Slot slot = cont.slots.get(s);
                                int sx = left + slot.xDisplayPosition;
                                int sy = top + slot.yDisplayPosition;
                                if (mouseX >= sx - 1 && mouseX < sx + 17
                                                && mouseY >= sy - 1 && mouseY < sy + 17) {
                                        hoveredSlot = slot;
                                }
                                ItemStack stack = slot.getStack();
                                if (stack == null) continue;
                                net.minecraft.core.item.ItemStack core = stack.toCore();
                                if (core != null) {
                                        com.legacybridge.LegacyGuiBridge.drawItemStack(core, sx, sy);
                                } else {
                                        com.legacybridge.LegacyGuiBridge.slotRenderSkipped(stack);
                                }
                        }
                        if (hoveredSlot != null) {
                                try {
                                        com.legacybridge.LegacyGuiBridge.drawSlotHighlight(
                                                        left + hoveredSlot.xDisplayPosition,
                                                        top + hoveredSlot.yDisplayPosition);
                                } catch (Throwable ignored) {
                                }
                        }
                }

                                                                               
                                                                            
                                                                          
                                                                               
                                                                         
                com.legacybridge.gl.LegacyGL11.glPushMatrix();
                com.legacybridge.gl.LegacyGL11.glTranslatef(guiLeft, guiTop, 0.0f);
                com.legacybridge.LegacyGuiBridge.setGuiOrigin(guiLeft, guiTop);
                if (Boolean.getBoolean("legacybridge.debug.gui")) {
                        com.legacybridge.Logger.info("[gui-dbg] foreground layer " + getClass().getSimpleName()
                                        + " origin=(" + guiLeft + "," + guiTop + ")");
                }
                try {
                        drawGuiContainerForegroundLayer();
                        this.k();
                } finally {
                        com.legacybridge.LegacyGuiBridge.setGuiOrigin(0, 0);
                        com.legacybridge.gl.LegacyGL11.glPopMatrix();
                }

                                                                              
                                                                                 
                try {
                        net.minecraft.src.InventoryPlayer view = container() != null
                                        ? container().containerPlayerView() : null;
                        if (view == null) {
                                net.minecraft.core.entity.player.Player p = com.legacybridge.LegacyClientHooks.currentPlayer();
                                view = p == null ? null : net.minecraft.src.InventoryPlayer.viewOf(p);
                        }
                        if (view != null) {
                                ItemStack carried = view.getCarried();
                                if (carried != null) {
                                        net.minecraft.core.item.ItemStack core = carried.toCore();
                                        if (core != null) {
                                                com.legacybridge.LegacyGuiBridge.drawItemStack(core, mouseX - 8, mouseY - 8);
                                        }
                                }
                        }
                } catch (Throwable ignored) {
                }
        }

                                                                              
        protected void drawGuiContainerBackgroundLayer(float partialTick) {
        }

        protected void drawGuiContainerForegroundLayer() {
        }

                                                                   

                                                                           
        protected void a(float partialTick) {
        }

                                                                         
        public void k() {
        }

        @Override
        public void mouseClicked(int x, int y, int button) {
                super.mouseClicked(x, y, button);
                if(button==0 && selectedButton!=null)return;
                int sx = x - guiLeft;
                int sy = y - guiTop;
                Container c = container();
                if (c == null) return;
                net.minecraft.core.entity.player.Player p = com.legacybridge.LegacyClientHooks.currentPlayer();
                for (int i = 0; i < c.slots.size(); i++) {
                        Slot slot = c.slots.get(i);
                        if (hit(slot, sx, sy)) {
                                boolean shift = com.legacybridge.LegacyClientHooks.isShiftDown();
                                c.slotClick(i, button, shift, p);
                                return;
                        }
                }
                if(sx>=0&&sx<xSize&&sy>=0&&sy<ySize)return;
                                                                               
                if(button==0||button==1)c.slotClick(-999,button,false,p);
        }

        @Override
        public void mouseMovedOrUp(int x, int y, int which) {
                super.mouseMovedOrUp(x, y, which);
        }

        private boolean hit(Slot slot, int x, int y) {
                int minX = slot.xDisplayPosition;
                int minY = slot.yDisplayPosition;
                return x >= minX && x < minX + 16 && y >= minY && y < minY + 16;
        }

        @Override
        public void onGuiClosed() {
                Container c = container();
                if (c == null) return;
                var view=c.containerPlayerView();
                var player=view!=null&&view.player!=null?view.player:com.legacybridge.LegacyClientHooks.currentPlayer();
                if(player==null)return;
                try { c.onCraftGuiClosed(player); }
                finally { c.lb$returnCursor(player); }
        }

        public boolean doesGuiPauseGame() {
                return false;
        }
}
