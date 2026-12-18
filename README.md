# Tidy Folders

Folders for your **worlds**, **servers** and **resource packs**, with the same look and controls on all three
screens. Client-side, for **Fabric, Quilt, NeoForge and Forge** on **Minecraft 1.21 to 26.4**.

| Worlds | Servers (search) | Resource packs |
| --- | --- | --- |
| ![World folders](docs/screenshots/worlds.png) | ![Searching servers and folders](docs/screenshots/servers-search.png) | ![Resource pack folders with a colored folder](docs/screenshots/resource-packs.png) |

- Folders inside folders, plus sections and separators for worlds and servers
- Drag and drop into folders
- Folder colors, custom icons and item counts
- Search through every folder at once (servers get a search box too)
- Reopens the folder you were last in
- Pack folders are real folders on disk
- Automatic backups

No other mods needed. It only changes your own menus, so it works on any server.

## Install

Download the file for your Minecraft version and loader from [Modrinth](https://modrinth.com/mod/tidy-folders) or the
[latest release](https://github.com/obaba-samich/tidy-folders/releases/latest), and put it in your `mods` folder.
On Quilt, use the Fabric file.

| Minecraft | Fabric / Quilt | NeoForge and Forge |
| --- | --- | --- |
| 26.4, 26.4.1 | ✅ | ✅ |
| 26.3, 26.2 | ✅ | ✅ |
| 26.1 – 26.1.2 | ✅ | 26.1.2 |
| 1.21.11 | ✅ | ✅ |
| 1.21.9 – 1.21.10 | ✅ | 1.21.10 |
| 1.21.6 – 1.21.8 | ✅ | 1.21.8 |
| 1.21.5, 1.21.4 | ✅ | ✅ |
| 1.21.2 – 1.21.3 | ✅ | 1.21.3 |
| 1.21 – 1.21.1 | ✅ | 1.21.1 |

### Coming from Folders! or Organize

Tidy Folders merges **Folders!** (Organizable Play Screens) by **Kevinthegreat** and **Organize** by
**Creeperkatze**; all credit for the original work goes to them. **Remove both** before installing: the game won't
start with them together. Your folders carry over on their own, and Folders! can still read them if you go back.

## Controls

| Control | What it does |
| --- | --- |
| `←` | Up one folder (or leave the screen). Escape does the same. |
| `←+` | Move the selected entry up one folder. |
| `+` | New folder. |
| `✎` | Edit the selected folder: name, color, icon (pack folders can be deleted here). |
| ⚙ | Options: button positions, remember last folder, and more. Also in the mod list. |
| `+` on a folder row | Move the selected entry into that folder. |
| Drag an entry onto a folder | Move it in. Drop it on `←` to move it up. |
| Double-click, Enter, or the arrow on a folder icon | Open the folder. |
| Shift-click a pack folder's icon | Turn every pack inside it on or off. |

The buttons can be moved in the options, or dragged, anchored and hidden in
[FancyMenu](https://modrinth.com/mod/fancymenu)'s layout editor.

## Good to know

- **Search** looks through every folder. Opening a found folder clears the search; moving and editing wait until
  the search is cleared. Before Minecraft 1.21.9 the resource pack screen has no search box.
- **Enabled packs don't move**, nor do folders holding them: moving a pack changes its id and Minecraft would turn it
  off. Disable it, move it, enable it again.
- **Backups:** before the world or server folder file changes, a copy goes to `tidyfolders_backups/` (at most every
  5 minutes, newest 20 kept). To undo a mistake, close the game and copy a backup over the `.dat` file.
- **Where things are saved:** world and server folders in `organizable_worlds.dat` / `organizable_servers.dat` (same
  format as Folders!), pack folders as real folders in `resourcepacks/` (colors and icons in their `folder.json`),
  options in `config/tidyfolders.json`. Moving a pack never replaces an existing file.
- **A world or server in the wrong folder?** They're matched by name (servers also by address). Drag it back, or
  restore a backup.

Found a bug? [Open an issue](https://github.com/obaba-samich/tidy-folders/issues) with your Minecraft and mod
versions, your other mods, and `logs/latest.log`.

## Building

One source tree builds every version and loader with [Stonecutter](https://stonecutter.kikugie.dev/). Targets are
named `<minecraft>-<loader>` (list in `settings.gradle.kts`, versions in `gradle/mc/`). Needs JDK 21 and 25.

| Command | Does |
| --- | --- |
| `./gradlew build` | Builds every target; jars in `versions/<target>/build/libs/`. |
| `./gradlew :26.4-fabric:build` | Builds one target. |
| `scripts/selftest.sh all` (or targets) | Starts the game hidden and silent in `run/<target>/` and runs an in-game test of all three screens. Needs `xvfb-run`. |
| `scripts/dev/mixin-check.py <mc> <target>` | Checks the mixins against a Minecraft version without starting it. |
| `scripts/release.sh <version>` | Builds, installs into your own instance (`scripts/release.local`), tags and pushes; CI publishes to GitHub and Modrinth. |

CI builds every target and self-tests 26.2 and 1.21.1 on each push. 26.3 and newer can't render on GitHub's
machines, so they are self-tested locally before each release.

## Disclosure

The merge and the new features were written with help from an AI assistant (Claude). Every version and loader is
tested in-game by a self-test that drives all three screens, but please report anything odd.

## License

GPL-3.0-only, see `LICENSE`.

- Folders! / Organizable Play Screens © Kevinthegreat, GPL-3.0:
  [source](https://github.com/kevinthegreat1/OrganizablePlayScreens-Fabric)
- Organize © Creeperkatze, LGPL-3.0-only, used here under the GPL-3.0 as its section 7 allows (original license in
  `licenses/LGPL-3.0-Organize.txt`): [source](https://github.com/creeperkatze/mc-mods/tree/main/organize)
- The merge and changes since © 2026 obabasamich
