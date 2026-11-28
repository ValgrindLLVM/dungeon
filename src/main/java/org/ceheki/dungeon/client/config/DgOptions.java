package org.ceheki.dungeon.client.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

public record DgOptions(
        DgChannelOptions channelA, DgChannelOptions channelB, DgOtherOptions other) {
    public static DgOptions loadFromConfig() {
        File cfg = new File(Minecraft.getInstance().gameDirectory, "dungeon-config.json");
        var mapper = new ObjectMapper();
        if (cfg.exists()) {
            try {
                return mapper.readValue(cfg, DgOptions.class);
            } catch (JacksonException _e) {
                var _r = cfg.delete();
                return new DgOptions(
                        new DgChannelOptions(), new DgChannelOptions(), new DgOtherOptions());
            }
        }
        return new DgOptions(new DgChannelOptions(), new DgChannelOptions(), new DgOtherOptions());
    }

    public void save() {
        File cfg = new File(Minecraft.getInstance().gameDirectory, "dungeon-config.json");
        var mapper = JsonMapper.shared();
        String json = mapper.valueToTree(this).toPrettyString();
        try {
            Files.writeString(cfg.toPath(), json);
        } catch (IOException _e) {
        }
    }
}
