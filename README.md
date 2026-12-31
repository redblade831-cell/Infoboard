# Info Board (Fabric, Minecraft 26.3)

Shows username, ping, session and total playtime, server IP and player count.
Press **H** in game to move it (drag or arrow keys, R resets, Esc saves).

## Build on GitHub
Push these files (including `.github`) to a repository, open the Actions tab, and download `infoboard-mod` from the finished run.

## Build on your PC
1. Install JDK 25.
2. Go to https://fabricmc.net/develop/template/, generate a template for 26.3 and unzip it.
3. Delete the template's `src` folder.
4. Copy everything from this zip into the template folder, replacing files.
5. In that folder run `gradlew.bat build` (Windows) or `./gradlew build` (Mac/Linux).
6. The mod is `build/libs/infoboard-1.0.0.jar` (not the `-sources` one).

## Install
Install Fabric Loader for 26.3, then put the jar and Fabric API into `.minecraft/mods`.

## Notes
- Total playtime counts from when you installed the mod, stored in `config/infoboard.json`.
- Player count is the number of entries in the server's tab list, which some servers pad or trim.
