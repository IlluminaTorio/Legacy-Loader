package com.legacybridge;

public final class LegacyAngles {
    private LegacyAngles() {}

    public static float rendererYaw(float previous, float current, float fraction, float supplied) {
        if (!Float.isFinite(previous) || !Float.isFinite(current) || !Float.isFinite(fraction)) {
            return Float.isFinite(supplied) ? supplied : 0.0F;
        }
                                                                              
                                                                            
        double raw = (double) current - previous;
        double delta = raw % 360.0;
        if (delta > 180.0) delta -= 360.0;
        else if (delta < -180.0) delta += 360.0;
        if (Float.isFinite(supplied) && Math.abs(raw - delta) <= 0.01 && Math.abs(current) <= 180.0F) {
            return supplied;
        }
        return wrapLerp(fraction, previous, current);
    }

    public static float wrapLerp(float fraction, float from, float to) {
        if (!Float.isFinite(from) || !Float.isFinite(to)) {
            return Float.isFinite(from) ? (float) wrap(from) : Float.isFinite(to) ? (float) wrap(to) : 0.0F;
        }
        double t = Float.isFinite(fraction) ? Math.max(0.0, Math.min(1.0, fraction)) : 0.0;
        double delta = ((double) to - from) % 360.0;
        if (delta > 180.0) delta -= 360.0;
        else if (delta < -180.0) delta += 360.0;
        return (float) wrap(from % 360.0 + delta * t);
    }
    public static float shortestDelta(float from, float to) {
        if (!Float.isFinite(from) || !Float.isFinite(to)) return 0.0F;
        double delta = ((double) to - from) % 360.0;
        if (delta > 180.0) delta -= 360.0;
        else if (delta < -180.0) delta += 360.0;
        return (float) delta;
    }

    public static float stepToward(float from, float to, float cap) {
        if (!Float.isFinite(to)) return Float.isFinite(from) ? from : 0.0F;
        if (!Float.isFinite(from)) return (float) wrap(to);
                                                                                                     
        if (Math.abs(from) > 65536.0F) from = (float) wrap(from);
        float max = Float.isFinite(cap) ? Math.max(0.0F, cap) : 0.0F;
        float delta = shortestDelta(from, to);
        return from + Math.max(-max, Math.min(max, delta));
    }

    private static double wrap(double degrees) {
        double heading = degrees % 360.0;
        if (heading > 180.0) heading -= 360.0;
        else if (heading <= -180.0) heading += 360.0;
        return heading;
    }
}
