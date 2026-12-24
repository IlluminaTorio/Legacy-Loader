package com.legacybridge.client;

import com.legacybridge.bridge.LegacyDoggyGui;
import com.legacybridge.bridge.LegacyDoggyTalentsCompat;
import com.legacybridge.bridge.LegacyDoggyTalentsCompat.State;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.TextFieldElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import org.lwjgl.input.Keyboard;

                                                                                    
public final class LegacyDoggyClientGui {
    private LegacyDoggyClientGui() {}
    private static final String[] LABELS={"BlackPelt", "GuardDog", "CreeperSweeper", "DogLight", "HunterDog",
        "HellHound", "PillowPaw", "WolfMount", "PackPuppy", "DoggyDash", "FisherDog"};
    private static final String[] MATERIALS={"Leather","Iron Ingot","Gunpowder","Glowstone","Flint",
        "Netherrack","Feather","Saddle","Chest","Gold Ingot","String"};

    public static boolean ctrlHeld() {
        Minecraft mc=Minecraft.getMinecraft();
        if(mc==null || mc.gameWindow==null)return false;
        long handle=mc.gameWindow.getHandle();
        return handle!=0 && (org.lwjgl.glfw.GLFW.glfwGetKey(handle,org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL)==org.lwjgl.glfw.GLFW.GLFW_PRESS
            ||org.lwjgl.glfw.GLFW.glfwGetKey(handle,org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_CONTROL)==org.lwjgl.glfw.GLFW.GLFW_PRESS);
    }

    public static boolean openStats(MobWolf wolf, Player player) {
        Minecraft mc=Minecraft.getMinecraft();
        if(mc==null || mc.thePlayer!=player || !LegacyDoggyGui.owns(wolf,player)) return false;
        mc.displayScreen(new StatsScreen(wolf,player));return true;
    }
    public static boolean openPack(MobWolf wolf, Player player) {
        Minecraft mc=Minecraft.getMinecraft();
        State state=LegacyDoggyTalentsCompat.state(wolf);
        if(mc==null || mc.thePlayer!=player || !LegacyDoggyGui.owns(wolf,player)
           || state.levels[8]<=0 || state.incapacitated || !LegacyDoggyGui.hasPackTexture()) return false;
        mc.displayScreen(new PackScreen(wolf,player));return true;
    }

    public static final class StatsScreen extends Screen {
        public final MobWolf wolf;
        private final Player player;
        private final State state;
        public TextFieldElement nameField;
        private int lineHeight;
        private int listY;
        private boolean compact;
        private String initialName;

