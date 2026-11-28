package org.ceheki.dungeon.client;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import org.ceheki.dungeon.backend.DevicePatchListener;
import org.ceheki.dungeon.backend.RequestIdListener;
import org.ceheki.dungeon.backend.device.ChannelState;
import org.ceheki.dungeon.backend.device.Device;
import org.ceheki.dungeon.backend.message.AbstractMessage;
import org.ceheki.dungeon.backend.message.DeviceOperation;

public class WaveformManager implements RequestIdListener, DevicePatchListener {
    private final HashMap<String, DeviceStatus> _devicesStatus = new HashMap<>();

    private DeviceStatus getDeviceStatus(String slotId) {
        return this._devicesStatus.computeIfAbsent(slotId, _e -> new DeviceStatus());
    }

    @Override
    public void onReqId(String reqId) {
        this.onDeviceReqId(reqId);
    }

    @Override
    public void onDevicePatch(List<Device> patchedDevices) {
        for (Device dev : patchedDevices) {
            if (dev.props() == null) continue;
            var hasIntensityChanged_A =
                    dev.getCoyoteProps().map(v -> v.intensityA() != null).orElse(false);
            var hasIntensityChanged_B =
                    dev.getCoyoteProps().map(v -> v.intensityB() != null).orElse(false);

            if (hasIntensityChanged_A)
                this.getDeviceStatus(dev.slotId()).pendingIntensityData_A = false;
            if (hasIntensityChanged_B)
                this.getDeviceStatus(dev.slotId()).pendingIntensityData_B = false;
        }
    }

    public void commit() {
        for (var pair : this._devicesStatus.entrySet()) {
            var dev = pair.getValue();
            if (dev.pendingIntensityMessage_A != null) {
                DungeonClient.sendMessage(dev.pendingIntensityMessage_A);
                dev.pendingIntensityMessage_A = null;
            }
            if (dev.pendingIntensityMessage_B != null) {
                DungeonClient.sendMessage(dev.pendingIntensityMessage_B);
                dev.pendingIntensityMessage_B = null;
            }
            if (dev.pendingWaveformMessage_A != null) {
                DungeonClient.sendMessage(dev.pendingWaveformMessage_A);
                dev.pendingWaveformMessage_A = null;
            }
            if (dev.pendingWaveformMessage_B != null) {
                DungeonClient.sendMessage(dev.pendingWaveformMessage_B);
                dev.pendingWaveformMessage_B = null;
            }
        }
    }

    public void punish(PunishmentSource source, double intensity) {
        this.punish(source, intensity, Integer.MAX_VALUE);
    }

    public void punish(PunishmentSource source, double intensity, int max_duration) {
        final int duration = Math.min(max_duration, source.toWaveform().duration);

        double eff_intensity_a =
                DungeonClient.options.channelA().getRange(source).normalize(intensity);
        double eff_intensity_b =
                DungeonClient.options.channelB().getRange(source).normalize(intensity);

        if (source == PunishmentSource.Heartbeat) {
            double health = (1.0 - intensity) * 20.0;
            if (health > DungeonClient.options.channelA().heartbeatStart) eff_intensity_a = 0.0;
            else
                eff_intensity_a =
                        DungeonClient.options
                                .channelA()
                                .getRange(source)
                                .normalize(
                                        1.0
                                                - health
                                                        / DungeonClient.options.channelA()
                                                                .heartbeatStart);

            if (health > DungeonClient.options.channelB().heartbeatStart) eff_intensity_b = 0.0;
            else
                eff_intensity_b =
                        DungeonClient.options
                                .channelB()
                                .getRange(source)
                                .normalize(
                                        1.0
                                                - health
                                                        / DungeonClient.options.channelB()
                                                                .heartbeatStart);
        }

        for (var device : DungeonClient.getDevices()) {
            String slotId = device.slotId();
            if (!DungeonClient.enabledDevices.contains(slotId)) continue;
            var props = device.getCoyoteProps();
            if (props.isEmpty()) continue;
            var slotState = device.getCoyoteSlotState();
            if (slotState.isEmpty()) continue;
            DeviceStatus devStatus = this.getDeviceStatus(slotId);
            boolean can_a = eff_intensity_a > 0 && devStatus.canOverridePulse(0, eff_intensity_a);
            boolean can_b = eff_intensity_b > 0 && devStatus.canOverridePulse(1, eff_intensity_b);
            if (can_a) {
                this.setDeviceChannelIntensity(slotId, 0, eff_intensity_a);
                this.pushWaveformToDevice(slotId, source, duration, 0, true);
            }
            if (can_b) {
                this.setDeviceChannelIntensity(slotId, 1, eff_intensity_b);
                this.pushWaveformToDevice(slotId, source, duration, 1, true);
            }
        }
    }

    private void onDeviceReqId(String reqId) {
        for (var e : this._devicesStatus.entrySet()) {
            String slotId = e.getKey();
            DeviceStatus devStatus = e.getValue();

            if (reqId.equals(devStatus.activePulseReqId_A)) devStatus.activePulseReqId_A = null;
            else if (reqId.equals(devStatus.activePulseReqId_B))
                devStatus.activePulseReqId_B = null;
            boolean equal_pending_a = reqId.equals(devStatus.pendingIntensityChangeReqId_A);
            if (!equal_pending_a && !reqId.equals(devStatus.pendingIntensityChangeReqId_B))
                continue;
            double eff_intensity;
            if (equal_pending_a) {
                eff_intensity = devStatus.requestedNewIntensity_A;
                devStatus.pendingIntensityChangeReqId_A = null;
                devStatus.requestedNewIntensity_A = -1.0;
            } else {
                eff_intensity = devStatus.requestedNewIntensity_B;
                devStatus.pendingIntensityChangeReqId_B = null;
                devStatus.requestedNewIntensity_B = -1.0;
            }
            if (eff_intensity < 0.0) continue;
            if (devStatus.canChangeIntensity(equal_pending_a ? 0 : 1))
                this.setDeviceChannelIntensity(slotId, equal_pending_a ? 0 : 1, eff_intensity);
        }
    }

