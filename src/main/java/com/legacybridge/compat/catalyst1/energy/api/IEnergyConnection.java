

package com.legacybridge.compat.catalyst1.energy.api;

import com.legacybridge.compat.catalyst1.core.util.Connection;
import com.legacybridge.compat.catalyst1.core.util.Direction;

public interface IEnergyConnection {
    boolean canConnect(Direction dir, Connection connection);
}
