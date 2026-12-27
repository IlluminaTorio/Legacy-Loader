package com.legacybridge.client;
import java.util.List;import net.minecraft.client.gui.chat.ScreenChat;import net.minecraft.client.gui.hud.component.HudComponents;import net.minecraft.core.util.collection.Pair;


public final class LegacyEarlyChatApi {
    private LegacyEarlyChatApi(){}
    private static int clamp(int x,int max){return Math.max(0,Math.min(x,max));}
    private static int end(List<Integer> lines,int row,int length){return row+1<lines.size()?clamp(lines.get(row+1),length):length;}
    public static void drawSelection(ScreenChat chat,List<Integer> lines,Pair<?,?> range,int x,int y,int color){
        if(range==null||!(range.getLeft() instanceof Integer a)||!(range.getRight() instanceof Integer b)||lines==null)return;
        String text=chat.getText();int length=text.length(),from=clamp(Math.min(a,b),length),to=clamp(Math.max(a,b),length);if(from==to)return;
        for(int row=0;row<lines.size();row++){int start=clamp(lines.get(row),length),stop=end(lines,row,length),lo=Math.max(start,from),hi=Math.min(stop,to);if(lo>=hi)continue;int left=x+16+(int)Math.ceil(chat.fontRenderer.stringWidthDouble(text.substring(start,lo))),right=x+16+(int)Math.ceil(chat.fontRenderer.stringWidthDouble(text.substring(start,hi)));if(right>left)chat.drawRect(left,y+1+row*10,right,y+11+row*10,color);}
    }
    public static int cursorAt(ScreenChat chat,List<Integer> lines,int mx,int my,int button){
        if(button!=0||lines==null||lines.isEmpty())return -1;var input=HudComponents.CHAT_INPUT;int ax=input.getLayout().getComponentX(input,chat.width),ay=input.getLayout().getComponentY(input,chat.height);float scale=input.getScale();if(!(scale>0)||!Float.isFinite(scale))return -1;int x=Math.round((mx-ax)/scale),y=Math.round((my-ay)/scale);if(x<14||x>=input.getBaseXSize()||y<1||y>=input.getBoxHeight()-1)return -1;
        int row=Math.min(lines.size()-1,Math.max(0,(y-1)/10));String text=chat.getText();int length=text.length(),start=clamp(lines.get(row),length),stop=end(lines,row,length);if(stop<start)return -1;double target=x-16,prior=0;if(target<=0)return start;
        for(int i=start;i<stop;){int next=i+Character.charCount(text.codePointAt(i));if(text.charAt(i)=='§'&&i+1<stop)next=i+2;next=Math.min(next,stop);double width=chat.fontRenderer.stringWidthDouble(text.substring(start,next));if(target<(prior+width)/2)return i;prior=width;i=next;}return stop;
    }
}
