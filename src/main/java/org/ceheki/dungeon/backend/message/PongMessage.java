package org.ceheki.dungeon.backend.message;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public final class PongMessage extends AbstractMessage {
    public PongMessage() {
        super("pong");
    }

    @Override
    public void onSend(ObjectNode rootNode) {
        rootNode.put("ts", System.currentTimeMillis());
    }

    @Override
    public ObjectNode getData(ObjectMapper mapper) {
        return null;
    }
}
