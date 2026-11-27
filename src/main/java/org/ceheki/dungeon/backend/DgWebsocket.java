package org.ceheki.dungeon.backend;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;
import org.ceheki.dungeon.backend.message.AbstractMessage;
import org.ceheki.dungeon.backend.message.IncomingMessage;
import org.ceheki.dungeon.backend.message.NoDataMessage;
import org.ceheki.dungeon.backend.message.PongMessage;
import org.java_websocket.WebSocket;
import org.java_websocket.drafts.Draft;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.exceptions.InvalidHandshakeException;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.handshake.HandshakeBuilder;
import org.java_websocket.handshake.ServerHandshakeBuilder;
import org.java_websocket.server.WebSocketServer;

public final class DgWebsocket extends WebSocketServer {
    public static String randomClientId() {
        return UUID.randomUUID().toString();
    }

    private String currentClientId = randomClientId();
    private WebSocket current_connection = null;
    private DeviceManager deviceManager = new DeviceManager();

    private final ArrayList<RequestIdListener> requestIdListeners = new ArrayList<>();
    private final ArrayList<DevicePatchListener> patchDeviceListeners = new ArrayList<>();

    public void subscribeToRequestId(RequestIdListener listener) {
        requestIdListeners.add(listener);
    }

    public void subscribeToDevicePatch(DevicePatchListener listener) {
        patchDeviceListeners.add(listener);
    }

    public DgWebsocket(int port) {
        this("0.0.0.0", port);
    }

    public DgWebsocket(String ip, int port) {
        super(
                new InetSocketAddress(ip, port),
                Collections.singletonList(new CustomConnectionDraft()));
    }

    public void send(AbstractMessage message) {
        if (this.current_connection != null)
            message.send(this.currentClientId, this.current_connection);
    }

    public boolean isConnected() {
        return this.current_connection != null;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        if (this.current_connection != null) {
            conn.close();
            return;
        }

        String[] split = handshake.getResourceDescriptor().split("tid=");
        if (split.length != 2) {
            NoDataMessage.HELLO.send(randomClientId(), conn);
            conn.close();
            return;
        }

        String tid = split[1];

        NoDataMessage.HELLO.send(this.currentClientId, conn);
        NoDataMessage.CONTROLLER_ATTACHED.send(tid, conn);
        this.current_connection = conn;
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        this.current_connection = null;
        this.currentClientId = randomClientId();
        this.deviceManager = new DeviceManager();
    }

    @Override
    public void onMessage(WebSocket conn, String rawMessage) {
        var maybeMessage = IncomingMessage.parse(rawMessage);
        if (maybeMessage.isEmpty()) return;
        var message = maybeMessage.get();
        if (message.isPing()) {
            new PongMessage().send(this.currentClientId, conn);
            return;
        }
        if (message.getReqId().isPresent()) {
            String reqId = message.getReqId().get();
            this.requestIdListeners.forEach(v -> v.onReqId(reqId));
            return;
        }
        this.deviceManager.patchDevices(message.getNewDevices());
        this.deviceManager.patchDevices(message.getPatchDevices());
        this.deviceManager.removeDevices(message.getRemovedDevices());
        if (!message.getPatchDevices().isEmpty()) {
            var devices = message.getPatchDevices();
            this.patchDeviceListeners.forEach(v -> v.onDevicePatch(devices));
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {}

    public DeviceManager getDeviceManager() {
        return deviceManager;
    }

    private static class CustomConnectionDraft extends Draft_6455 {
        @Override
        public HandshakeBuilder postProcessHandshakeResponseAsServer(
                ClientHandshake request, ServerHandshakeBuilder response)
                throws InvalidHandshakeException {
            super.postProcessHandshakeResponseAsServer(request, response);
            // Discard "close" because okhttp is insanely dumbcoded
            response.put("Connection", "Upgrade");
            return response;
        }

        @Override
        public Draft copyInstance() {
            return new CustomConnectionDraft();
        }
    }
}
