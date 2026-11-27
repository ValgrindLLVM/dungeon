package org.ceheki.dungeon.backend.message;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public final class NoDataMessage extends AbstractMessage {

    public static final NoDataMessage HELLO = new NoDataMessage("hello");
    public static final NoDataMessage CONTROLLER_ATTACHED =
            new NoDataMessage("controller_attached");

    private NoDataMessage(String messageType) {
        super(messageType);
    }

    @Override
    public ObjectNode getData(ObjectMapper mapper) {
        return null;
    }
}
