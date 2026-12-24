package net.minecraft.src;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.core.world.noise.ImprovedPerlinNoise;

                                                                                         
public class NoiseGeneratorOctaves {
    private final ImprovedPerlinNoise[] octaves;
    public NoiseGeneratorOctaves() { this(new Random(0), 1); }
    public NoiseGeneratorOctaves(Random random, int count) {
        octaves = new ImprovedPerlinNoise[count];
        for (int i = 0; i < count; ++i) octaves[i] = new ImprovedPerlinNoise(random, ImprovedPerlinNoise.LegacyNoiseType.BETA);
    }
    public double[] generateNoiseOctaves(double[] out, double x, double y, double z, int nx, int ny, int nz, double dx, double dy, double dz) {
        int n = nx*ny*nz;
        if(out == null || out.length != n) out = new double[n]; else Arrays.fill(out,0);
        double f = 1;
        for(var octave : octaves) {
            octave.addRegion(out,x,y,z,nx,ny,nz,dx*f,dy*f,dz*f,1/f);
            f *= .5;
        }
        return out;
    }
    public double[] generateNoiseOctaves(double[] out, int x, int z, int nx, int nz, double dx, double dz) {
        return generateNoiseOctaves(out, x,10,z,nx,1,nz,dx,1,dz);
    }
    public double[] func_4109_a(double[] out,int x,int z,int nx,int nz,double dx,double dz,double ignored) {
        return generateNoiseOctaves(out,x,z,nx,nz,dx,dz);
    }
    public double func_806_a(double x,double z) {
        double f=1,v=0;
        for(var octave:octaves) {v+=octave.getValue(x*f,z*f)/f;f*=.5;}
        return v;
    }
}
