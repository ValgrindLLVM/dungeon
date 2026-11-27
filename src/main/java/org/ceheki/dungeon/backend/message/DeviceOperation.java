package org.ceheki.dungeon.backend.message;

import org.ceheki.dungeon.backend.DgWebsocket;
import org.ceheki.dungeon.backend.Waveform;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public class DeviceOperation extends AbstractMessage {
    public final String reqId = DgWebsocket.randomClientId();

    private final int opType;

    private boolean immediate = false;

    private String slotId = null;
    private int channel = 0;
    private int priority = 1;
    private int duration = -1; // -1 means do not add this to response

    private String[] v_sequence = null;
    private Integer v_intensity = null;

    public static DeviceOperation sendPulse(String[] v, int duration) {
        var d = new DeviceOperation(0);
        d.v_sequence = v;
        return d.withDuration(duration);
    }

    public static DeviceOperation sendPulse(Waveform v, int duration) {
        return sendPulse(v.v, duration);
    }

    public static DeviceOperation addIntensity(int v) {
        var d = new DeviceOperation(3);
        d.v_intensity = v;
        return d;
    }

    public static DeviceOperation setTempIntensity(int v) {
        var d = new DeviceOperation(4);
        d.v_intensity = v;
        return d;
    }

    public static DeviceOperation resetIntensity() {
        var d = new DeviceOperation(7);
        d.v_intensity = 0;
        return d;
    }

    public DeviceOperation withSlotId(String slotId) {
        this.slotId = slotId;
        return this;
    }

    public DeviceOperation withChannel(int channel) {
        if (channel == 0 || channel == 1) {
            this.channel = channel;
        }
        return this;
    }

    public DeviceOperation withPriority(int priority) {
        if (priority > 0 && priority < 3) this.priority = priority;
        return this;
    }

    public DeviceOperation withDuration(int duration) {
        if (duration >= -1) this.duration = duration;
        return this;
    }

    public DeviceOperation withoutDuration() {
        return this.withDuration(-1);
    }

    public DeviceOperation withImmediate(boolean im) {
        this.immediate = im;
        return this;
    }

    private DeviceOperation(int opType) {
        super("message");
        this.opType = opType;
    }

    @Override
    public ObjectNode getData(ObjectMapper mapper) {
        var data = mapper.createObjectNode();
        data.put("s", this.slotId);
        data.put("t", this.opType);
        data.put("c", this.channel);
        data.put("p", this.priority);
        if (this.duration != -1) data.put("d", this.duration);
        data.put("im", this.immediate);

        if (this.v_intensity != null) {
            data.put("v", this.v_intensity);
        } else if (this.v_sequence != null) {
            data.putPOJO("v", this.v_sequence);
        }

        var node = mapper.createObjectNode();
        node.put("t", "req");
        node.put("reqId", this.reqId);
        node.put("m", "device.op");
        node.set("data", data);
        return node;
    }
}
