package forge;

public final class EntityTrackerInfo {
    public final NetworkMod Mod;
    public final int ID, Range, UpdateFrequency;
    public final boolean SendVelocityInfo;
    public EntityTrackerInfo(NetworkMod mod,int id,int range,int frequency,boolean velocity){
        Mod=mod;ID=id;Range=range;UpdateFrequency=frequency;SendVelocityInfo=velocity;
    }
}
