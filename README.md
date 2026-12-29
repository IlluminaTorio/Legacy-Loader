# Legacy Loader (LL) — Alpha 0.0.1

Legacy Loader brings original Minecraft Beta 1.7.3 ModLoader and early Forge mods to Better Than Adventure! 8.0.1, preserving their original gameplay wherever possible.

## Features
- Compatibility bridges for selected older BTA, Babric/StationAPI, Beta 1.8.1 and Minecraft 1.2.5 mods.
- In-game Legacy Loader settings and compatibility reports.
- Legacy blocks, items, entities, recipes, GUIs and world generation.
- General compatibility improvements and built-in fixes for popular mods.
- Optional Too Many Blocks integration.
- BTA-style item and block descriptions.
- BTA's four armor protection types: Combat, Blast, Fire and Fall.
- Automatic BTA host-rock variants for eligible legacy ores.
- Community patch support.

## Current release
Build 860 targets BTA 8.0.1. Expanded Babric/StationAPI, legacy ModLoader/Forge and older BTA compatibility, including multiplayer and localization. Compatibility is still partial for some mods; back up worlds before updating.

## I need your help!
LL is still in alpha. Some mods may have visual or gameplay bugs, so back up your worlds. If you find a bug, please share the exact mod version, reproduction steps and relevant logs or screenshots.

## Community patches
The development kit includes the full LL source, instructions for AI coding assistants, patch-building tools and working examples.

Patches are JAR files placed in the `patches` folder next to `mods`. They can fix bugs, textures, descriptions, armor stats and more without modifying the original mod. Reviewed community patches can be integrated directly into future LL releases. Only install patches from trusted sources.

## Compatibility
Check the compatibility spreadsheet for individual mod compatibility statuses and known issues.
https://docs.google.com/spreadsheets/d/1NLfcdExAVbqLv0DKaTOyQ8dAb4c3xUbD

Built-in descriptions cover mods including IC², Aether, BuildCraft, RedPower, MineFactory, Train Mod, Mo' Creatures and many others. Armor balancing is included for IC², Aether, More Ores, Equivalent Exchange, Millénaire, Fossils & Archaeology and NetherCraft.

## Credits
The later-generation compatibility mappings use Calamus (CC0 1.0). LWJGL 2 GLU compatibility code retains its BSD license and notices. Additional third-party notices are included under `src/main/resources/META-INF/`. Legacy project icons are resolved from the installed mod archive or its own textures.

## Development
I've spent several thousand hours developing and testing LL across hundreds of builds. Yes, some of the code was generated with AI assistance.

Thank you to everyone who tests LL and contributes!
