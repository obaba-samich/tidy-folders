# Changelog

## 1.4.0
- Now on **every Minecraft version from 1.21 to 26.4**: added 1.21–1.21.10 and 26.1–26.1.2, and 26.4.1 on the 26.4
  file. On Fabric (and Quilt) each file covers a group of versions; on NeoForge and Forge there is a file for 1.21.1,
  1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10 and 26.1.2.
- Before 1.21.9 the folder path and the server search box sit above and below the screen title, and resource packs
  have no search (Minecraft added it in 1.21.9).

## 1.3.0
- The edit folder button (✎) has its own position in Button Options and Move Buttons, instead of always sitting
  left of the new folder button, so the buttons can be arranged without covering each other.
- Works with FancyMenu's layout editor: the folder buttons have fixed ids, so each one can be dragged, anchored and
  hidden on its own.

## 1.2.0
- Now on **NeoForge** and **Forge** as well as Fabric (and Quilt through the Fabric file).
- Now on **Minecraft 1.21.11, 26.2 and 26.4** as well as 26.3: one release, a file per version and loader.
- On NeoForge and Forge the options open from the mod list's config button.
- Before 26.3 the custom icon file picker uses the system file dialog through LWJGL's tinyfd.
- Custom folder icons are kept in memory by the mod itself, so they can still be copied and saved on 26.4.
- Fixes found while porting: the hooks no longer depend on parameter names or on injecting mid-constructor, which
  Forge's Mixin would refuse.

## 1.1.0+26.3
- Nested folders on all three screens, including resource pack folders inside folders.
- Drag an entry by its name onto a folder to move it there, or onto the back button to move it up. Pack files are moved
  safely and never replace anything.
- Folder rows show what is directly inside, with the total including nested folders in the tooltip.
- Folder colors and custom icons on all three screens; a new edit button (✎) for the selected folder. Pack folders can be
  renamed, colored, given an icon and deleted (their contents move up first).
- Search looks through every folder and finds folders too; the multiplayer screen gets a search box.
- Each screen reopens in the last open folder (resource packs too), with an option to turn it off.
- organizable_worlds.dat and organizable_servers.dat are backed up to tidyfolders_backups/ before being written.
- Worlds and servers stay in their folders after being played or edited without the mod.
- Section icons are drawn.

## 1.0.0+26.3
- Merged Folders! 1.3.3 (worlds and servers) and Organize 1.1.3 (resource packs) into one mod for Minecraft 26.3.
- One folder icon, folder row and toolbar (back, move back, new folder, options) on all three screens.
- Resource pack folders get the toolbar, a "+" button to move the selected pack in, and the folder path under the title.
