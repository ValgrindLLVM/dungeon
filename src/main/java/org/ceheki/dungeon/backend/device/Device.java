package org.ceheki.dungeon.backend.device;

import java.util.Optional;
import net.minecraft.network.chat.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public record Device(
        Integer id, String slotId, String name, String type, JsonNode props, JsonNode slotState) {
    public Component toComponent() {
        var commonSlotState = this.getCommonSlotState();
        var enabled = Component.literal(commonSlotState.hasDevice() ? "on" : "off");
        var e =
                switch (commonSlotState.markLight()) {
                    case red -> enabled.withColor(0xFF5555);
                    case blue -> enabled.withColor(0x00AAAA);
                    case cyan -> enabled.withColor(0x55FFFF);
                    case green -> enabled.withColor(0x55FF55);
                    case purple -> enabled.withColor(0xFF55FF);
                    case yellow -> enabled.withColor(0xFFFF55);
                };

        var c =
                Component.literal("[" + this.slotId + "] ")
                        .withColor(0xAAAAAA)
                        .append(Component.literal(this.name + " ").withColor(0xffffff))
                        .append(e);

        var coyoteSlotState = this.getCoyoteSlotState();
        coyoteSlotState.ifPresent(
                css ->
                        c.append(
                                Component.literal(" (" + css.toString() + ")")
                                        .withColor(0xAAAAAA)));

        return c;
    }

    public boolean isCoyote() {
        return this.name.equals("COYOTE_020") || this.isCoyoteV3();
    }

    public boolean isCoyoteV3() {
        return this.name.equals("COYOTE_030");
    }

    public CommonSlotState getCommonSlotState() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.treeToValue(this.slotState, CommonSlotState.class);
        } catch (JacksonException e) {
            // assume it never fails lol
            return new CommonSlotState(MarkLight.yellow, false);
        }
    }

    public Optional<CoyoteProps> getCoyoteProps() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return Optional.of(mapper.treeToValue(this.props, CoyoteProps.class));
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    public Optional<CoyoteSlotState> getCoyoteSlotState() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return Optional.of(mapper.treeToValue(this.slotState, CoyoteSlotState.class));
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }
}