    private void setDeviceChannelIntensity(String slotId, int channel, double intensity) {
        if (intensity < 0.0 || intensity > 1.0) {
            return;
        }

        DeviceStatus devStatus = this.getDeviceStatus(slotId);
        if (!devStatus.canChangeIntensity(channel)) {
            if (channel == 0) {
                devStatus.requestedNewIntensity_A = intensity;
                devStatus.lastSetIntensity_A = intensity;
            } else {
                devStatus.requestedNewIntensity_B = intensity;
                devStatus.lastSetIntensity_B = intensity;
            }
            return;
        }

        Optional<Device> maybe_dev =
                DungeonClient.getDevices().stream()
                        .filter(v -> v.slotId().equals(slotId))
                        .findFirst();
        if (maybe_dev.isEmpty()) return;
        Device dev = maybe_dev.get();

        int ch_curr =
                dev.getCoyoteProps()
                        .map(v -> channel == 0 ? v.intensityA() : v.intensityB())
                        .orElse(-1);

        int ch_max =
                dev.getCoyoteSlotState()
                        .map(v -> channel == 0 ? v.channelA() : v.channelB())
                        .map(ChannelState::intensityMax)
                        .orElse(-1);

        if (ch_max == -1 || ch_curr == -1) return;

        int in = (int) Math.round(ch_max * intensity);
        if (in == ch_curr) return;

        var op = DeviceOperation.addIntensity(in - ch_curr).withChannel(channel).withSlotId(slotId);
        if (channel == 0) {
            devStatus.pendingIntensityData_A = true;
            devStatus.pendingIntensityChangeReqId_A = op.reqId;
            devStatus.requestedNewIntensity_A = -1.0;
            devStatus.lastSetIntensity_A = intensity;
            devStatus.pendingIntensityMessage_A = op;
        } else {
            devStatus.pendingIntensityData_B = true;
            devStatus.pendingIntensityChangeReqId_B = op.reqId;
            devStatus.requestedNewIntensity_B = -1.0;
            devStatus.lastSetIntensity_B = intensity;
            devStatus.pendingIntensityMessage_B = op;
        }
        //        DungeonClient.sendMessage(op);
    }

    private String pushWaveformToDevice(
            String slotId, PunishmentSource source, int duration, int channel, boolean immediate) {
        DeviceStatus dev = getDeviceStatus(slotId);

        String activePulse =
                switch (channel) {
                    case 0 -> dev.activePulseReqId_A;
                    case 1 -> dev.activePulseReqId_B;
                    default -> null;
                };
        PunishmentSource prevSource =
                switch (channel) {
                    case 0 -> dev.lastPunish_A;
                    case 1 -> dev.lastPunish_B;
                    default -> null;
                };
        if (activePulse != null && prevSource == source) return null;
        if (activePulse == null || immediate) {
            var op =
                    DeviceOperation.sendPulse(source.toWaveform(), duration)
                            .withChannel(channel)
                            .withSlotId(slotId)
                            .withImmediate(immediate);
            if (channel == 0) {
                dev.activePulseReqId_A = op.reqId;
                dev.lastPunish_A = source;
                dev.pendingWaveformMessage_A = op;
            } else {
                dev.activePulseReqId_B = op.reqId;
                dev.lastPunish_B = source;
                dev.pendingWaveformMessage_B = op;
            }
            //            DungeonClient.sendMessage(op);
            return op.reqId;
        }
        return null;
    }

    private static class DeviceStatus {
        public String pendingIntensityChangeReqId_A = null;
        public String pendingIntensityChangeReqId_B = null;
        public boolean pendingIntensityData_A = false;
        public boolean pendingIntensityData_B = false;
        public double requestedNewIntensity_A = -1.0;
        public double requestedNewIntensity_B = -1.0;

        public String activePulseReqId_A = null;
        public String activePulseReqId_B = null;
        public PunishmentSource lastPunish_A = null;
        public PunishmentSource lastPunish_B = null;

        public double lastSetIntensity_A = -1.0;
        public double lastSetIntensity_B = -1.0;

        public AbstractMessage pendingIntensityMessage_A = null;
        public AbstractMessage pendingIntensityMessage_B = null;
        public AbstractMessage pendingWaveformMessage_A = null;
        public AbstractMessage pendingWaveformMessage_B = null;

        public boolean canChangeIntensity(int channel) {
            if (channel == 0) {
                return !this.pendingIntensityData_A && pendingIntensityChangeReqId_A == null;
            }
            return !this.pendingIntensityData_B && pendingIntensityChangeReqId_B == null;
        }

        public boolean canOverridePulse(int channel, double intensity) {
            return intensity > 0.0
                            && (channel == 0
                                    && (this.activePulseReqId_A == null
                                            || this.lastSetIntensity_A <= intensity))
                    || (channel == 1
                            && (this.activePulseReqId_B == null
                                    || this.lastSetIntensity_B <= intensity));
        }
    }
}