        public StatsScreen(MobWolf wolf,Player player) {
            this.wolf=wolf;this.player=player;state=LegacyDoggyTalentsCompat.state(wolf);initialName=state.name;
        }
        @Override public void init() {
            buttons.clear();
            compact=height<250;
            lineHeight=compact?10:12;
            int top=Math.max(4,(height-(compact?162:224))/2);
            nameField=new TextFieldElement(this,fontRenderer,width/2-70,top+14,140,20,state.name,"Wolf name");
            nameField.setText(state.name);
            nameField.setMaxStringLength(12);
            nameField.setFocused(true);
            nameField.setTextChangeListener(text -> {
                if(LegacyDoggyGui.owns(wolf,player)) state.name=text.getText();
            });
            listY=top+43;
            add(new ButtonElement(0,width/2-60,Math.min(height-22,listY+lineHeight*(compact?6:11)+18),120,20,"Done"));
        }
        @Override public void render(int mx,int my,float delta) {
            renderBackground();
            drawStringCenteredShadow(fontRenderer,"This Wolf's Name",width/2,nameField.yPosition-13,0xFFFFFF);
            nameField.drawTextBox();
            int left=Math.max(4,width/2-(compact?150:120));
            int right=width/2+5;
            for(int i=0;i<LABELS.length;i++) {
                int column=compact&&i>=6?1:0;
                int row=compact&&i>=6?i-6:i;
                String label=LABELS[i]+": "+state.levels[i]+". ("+MATERIALS[i]+")";
                drawStringShadow(fontRenderer,label,column==0?left:right,listY+row*lineHeight,0xFFFFFF);
            }
            drawStringCenteredShadow(fontRenderer,"Mastery: "+state.mastery()+".",width/2,
                listY+lineHeight*(compact?6:11)+5,0xFFFFFF);
            super.render(mx,my,delta);
        }
        @Override public void tick() {
            if(!LegacyDoggyGui.owns(wolf,player)){mc.displayScreen(null);return;}
            if(nameField!=null)nameField.updateCursorCounter();
        }
        @Override public void keyPressed(char character,int key,int scancode,int modifiers) {
            if(key==Keyboard.KEY_ESCAPE || key==Keyboard.KEY_RETURN || key==Keyboard.KEY_NUMPADENTER) {
                mc.displayScreen(null);return;
            }
            if(nameField!=null)nameField.textboxKeyTyped(character,key);
        }
        @Override public void mouseClicked(int x,int y,int button) {
            super.mouseClicked(x,y,button);
            if(nameField!=null)nameField.mouseClicked(x,y,button);
        }
        @Override protected void buttonClicked(ButtonElement button) {
            if(button.id==0)mc.displayScreen(null);
        }
        @Override public void removed() {
            if(nameField!=null&&LegacyDoggyGui.owns(wolf,player)) {
                state.name=nameField.getText();
                if(!state.name.equals(initialName)) wolf.setNickname(state.name);
            }
            super.removed();
        }
        @Override public boolean isPauseScreen() {return false;}
    }

                                                                                  
                                                                       
       
    public static final class PackContainer implements Container {
        public final MobWolf wolf;
        public final State state;
        private final int size;
        public PackContainer(MobWolf wolf) {
            this.wolf=wolf;this.state=LegacyDoggyTalentsCompat.state(wolf);
            size=Math.max(0,Math.min(5,state.levels[8]))*3;
        }
        public int getContainerSize(){return size;}
        private boolean valid(int idx){return idx>=0&&idx<size;}
        public ItemStack getItem(int idx){return valid(idx)?state.pack[idx]:null;}
        public ItemStack removeItem(int idx,int count){
            if(!valid(idx)||count<=0)return null;
            ItemStack stack=state.pack[idx];
            if(stack==null)return null;
            if(count>=stack.stackSize){state.pack[idx]=null;return stack;}
            return stack.splitStack(count);
        }
        public void setItem(int idx,ItemStack stack){if(valid(idx))state.pack[idx]=stack;}
        public String getNameTranslationKey(){return "PackPuppy";}
        public int getMaxStackSize(){return 64;}
        public void setChanged(){}                                                     
        public boolean stillValid(Player player){
            return LegacyDoggyGui.owns(wolf,player)&&!state.incapacitated&&state.levels[8]*3>=size;
        }
        public void sort(){
            ItemStack[] active=java.util.Arrays.copyOf(state.pack,size);
            net.minecraft.core.player.inventory.InventorySorter.sortInventory(active);
            System.arraycopy(active,0,state.pack,0,size);
        }
    }
    public static final class PackMenu extends MenuAbstract {
        public final PackContainer pack;
        private final int size;
        public PackMenu(Player player,MobWolf wolf) {
            pack=new PackContainer(wolf);
            size=pack.getContainerSize();
            int columns=size/3;
            int index=0;
            for(int row=0;row<3;row++)for(int col=0;col<columns;col++)
                addSlot(new Slot(pack,index++,79+18*col,25+18*row));
            for(int row=0;row<3;row++)for(int col=0;col<9;col++)
                addSlot(new Slot(player.inventory,9+row*9+col,8+18*col,84+18*row));
            for(int col=0;col<9;col++)addSlot(new Slot(player.inventory,col,8+18*col,142));
        }
        @Override public boolean stillValid(Player player){return pack.stillValid(player);}
        @Override public IntList getMoveSlots(InventoryAction action,Slot slot,int target,Player player){
            if(slot.index<size)return getSlots(0,size,false);
            if(action==InventoryAction.MOVE_ALL)
                return slot.index<size+27?getSlots(size,27,false):getSlots(size+27,9,false);
            return getSlots(size,36,false);
        }
        @Override public IntList getTargetSlots(InventoryAction action,Slot slot,int target,Player player){
            return slot.index<size?getSlots(size,36,true):getSlots(0,size,false);
        }
        @Override public int getHotbarSlotId(int index){return size+27+index;}
    }

