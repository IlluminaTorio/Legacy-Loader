package net.minecraft.src;

public final class EnumSkyBlock {
	public static final EnumSkyBlock Sky = new EnumSkyBlock(15);
	public static final EnumSkyBlock Block = new EnumSkyBlock(0);
	public final int defaultLightValue;

	private EnumSkyBlock(int light) {
		this.defaultLightValue = light;
	}
}
