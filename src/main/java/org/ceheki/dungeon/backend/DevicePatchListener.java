package org.ceheki.dungeon.backend;

import java.util.List;
import org.ceheki.dungeon.backend.device.Device;

@FunctionalInterface
public interface DevicePatchListener {
    void onDevicePatch(List<Device> patchedDevices);
}