    public static final class PackScreen extends ScreenContainerAbstract {
        public final MobWolf wolf;
        public final PackMenu menu;
        public PackScreen(MobWolf wolf,Player player){this(new PackMenu(player,wolf),wolf);}
        private PackScreen(PackMenu menu,MobWolf wolf){
            super(menu);this.menu=menu;this.wolf=wolf;xSize=176;ySize=166;passEvents=false;
        }
        @Override protected void drawGuiContainerForegroundLayer(){}
        @Override protected void drawGuiContainerBackgroundLayer(float delta) {
            int x=(width-xSize)/2,y=(height-ySize)/2;
            GLRenderer.setColor4f(1,1,1,1);
            mc.textureManager.loadTexture(LegacyDoggyGui.PACK_TEXTURE).bind();
            drawTexturedModalRect(x,y,0,0,xSize,ySize);
            int columns=menu.pack.getContainerSize()/3;
            for(int row=0;row<3;row++)for(int col=0;col<columns;col++)
                drawTexturedModalRect(x+78+18*col,y+24+18*row,197,2,18,18);
            renderWolf(x+40,y+58);
        }
        private void renderWolf(int x,int y) {
                                                                              
            float body=wolf.yBodyRot,bodyOld=wolf.yBodyRotO,yaw=wolf.yRot,yawOld=wolf.yRotO,
                pitch=wolf.xRot,pitchOld=wolf.xRotO;
            boolean shadows=EntityRenderer.renderShadows;
            float viewYaw=EntityRendererDispatcher.instance.viewLerpYaw;
            GLRenderer.pushFrame();
            try {
                GLRenderer.setShader(Shaders.WORLD);
                GLRenderer.getFogState().disable();
                GLRenderer.enableState(net.minecraft.client.render.renderer.State.DEPTH_TEST);
                GLRenderer.modelM4f().translate(x,y,50f).scale(-30f,30f,30f)
                    .rotateZ((float)Math.PI).rotateY((float)(Math.PI*.75));
                Lighting.enableLight();
                GLRenderer.setLightMapStrength(0f);
                GLRenderer.modelM4f().rotateY((float)(-Math.PI*.75));
                wolf.yBodyRot=wolf.yBodyRotO=35f;
                wolf.yRot=wolf.yRotO=35f;
                wolf.xRot=wolf.xRotO=0f;
                EntityRendererDispatcher.instance.viewLerpYaw=180;
                EntityRenderer.renderShadows=false;
                GLRenderer.globalGetNormalTransformMatrix().scale(1f,1f,-1f);
                GLRenderer.setLightmapCoord2i(15,15);
                EntityRendererDispatcher.instance.renderEntityPreviewWithPosYaw(GLRenderer.getTessellator(),wolf,0,0,0,0f,1f);
            } finally {
                wolf.yBodyRot=body;wolf.yBodyRotO=bodyOld;wolf.yRot=yaw;wolf.yRotO=yawOld;
                wolf.xRot=pitch;wolf.xRotO=pitchOld;
                EntityRenderer.renderShadows=shadows;
                EntityRendererDispatcher.instance.viewLerpYaw=viewYaw;
                GLRenderer.popFrame();
                Lighting.disable();
            }
        }
        @Override public void tick(){
            if(mc.thePlayer==null||!menu.stillValid(mc.thePlayer)){mc.displayScreen(null);return;}
            super.tick();
        }
    }
}
