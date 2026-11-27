package org.ceheki.dungeon.backend.message;

import java.util.List;
import java.util.Optional;
import org.ceheki.dungeon.backend.device.Device;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class IncomingMessage {
    public final MessageType messageType;

    private List<Device> newDevices = List.of();
    private List<String> removedDevices = List.of();

    private List<Device> patchDevices = List.of();

    private String reqId = null;

    public static Optional<IncomingMessage> parse(String json) {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        String ty = root.at("/type").asString();
        if (ty.equals("ping")) return Optional.of(new IncomingMessage(MessageType.PING));
        else if (!ty.equals("message")) return Optional.empty();

        String dataTy = root.at("/data/t").asString();
        if (dataTy.equals("resp")) {
            var m = new IncomingMessage(MessageType.MESSAGE_RESPONSE);
            m.reqId = root.at("/data/reqId").asString();
            return Optional.of(m);
        }

        String event = root.at("/data/ev").asString();
        IncomingMessage message = new IncomingMessage(MessageType.MESSAGE_EVENT);

        var tr = new TypeReference<List<Device>>() {};
        var tr_s = new TypeReference<List<String>>() {};

        switch (event) {
            case "devices.patch" -> {
                message.newDevices = mapper.treeToValue(root.at("/data/added"), tr);
                message.removedDevices = mapper.treeToValue(root.at("/data/removed"), tr_s);
            }
            case "devices.snapshot" ->
                    message.newDevices = mapper.treeToValue(root.at("/data/devices"), tr);
            case "slots.patch" ->
                    message.patchDevices = mapper.treeToValue(root.at("/data/slots"), tr);
        }

        return Optional.of(message);
    }

    private IncomingMessage(MessageType messageType) {
        this.messageType = messageType;
    }

    public boolean isPing() {
        return this.messageType == MessageType.PING;
    }

    public Optional<String> getReqId() {
        return Optional.ofNullable(this.reqId);
    }

    public List<String> getRemovedDevices() {
        return removedDevices;
    }

    public List<Device> getNewDevices() {
        return newDevices;
    }

    public List<Device> getPatchDevices() {
        return patchDevices;
    }

    public enum MessageType {
        MESSAGE_EVENT,
        MESSAGE_RESPONSE,
        PING
    }
}
