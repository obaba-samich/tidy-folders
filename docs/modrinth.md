Folders for your **worlds**, **servers** and **resource packs**, with one look and the same controls on all three
screens. Client-side, for **Fabric, Quilt, NeoForge and Forge** on **Minecraft 1.21.11, 26.2, 26.3 and 26.4**.

![World folders](https://raw.githubusercontent.com/obaba-samich/tidy-folders/main/docs/screenshots/worlds.png)

## Features

- Folders inside folders, plus sections and separators on the world and server screens
- Drag and drop entries into folders, or onto the back button to move them up
- Folder colors, custom folder icons and item counts
- Search through every folder at once (the server screen gets a search box too)
- Reopens the folder you were last in
- Resource pack folders are real folders on disk, so they also work in your file manager
- Automatic backups of the folder files

It only changes your own menus, so it works on any server. Nothing else is needed: no Fabric API, no library mods.
The options are behind the sliders icon at the top right of each screen, and in the mod list (Mod Menu on Fabric,
built in on NeoForge and Forge).

## Coming from Folders! or Organize

Tidy Folders merges two mods into one:

- **Folders!** (Organizable Play Screens) by **Kevinthegreat**: world and server folders.
- **Organize** by **Creeperkatze**: resource pack folders.

All credit for the original work goes to them. **Remove both** before adding Tidy Folders; the game won't start with
them together. Your folders carry over with no steps: Tidy Folders reads the same `organizable_worlds.dat`,
`organizable_servers.dat` and `resourcepacks/` folders.

## Links

- Source, README and issues: https://github.com/obaba-samich/tidy-folders
- Bug? Open an issue with your Minecraft and mod versions, other mods, and `logs/latest.log`.

## Disclosure

The merge and new features were written with help from an AI assistant (Claude). Every version and loader is tested
in-game by a self-test that drives all three screens, but please report anything odd.

License: GPL-3.0-only.
