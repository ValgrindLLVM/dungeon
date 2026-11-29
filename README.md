# dungeon

DG-LAB 4 integration for Minecraft.

## Usage

Mod settings are located in **Options → Skin Customization → Dungeon**. Scan the QR code in the second tab, then activate your device in the third tab.

> [!NOTE]
> On some Linux systems, you may need to manually specify the server's IP address. Automatic detection may return an internal network address (e.g. Docker) instead of your local IP.
>
> Changing the IP address only affects the QR code. The server always listens on `0.0.0.0` (all network interfaces).

This mod is client-side. However, some servers (such as Hypixel) hide damage sources, so related features may not work.

## BUGS

On pre-release versions and snapshots, you may need to override the mod's `minecraft` dependency. Add the following content to `<MINECRAFT INSTANCE FOLDER>/.minecraft/config/fabric_loader_dependencies.json`:
```json
{
  "version": 1,
  "overrides": {
    "dungeon": {
      "-depends": {
        "minecraft": ""
      }
    },
    "fabric-api": {
      "-depends": {
        "minecraft": ""
      }
    }
  }
}
```

Fabric API is optional, but translations may not work without it.

## Version support

This mod targets the latest Minecraft version starting with 26.4. Since 26.4 has not been released yet, the mod currently targets its latest pre-release.

I will continue supporting **1.21.11** for a while (see the `legacy-1.21.11` branch). However, I recommend using [ViaFabric](https://modrinth.com/mod/viafabric) to play on older servers. Support for 1.21.11 is planned to end with the release of 26.4.

## AI usage

I use AI to generate the initial Java `record` definitions (but not their methods) from the protocol documentation. All such records are located in `org.ceheki.dungeon.backend.device.*`.

AI is also used for documentation and translations. If you find any translation mistakes, please open an issue or submit a pull request.

## Source code and license

The source code is available in this [GitHub repository](https://github.com/ValgrindLLVM/dungeon) and is licensed under the [MIT License](LICENSE).

The `backend` module has no Minecraft dependencies and can be used in any project, including non-Minecraft projects, without modifications.

### Profiling

The mod adds the following paths to the Minecraft profiler pie chart (`F3+1`):

| Profiler path | Description |
| --- | --- |
| `root.frame.extract.gui.screen.qrcode` | QR code rendering in the second options tab |
| `root.tick.gui.dungeon` | Update (see the update interval setting in mod options) |
| `root.tick.entities.minecraft:player.travel.dungeon_damage_commit` | Instant updates for damage tracking |
