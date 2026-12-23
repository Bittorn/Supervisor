
# Supervisor

A cross-loader server-side utility & management mod designed for Fabric/Neoforge 1.21.1

Originally designed for the [Shaymin Cobblemon modded Minecraft server](https://windtempos.com/shaymin), this mod is evolving to be a general-purpose management and permissions mod
with extensive customisation options.

## Credits
Massively inspired by (if not directly backporting) [Censorship](https://github.com/Ran-Mewo/Censorship), licensed under LGPL 3.0

/playtime formatting taken from [Playtime Command](https://github.com/SpoonySimone/PlaytimeCommand), licensed under GPL 3.0

Mod made with [Stonecutter](https://stonecutter.kikugie.dev/)

## To-do
- ban message matches should have colours based on their severity
- ban message should be formatted differently if attempting to rejoin server
- discord webhook should not temporarily freeze operations - move to different thread
- commands and ban messages should not be output verbosely to console
- chat logging
- move web api to separate thread
- refactor SeenHandler to not use global SERVER var
