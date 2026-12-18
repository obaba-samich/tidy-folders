# Tidy Folders

Folders for your **worlds**, **servers** and **resource packs**, with one look and the same controls on all three
screens. Client-side mod for **Fabric, NeoForge and Forge** on **Minecraft 1.21 to 26.4**.

| Worlds | Servers (search) | Resource packs |
| --- | --- | --- |
| ![World folders](docs/screenshots/worlds.png) | ![Searching servers and folders](docs/screenshots/servers-search.png) | ![Resource pack folders with a colored folder](docs/screenshots/resource-packs.png) |

- Folders inside folders, plus sections and separators on the world and server screens
- Drag and drop entries into folders
- Folder colors, custom folder icons and item counts
- Search through every folder at once (the server screen gets a search box too)
- Reopens the folder you were last in
- Resource pack folders are real folders on disk, so they also work in your file manager
- Automatic backups of the folder files

## Install

1. Pick the file for your Minecraft version and loader from the [latest release](https://github.com/obaba-samich/tidy-folders/releases/latest)
   (or Modrinth). Files are named `tidy-folders-<version>+<minecraft>-<loader>.jar`; skip the `-sources` ones.

   | Minecraft | File | Fabric | NeoForge | Forge |
   | --- | --- | --- | --- | --- |
   | 26.4, 26.4.1 | `26.4` | ✅ | ✅ | ✅ |
   | 26.3 | `26.3` | ✅ | ✅ | ✅ |
   | 26.2 | `26.2` | ✅ | ✅ | ✅ |
   | 26.1, 26.1.1, 26.1.2 | `26.1.2` | ✅ | 26.1.2 only | 26.1.2 only |
   | 1.21.11 | `1.21.11` | ✅ | ✅ | ✅ |
   | 1.21.9, 1.21.10 | `1.21.10` | ✅ | 1.21.10 only | 1.21.10 only |
   | 1.21.6, 1.21.7, 1.21.8 | `1.21.8` | ✅ | 1.21.8 only | 1.21.8 only |
   | 1.21.5 | `1.21.5` | ✅ | ✅ | ✅ |
   | 1.21.4 | `1.21.4` | ✅ | ✅ | ✅ |
   | 1.21.2, 1.21.3 | `1.21.3` | ✅ | 1.21.3 only | 1.21.3 only |
   | 1.21, 1.21.1 | `1.21.1` | ✅ | 1.21.1 only | 1.21.1 only |

   A Fabric file covers every version in its row; NeoForge and Forge change between patch releases, so their files
   are only for the version they were built on.
   On Quilt, use the Fabric file (Quilt loads Fabric mods).
2. Put it in the `mods` folder of your game or instance.

It needs nothing else: no Fabric API, no library mods. The options are behind the sliders icon at the top right of each
screen, and in the mod list (with [Mod Menu](https://modrinth.com/mod/modmenu) on Fabric, built in on NeoForge and
Forge). It only changes your own menus, so it works on any server.

### Coming from Folders! or Organize

Tidy Folders is a merge of two mods:

- **Folders!** (Organizable Play Screens) by **Kevinthegreat**: folders, sections and separators for the world and
  server screens. https://github.com/kevinthegreat1/OrganizablePlayScreens-Fabric
- **Organize** by **Creeperkatze**: resource pack folders made from real folders inside `resourcepacks/`.
  https://github.com/creeperkatze/mc-mods/tree/main/organize

All the credit for the original work goes to them. **Remove both originals** from your mods folder before adding Tidy
Folders: it replaces them, and the game refuses to start with them together. Your folders carry over without any steps:
Tidy Folders reads the same `organizable_worlds.dat`, `organizable_servers.dat` and `resourcepacks/` folders, and
Folders!' button settings. If you go back to Folders!, your world and server folders are still there; only the extras
(colors, remembered pack folder) are ignored.

## Controls (same on every screen)

| Control | What it does |
| --- | --- |
| `←` (top left) | Up one folder, or leave the screen in the root folder. Escape does the same. |
| `←+` | Move the selected entry out to the parent folder. |
| `+` (top right) | New folder in the open folder. |
| `✎` | Edit the selected folder: name, color and icon. Pack folders can also be deleted here. |
| Options icon | Button positions and the other options. |
| `+` on a folder row | Move the selected entry into that folder. |
| Arrow on the right half of a folder icon, double-click, Enter | Open the folder. |
| Drag an entry by its name onto a folder | Move it into that folder. Dropped on `←`, it goes to the parent folder. |

Folders can go inside folders on all three screens: select a folder and use `+` on another folder, or `←+`, to move
it. A resource pack folder that holds enabled packs stays put, for the same reason as below.

Resource packs also keep Organize's shift-click on a folder icon to enable or disable every pack inside it. Enabled packs
are not moved, because moving a pack changes its id and the game would turn it off.

## Search

The search box looks through every folder, not only the open one. It finds worlds by name, servers by name or address
(the multiplayer screen gets a search box of its own), packs like vanilla does, and folders by name on all three
screens. Opening a found folder clears the search and shows that folder. Found folders can only be opened: moving,
editing and deleting happen inside the open folder, so they wait until the search is cleared.

## Remember the last folder

Each screen opens in the folder that was open last time. Worlds and servers keep this in their `.dat` files as Folders!
did; the resource pack folder is kept in `config/tidyfolders.json` and skipped if the folder is gone. The
"Remember Last Folder" button in the options turns it off for all three screens.

## Backups

Before `organizable_worlds.dat` or `organizable_servers.dat` is replaced, a copy goes to `tidyfolders_backups/` in the
game folder, named with the date and time. A new copy is made at most every 5 minutes, and only when the file changed,
so a run of quick moves doesn't push older copies out. The newest 20 copies of each file are kept, and `.dat_old` still
holds the save before the last one. To restore, close the game and copy a backup over the `.dat` file.

## Folder rows

Every folder shows how many things are directly inside it (packs, worlds or servers, and folders), with the details and
the total including nested folders in the tooltip. A folder can get a color, which tints the folder icon, or its own icon.

## Your data

- World and server folder colors are stored as an extra `color` value in the same files, which Folders! ignores.
- World and server folders are stored in `organizable_worlds.dat` and `organizable_servers.dat` in the game folder, the
  same files and format as Folders!, so existing folders show up as they were. The previous version is kept as
  `.dat_old`.
- Resource pack folders are real folders in `resourcepacks/`, like Organize. Folder icons from `icon.png` or
  `folder.json` keep working. Colors and icons picked in the game are written to the folder's `folder.json`, keeping
  anything else in it; a picked icon is copied into the folder as `folder-icon.png` without replacing any file.
  Deleting a pack folder moves what is inside to the folder above first, and does nothing if a name would clash. Moving a pack (with the buttons or by dragging) moves the real file and never replaces a file that is already there.
- Button positions are read from Folders!' `config/organizableplayscreens.json` the first time and saved to
  `config/tidyfolders.json`.

## Problems and questions

- **A world or server landed in the wrong folder.** Worlds and servers are matched to their folder by name, so a server
  renamed outside the game is looked up by its address instead. If it still ends up loose, drag it back. To undo a bigger
  mistake, restore a backup (see Backups).
- **A resource pack won't move.** Enabled packs, and folders holding them, stay where they are, because moving one
  changes its id and Minecraft would turn it off. Disable it, move it, enable it again.
- **Folder buttons are in the way of another mod's buttons.** Move them in the options (sliders icon, top right), Button
  Options or Move Buttons. With [FancyMenu](https://modrinth.com/mod/fancymenu) you can also drag, anchor or hide each
  one in its layout editor.

Found a bug? [Open an issue](https://github.com/obaba-samich/tidy-folders/issues) with your Minecraft and mod versions,
your other mods, and `logs/latest.log`.

## Building

One source tree builds every version and loader with [Stonecutter](https://stonecutter.kikugie.dev/): each target is a
project named `<minecraft>-<loader>` (see `settings.gradle.kts`), with versions in `gradle/mc/`. You need JDK 25 and
JDK 21 (Gradle can download them).

- `./gradlew build` builds everything; jars land in `versions/<target>/build/libs/`.
- `./gradlew :26.3-fabric:build` builds one target.
- `scripts/selftest.sh all` starts every target once, headless and without sound, in a throwaway game folder under
  `run/`, and runs a self-test that makes folders on all three screens and moves entries in and out (needs `xvfb-run`).
  `scripts/selftest.sh 26.3-forge` runs one.
- `scripts/dev/mixin-check.py 1.21.8 1.21.8-fabric` checks the mixins against a Minecraft version without starting
  the game (build that target once first); `scripts/dev/javap-mc` shows a Minecraft class with Mojang's names.
- `scripts/release.sh 1.3.0` releases a version: it builds everything, puts the jar in your own instance (set in
  `scripts/release.local`), then tags and pushes; GitHub Actions makes the release and uploads it to Modrinth.

## Disclosure

The merge and the new features were written with help from an AI assistant (Claude). It is tested by unit tests and an
in-game self-test on every version and loader that drives all three screens, but please report anything odd.

## License

GPL-3.0-only, see `LICENSE`.

- Copyright (C) Kevinthegreat: Folders! / Organizable Play Screens, GPL-3.0 (its mod metadata says GPL-3.0-or-later).
- Copyright (C) Creeperkatze: Organize, LGPL-3.0-only. The LGPL-3.0 is the GPL-3.0 plus extra permissions, which
  section 7 of the GPL-3.0 lets a redistributor drop, so its code is used here under the GPL-3.0. The original license
  text is in `licenses/LGPL-3.0-Organize.txt`.
- Copyright (C) 2026 obabasamich: the merge and the changes since.
