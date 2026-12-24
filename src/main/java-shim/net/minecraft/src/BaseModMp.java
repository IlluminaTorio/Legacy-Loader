package net.minecraft.src;

public class BaseModMp extends BaseMod {
	public void onClientLogin(Object handler, Object packet, Object player) {
	}

	public String getVersion() {
		return "1.0";
	}

	public void load() {
	}

	                                       
	public int getId() {
		return Math.abs(getClass().getName().hashCode()) % 100;
	}
}
