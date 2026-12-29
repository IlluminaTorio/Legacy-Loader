package com.legacybridge.compat.catalyst1;

public final class CatalystEnergy {private CatalystEnergy(){} public static double map(double value,double fromStart,double fromEnd,double toStart,double toEnd){if(Math.abs(fromEnd-fromStart)<1e-12)throw new ArithmeticException("Division by 0");return ((toEnd-toStart)/(fromEnd-fromStart))*(value-fromStart)+toStart;}}
