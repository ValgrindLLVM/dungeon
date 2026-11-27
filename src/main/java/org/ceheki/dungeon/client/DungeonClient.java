package org.ceheki.dungeon.client;

import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.level.Level;
import org.ceheki.dungeon.backend.DgWebsocket;
import org.ceheki.dungeon.backend.device.Device;
import org.ceheki.dungeon.backend.message.AbstractMessage;
import org.ceheki.dungeon.client.config.DgOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DungeonClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("dungeon");

    private static DgWebsocket websocket = new DgWebsocket(0);
    private static Thread websocketThread;

    public static List<Device> getDevices() {
        return websocket.getDeviceManager().getDevices();
    }

    public static HashSet<String> enabledDevices = new HashSet<>();

    public static DgOptions options;

    public static final WaveformManager wfManager = new WaveformManager();

    public static void sendMessage(AbstractMessage msg) {
        websocket.send(msg);
    }

    public static int getCurrentPort() {
        return websocket.getPort();
    }

    public static boolean isConnected() {
        return websocket.isConnected();
    }

    @Override
    public void onInitializeClient() {
        options = DgOptions.loadFromConfig();

        websocket.subscribeToRequestId(wfManager);
        websocket.subscribeToDevicePatch(wfManager);

        websocketThread = new Thread(websocket::start);
        websocketThread.start();
    }

    private static int _inWrongDimTicks = 0;
    private static int _onPeriodTicks = 0;

    public static void onPeriod() {
        var profiler = Profiler.get();
        profiler.push("dungeon");

        var player = Minecraft.getInstance().player;
        if (player == null) return;

        _onPeriodTicks += 1;
        int i = _onPeriodTicks % options.other().updateInterval;
        if (i == 0) {
            // get health
            profiler.push("health");
            double health = player.getHealth();
            if (health < 20.0 && health > 0.0) {
                wfManager.punish(PunishmentSource.Heartbeat, 1 - health / 20.0);
            }
            profiler.pop();
            // get dimension
            profiler.push("dimension");
            var dim = player.level().dimension();
            if (dim == Level.OVERWORLD) {
                _inWrongDimTicks = 0;
            } else {
                _inWrongDimTicks += 1;
                final double max_time = options.other().fasterEnvironmentPunish ? 9000.0 : 18000.0;
                wfManager.punish(
                        PunishmentSource.Environment,
                        Math.min(
                                (_inWrongDimTicks * options.other().updateInterval) / max_time,
                                1.0));
            }
            profiler.pop();
            // get speed
            profiler.push("velocity");
            double dx = player.getX() - player.xOld;
            double dy = player.getY() - player.yOld;
            double dz = player.getZ() - player.zOld;
            double blocksPerTick = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (!options.other().morePunishForVelocity && blocksPerTick > 1.0)
                wfManager.punish(
                        PunishmentSource.Velocity, Math.min((blocksPerTick - 1.0) / 2.5, 1.0));
            else if (options.other().morePunishForVelocity && blocksPerTick > 0.7)
                wfManager.punish(
                        PunishmentSource.Velocity, Math.min((blocksPerTick - 0.7) / 2.3, 1.0));
            profiler.pop();
            // get location
            profiler.push("location");
            double playerY = player.getY();
            if (options.other().lessPunishForAltitude && playerY > 200.0)
                wfManager.punish(
                        PunishmentSource.Altitude, Math.min(1.0, (playerY - 200.0) / 127.0));
            else if (!options.other().lessPunishForAltitude && playerY > 127.0)
                wfManager.punish(
                        PunishmentSource.Altitude, Math.min(1.0, (playerY - 127.0) / 127.0));
            profiler.pop();
            // send messages
            profiler.push("commit");
            wfManager.commit();
            profiler.pop();
        }
        profiler.pop();
    }
}
