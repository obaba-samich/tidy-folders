# Tidy Folders

Folders for your **worlds**, **servers** and **resource packs**, with one look and the same controls on all three
screens. Client-side Fabric mod for Minecraft 26.3.

Tidy Folders is a merge of two mods:

- **Folders!** (Organizable Play Screens) by **Kevinthegreat**: folders, sections and separators for the world and
  server screens. https://github.com/kevinthegreat1/OrganizablePlayScreens-Fabric
- **Organize** by **Creeperkatze**: resource pack folders made from real folders inside `resourcepacks/`.
  https://github.com/creeperkatze/mc-mods/tree/main/organize

All the credit for the original work goes to them. Don't install either original mod alongside this one: Tidy Folders
replaces both, and Fabric refuses to start with them together.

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

## Building

JDK 25, then `./gradlew build`. The jar is in `build/libs/`. `./gradlew runClientGameTest` runs the in-game test of all
three screens in a throwaway instance under `build/run/`.

## License

GPL-3.0-only, see `LICENSE`.

- Copyright (C) Kevinthegreat: Folders! / Organizable Play Screens, GPL-3.0 (its mod metadata says GPL-3.0-or-later).
- Copyright (C) Creeperkatze: Organize, LGPL-3.0-only. The LGPL-3.0 is the GPL-3.0 plus extra permissions, which
  section 7 of the GPL-3.0 lets a redistributor drop, so its code is used here under the GPL-3.0. The original license
  text is in `licenses/LGPL-3.0-Organize.txt`.
- Copyright (C) 2026 obabasamich: the merge and the changes since.
