package net.minecraft.src;

import java.util.List;







public class GuiContainer extends GuiScreen {



        public Container inventorySlots;

        protected int xSize = 176;
        protected int ySize = 166;
        protected int guiLeft;
        protected int guiTop;
        private boolean dbgSize;


        private int lb$dragButton=-1, lb$lastDragX,lb$lastDragY;
        private ItemStack lb$dragStack;
        private Container lb$dragContainer;
        private final java.util.LinkedHashSet<Integer> lb$dragSlots=new java.util.LinkedHashSet<>();
        private void lb$resetDrag(){lb$dragButton=-1;lb$dragStack=null;lb$dragContainer=null;lb$dragSlots.clear();}
        public void lb$trackDrag(int x,int y){
                if(lb$dragButton<0)return;
                var c=container();var view=c==null?null:c.containerPlayerView();
                if(c!=lb$dragContainer||view==null||view.getCarried()!=lb$dragStack){lb$resetDrag();return;}
                int dx=x-lb$lastDragX,dy=y-lb$lastDragY;


                int steps=Math.max(1,Math.min(4096,Math.max(Math.abs(dx),Math.abs(dy))));
                for(int step=0;step<=steps&&lb$dragSlots.size()<lb$dragStack.stackSize;step++){
                        int sx=lb$lastDragX+(int)Math.round((double)dx*step/steps)-guiLeft;
                        int sy=lb$lastDragY+(int)Math.round((double)dy*step/steps)-guiTop;
                        for(int i=0;i<c.slots.size();i++)if(hit(c.slots.get(i),sx,sy)&&c.lb$canDistribute(i,lb$dragStack)){lb$dragSlots.add(i);break;}
                }
                lb$lastDragX=x;lb$lastDragY=y;
        }
        private boolean lb$startDrag(Container c,int slot,int x,int y,int button,boolean shift){
                if(shift||button<0||button>1||!getClass().getName().equals("GuiInventoryMoreSlots"))return false;
                var p=com.legacybridge.LegacyClientHooks.currentPlayer();
                if(p==null||p.world==null||p.world.isClientSide)return false;
                var view=c.containerPlayerView();var held=view==null?null:view.getCarried();
                if(held==null||held.stackSize<=1||!c.lb$canDistribute(slot,held))return false;
                lb$resetDrag();lb$dragStack=held;lb$dragContainer=c;lb$dragButton=button;
                lb$lastDragX=x;lb$lastDragY=y;lb$dragSlots.add(slot);return true;
        }





        private java.util.Map<Integer,ItemStack> lb$dragPreview(Container c) {
                var result=new java.util.LinkedHashMap<Integer,ItemStack>();
                if(lb$dragButton<0||c==null||c!=lb$dragContainer)return result;
                var view=c.containerPlayerView();
                if(view==null||view.getCarried()!=lb$dragStack)return result;
                var valid=new java.util.LinkedHashSet<Integer>();
                for(int i:lb$dragSlots)if(c.lb$canDistribute(i,lb$dragStack))valid.add(i);
                if(valid.isEmpty())return result;
                int remain=lb$dragStack.stackSize;
                int per=lb$dragButton==1?1:remain/valid.size();
                for(int i:valid){
                        var slot=c.getSlot(i);var old=slot.getStack();int n=old==null?0:old.stackSize;
                        int cap=Math.min(lb$dragStack.getMaxStackSize(),slot.getSlotStackLimit());
                        int amount=Math.min(Math.min(per,remain),Math.max(0,cap-n));
                        if(amount<=0)continue;
                        var shown=(old==null?lb$dragStack:old).copy();shown.stackSize=n+amount;
                        result.put(i,shown);remain-=amount;
                }
                var cursor=lb$dragStack.copy();cursor.stackSize=remain;
                result.put(-1,remain==0?null:cursor);
                return result;
        }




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
        void setWorldAndResolutionHook() {
                this.guiLeft=(this.width-this.xSize)/2;
                this.guiTop=(this.height-this.ySize)/2;
                this.a=xSize;
                this.i=ySize;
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
                ll$futureBackgroundLayer(partialTick,mouseX,mouseY);




                if(xSize==beforeWidth&&this.a!=beforeWidth)xSize=this.a;
                if(ySize==beforeHeight&&this.i!=beforeHeight)ySize=this.i;
                this.guiLeft = (this.width - this.xSize) / 2;
                this.guiTop = (this.height - this.ySize) / 2;
                this.a = xSize;
                this.i = ySize;
                int left = guiLeft, top = guiTop;



                super.drawScreen(mouseX, mouseY, partialTick);


                Container cont = container();
                var dragPreview=lb$dragPreview(cont);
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
                                ItemStack stack = dragPreview.getOrDefault(s,slot.getStack());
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
                                ItemStack carried = dragPreview.containsKey(-1)?dragPreview.get(-1):view.getCarried();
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



        protected void ll$futureBackgroundLayer(float partialTick,int mouseX,int mouseY) {
                drawGuiContainerBackgroundLayer(partialTick);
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
                                if(com.legacybridge.client.LegacyBetaGuiClient.click(c,i,button,shift))return;
                                if(!lb$startDrag(c,i,x,y,button,shift))c.slotClick(i, button, shift, p);
                                return;
                        }
                }
                if(sx>=0&&sx<xSize&&sy>=0&&sy<ySize)return;

                if(button==0||button==1){if(!com.legacybridge.client.LegacyBetaGuiClient.click(c,-999,button,false))c.slotClick(-999,button,false,p);}
        }

        @Override
        public void mouseMovedOrUp(int x, int y, int which) {
                super.mouseMovedOrUp(x, y, which);
                if(which!=lb$dragButton||which<0)return;
                lb$trackDrag(x,y);
                if(lb$dragButton<0)return;
                try{
                        var c=container();var p=com.legacybridge.LegacyClientHooks.currentPlayer();
                        if(p!=null&&c==lb$dragContainer&&!lb$dragSlots.isEmpty()){
                                if(lb$dragSlots.size()==1)c.slotClick(lb$dragSlots.iterator().next(),which,false,p);
                                else c.lb$distribute(lb$dragSlots,which,p);
                        }
                }finally{lb$resetDrag();}
        }

        private boolean hit(Slot slot, int x, int y) {
                int minX = slot.xDisplayPosition;
                int minY = slot.yDisplayPosition;

                return x >= minX - 1 && x < minX + 17 && y >= minY - 1 && y < minY + 17;
        }

        @Override
        public void onGuiClosed() {
                lb$resetDrag();
                Container c = container();
                if (c == null) return;
                if(com.legacybridge.client.LegacyBetaGuiClient.close(c))return;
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
