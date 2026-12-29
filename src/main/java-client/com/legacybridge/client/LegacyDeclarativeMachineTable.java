package com.legacybridge.client;

import net.minecraft.core.item.Item;
import java.util.List;
import com.legacybridge.bridge.LegacyDeclarativeMachineTable.Entry;

final class LegacyDeclarativeMachineTable {
    private LegacyDeclarativeMachineTable(){}
    static List<Entry> read(Class<?> table,Class<?> sourceBlocks,Class<?> sourceItems,String countOutputField)throws Exception {
        return com.legacybridge.bridge.LegacyDeclarativeMachineTable.read(table,sourceBlocks,sourceItems,countOutputField);
    }
    static boolean registered(Item i){return com.legacybridge.bridge.LegacyDeclarativeMachineTable.registered(i);}
}
