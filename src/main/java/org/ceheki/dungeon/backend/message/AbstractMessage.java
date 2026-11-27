package org.ceheki.dungeon.backend.message;

import org.java_websocket.WebSocket;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public abstract class AbstractMessage {
    public final String messageType;

    public AbstractMessage(String messageType) {
        this.messageType = messageType;
    }

    public abstract ObjectNode getData(ObjectMapper mapper);

    public void onSend(ObjectNode rootNode) {}

    public final void send(String clientId, WebSocket conn) {
        ObjectMapper mapper = new ObjectMapper();

        ObjectNode root = mapper.createObjectNode();
        root.put("type", this.messageType);
        root.put("clientId", clientId);

        ObjectNode payload = this.getData(mapper);
        if (payload != null) {
            root.set("data", payload);
        }

        String raw = root.toString();
        conn.send(raw);
    }
}
