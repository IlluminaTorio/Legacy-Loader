package net.minecraft.src;

import net.minecraft.client.Minecraft;


public interface FutureTickHook {
    default boolean ll$futureGameTick(float partial,Minecraft game){return false;}
    default boolean ll$futureGuiTick(float partial,Minecraft game,GuiScreen screen){return false;}
}
