package net.minecraft.src;

   
                                                                           
                                                               
   
public class Loc {
    public double x;
    public double y;
    public double z;

    public Loc(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

                             
    public int x() { return (int) Math.floor(x); }

                             
    public int y() { return (int) Math.floor(y); }

                             
    public int z() { return (int) Math.floor(z); }

                                                          
    public Loc[] adjacent() {
        return new Loc[]{
                new Loc(x + 1, y, z), new Loc(x - 1, y, z),
                new Loc(x, y + 1, z), new Loc(x, y - 1, z),
                new Loc(x, y, z + 1), new Loc(x, y, z - 1),
        };
    }

                                           
    public int distSimple(Loc other) {
        int dx = x() - other.x();
        int dy = y() - other.y();
        int dz = z() - other.z();
        return dx * dx + dy * dy + dz * dz;
    }

                                                  
    public int getBlock(IBlockAccess access) {
        return access.getBlockId(x(), y(), z());
    }

                                                 
    public int getMeta(IBlockAccess access) {
        return access.getBlockMetadata(x(), y(), z());
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Loc)) return false;
        Loc l = (Loc) o;
        return l.x == x && l.y == y && l.z == z;
    }

    @Override
    public int hashCode() {
        return (x() * 31 + y()) * 31 + z();
    }

    @Override
    public String toString() {
        return "Loc(" + x + "," + y + "," + z + ")";
    }
}
