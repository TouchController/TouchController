# TouchController NEWS - User visible changes

## 0.3.2

- Removed alpha suffix in mod version
- Added Fabric/NeoForge 26.4 support
- Added Fabric 26.4.1 support
- Added localization for preset and layer names
- Fixed state lost when switching tabs in custom layout editor
- Fixed crash when game closing while Unix Domain Socket is used
- Refactored the condition system
- Added shield button to built-in preset

## 0.3.1-alpha17

- Fixed configuration lost because item subclasses failed to deserialize under 1.21.1 and 1.20.1
- Ignore failures when deserializing item list and layer condition in configuration

## 0.3.1-alpha16

- Fixed crash on devices supporting SDL 3 haptics
- Added JSON schema for JSON configuration
- Added filter for entity type
- Fixed slider behavior in scrolling view
- Added Forge 1.20.1 support

## 0.3.1-alpha15

- Added automatic anchor for widget
- Added support for NeoForge、Fabric 26.3
- Added support for Fabric 26.4-snapshot-3
- Fixed crash when opening vanilla chat screen on 1.21.1
- Fixed crash when mods extend CameraType (mainly Sable)
- Fixed a possible deadlock of the Android launcher's native event bridge, which could freeze the game
- Added i18n for item subclasses

## 0.3.1-alpha14

- Fixed the problem that long-press cannot be triggered on NeoForge 26.2
- Added native event bridge for Android launchers, to reduce the overhead of Unix Domain Socket
- Updated Chinese text in UI
- Show crosshair when holding spear by default

## 0.3.1-alpha13

- Fixed crashes caused by zero size scissor area on 26.2
- Only display alpha version warning dialog on first open of config screen
- Added support for NeoForge 26.2

## 0.3.1-alpha12

- Added support for Fabric 26.2

## 0.3.1-alpha11

- Fixed render issued caused by native library loading order in NeoForge 26.1.2
- Reduced block destroy delay in create mode to 7 ticks

## 0.3.1-alpha10

- Added third-party library list in about screen
- Fixed crash when running 1.21.1 NeoForge with Sable and Create together
- Added support for NeoForge 1.21.1, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2
- Fixed scrolling issues in UI
- Fixed some interfaces not filling the available space

## 0.3.1-alpha09

- Added spear into long press to use items
- Fixed HUD overlay sorting, so widgets are no longer under pumpkin head and powder snow overlay
- Fixed text layout in about tab
- Fixed behavior when clicking outside item grid
- Added support for clicking text in chat

## 0.3.1-alpha08

- Fixed crash when saving top bar config

## 0.3.1-alpha07

- Added support for 26.1.1
- Refactored packing logic, now Fabric Loader only needs one JAR for all game versions
- Added top bar customize functionality for builtin presets
- Added missing cursor icons for 1.21.10

## 0.3.1-alpha06

- Synchronized the sneak trigger in classic extended texture set with classic texture set's trigger, which requires a double tap to sneak now
- Fixed an issue where DPad texture in built-in presets with classic extended texture set turns gray instead of use active texture when pressed
- Renamed "Classic Extension" texture set to "Classic Extended"
- Added support for 1.21.10

## 0.3.1-alpha05

- Added missing native libraries

## 0.3.1-alpha04

- Added BlazeSDL platform support
- Fixed an issue where presets failed to load due to order.json errors
- Added mod runtime state switching functionality
- Increased the maximum touch sensitivity to 1800
- Added a "System" section to the settings screen
- Disabled item selection and data component selection outside the game window
- Added a break holding time setting for creative mode, defaulting to 10 ticks
- Added support for 26.1

## 0.3.1-alpha03

- Fixed the problem that item subclass not working

## 0.3.1-alpha02

- Fixed crash when rendering items

## 0.3.1-alpha01

- Added status page in config screen
- Added support for 1.21.11

## 0.2.1-beta15

- Added support for mods using Forge input events (like YSM)
- Added Taiwan traditional chinese translation (LanYun2022)
- Added better support for LWJGL3 on Forge 1.12.2 (Lessebq)

## 0.2.1-beta14

- Added Ukrainian translation (StarmanMine142)
- Added Russian translation (Xaerfly)

## 0.2.1-beta13

- Fixed layout error of built-in layout screen on narrow screens
- Added layer condition of holding items
- Reworked UI of creating and editing layer conditions
- Fixed the problem of disable crosshair option in layer settings

## 0.2.1-beta12

- Added Handsoneprin as a contributor
- Updated text from APX201
- Fixed transparency not working in some parts of custom widgets
- Added custom layer condition feature
- Changed the condition for displaying block borders to split control
- Added capture trigger for use button in presets
- Added head-turning API for launcher
- Added preset path display feature
- Added compatibility for Ixeris
- Added view movement feature for custom widget
- Moved the crosshair disabling option to presets
- Fixed the issue where touch was still possible within the GUI
- Updated textures
- Added assistance when there are no layers and presets
- Optimized the enabling logic for custom layouts
- Removed the unfinished GUI button interface

## 0.2.1-beta11

- Fixed letter case of GitHub
- Fixed loading failure on Forge with recent game versions

## 0.2.1-beta10

- Imported warning message when proxy is not connected
- Added support for 1.21.8

## 0.2.1-beta09

- Added support for 1.21.7

## 0.2.1-beta08

- Fixed support for Windows versions below 10

## 0.2.1-beta07

- Fixed overlapping of touch settings buttons with other mods in 1.20.1
- Added auto-show/hide feature for custom layout sidebar
- Added grid background for item grids
- Added basic support of for Wayland touch keyboard

## 0.2.1-beta06

- Added options for D-Pad to show backwards-left/-right buttons
- Added layer condition for selecting blocks
- Added grab trigger for custom widgets
- Added support for 1.21.6
- Added overscroll bounce effect
- Added basic support for Windows touch keyboard
- Fixed render overlap of new style DPad
- Improved buttons in chat screen
- Fixed text position of touch debug display
- Made background and content together in config screen when scrolling

## 0.2.1-beta05

- Added tip when template control is empty
- Fixed texture for backward-left direction of new style DPad
- Fixed swimming texture in new style
- Fixed active texture mismatch for DPad extra button in presets
- Fixed text of game action "Hide HUD"
- Fixed focus behavior in color picker

## 0.2.1-beta04

- Added option to open vanilla chat screen
- Fixed speed when sprinting
- Fixed render problem with touch ring and crosshair
- Fixed problem that opening vanilla chat screen pauses the game

## 0.2.1-beta03

- Added option of custom widget to widget list
- Fixed keybinding settings being dropped on Forge and NeoForge after game restart
- Fixed crash with ImmediatelyFast on 1.21.5
- Fixed problem with chest boat
- Fixed problem when renaming preset

## 0.2.1-beta02

- Added support for 1.21.5

## 0.2.1-beta01

- Redesigned the config screen
- Added warning for development versions
- Added custom widgets
- Supported to select items from creative mode inventory
- Added support for Wayland
- Added Fabric、Forge、NeoForge support for 1.21、1.20.6、1.20.4
- Added Forge、NeoForge support for 1.21.1、1.21.3、1.21.4
- Added texture sets
- Added built-in presets

## 0.1.5

- Supplemented the default item list
- Added hide HUD button
- Added player list button
- Added movement lock for controls
- Fixed aiming issues with items such as buckets and boats
- Added forward button for minecarts and adjusted the default layout accordingly
- Fixed the bug that items couldn't be dropped
