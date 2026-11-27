package org.ceheki.dungeon.backend;

import java.util.*;
import org.ceheki.dungeon.backend.device.CoyoteProps;
import org.ceheki.dungeon.backend.device.Device;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public class DeviceManager {

    private final List<Device> devices = new ArrayList<>();

    public List<Device> getDevices() {
        return List.copyOf(devices);
    }

    public void patchDeviceChannelIntensityBySlotId(
            String slotId, boolean channel_a, int intensity) {
        CoyoteProps props =
                new CoyoteProps(
                        null,
                        null,
                        null,
                        channel_a ? intensity : null,
                        channel_a ? null : intensity,
                        null,
                        null,
                        null,
                        null);
        var mapper = JsonMapper.shared();
        JsonNode propsJson = mapper.valueToTree(props);
        Device dev = new Device(null, slotId, null, null, propsJson, null);
        this.patchDevices(List.of(dev));
    }

    public void patchDevices(List<Device> patches) {
        if (patches == null || patches.isEmpty()) {
            return;
        }

        for (Device patch : patches) {
            if (patch == null || patch.slotId() == null) {
                continue;
            }

            int index = findDeviceIndex(patch.slotId());

            if (index == -1) {
                devices.add(patch);
            } else {
                devices.set(index, mergeDevice(devices.get(index), patch));
            }
        }
    }

    public void removeDevices(List<String> slotIds) {
        if (slotIds == null || slotIds.isEmpty()) {
            return;
        }

        Set<String> ids = Set.copyOf(slotIds.stream().filter(Objects::nonNull).toList());

        devices.removeIf(device -> ids.contains(device.slotId()));
    }

    private int findDeviceIndex(String slotId) {
        for (int i = 0; i < devices.size(); i++) {
            if (Objects.equals(devices.get(i).slotId(), slotId)) {
                return i;
            }
        }

        return -1;
    }

    private Device mergeDevice(Device current, Device patch) {
        return new Device(
                patch.id() != null ? patch.id() : current.id(),
                patch.slotId(),
                patch.name() != null ? patch.name() : current.name(),
                patch.type() != null ? patch.type() : current.type(),
                mergeJson(current.props(), patch.props()),
                mergeJson(current.slotState(), patch.slotState()));
    }

    private JsonNode mergeJson(JsonNode current, JsonNode patch) {
        if (patch == null) {
            return current;
        }

        if (current == null || !current.isObject() || !patch.isObject()) {
            return patch.deepCopy();
        }

        ObjectNode result = ((ObjectNode) current).deepCopy();

        for (Map.Entry<String, JsonNode> field : patch.properties()) {
            String key = field.getKey();
            JsonNode patchValue = field.getValue();
            JsonNode currentValue = result.get(key);

            if (patchValue.isObject() && currentValue != null && currentValue.isObject()) {
                result.set(key, mergeJson(currentValue, patchValue));
            } else {
                result.set(key, patchValue.deepCopy());
            }
        }

        return result;
    }
}
