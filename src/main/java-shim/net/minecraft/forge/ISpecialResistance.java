package forge;

public interface ISpecialResistance {
	float getSpecialExplosionResistance(net.minecraft.core.world.World world, int x, int y, int z,
		double explosionX, double explosionY, double explosionZ, Object entity);
}
