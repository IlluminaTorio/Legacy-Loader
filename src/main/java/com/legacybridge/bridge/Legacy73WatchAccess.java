package com.legacybridge.bridge;
import java.util.Map;

public interface Legacy73WatchAccess {
    void lb$watchDefine(String token,int value);
    int lb$watchGet(String token);
    void lb$watchSet(String token,int value);
    Map<String,Integer> lb$watchSnapshot();
    boolean lb$watchApply(Map<String,Integer> values);
}
