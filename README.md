# Staff X-Ray

A modern, lightweight X-Ray staff tool for Minecraft servers.
Highlight ores around players using glowing outlines — no resource packs or client mods required.

## Download links:
- [Modrinth](https://modrinth.com/plugin/staffxray)
- [CurseForge](https://www.curseforge.com/minecraft/bukkit-plugins/staff-x-ray)
- [SpigotMC](https://www.spigotmc.org/resources/staff-x-ray.134408/)

⸻

## 📌 Overview

StaffXRay is designed for moderation teams who need a clean and efficient way to detect suspicious mining behavior.

Instead of modifying blocks or using intrusive methods, the plugin uses BlockDisplay entities with colored glowing outlines that are only visible to the staff member who enabled the feature.

This ensures:
	•	No gameplay impact
	•	No visibility for other players
	•	Clean and modern visuals
	•	Fully server-side functionality

⸻

## ✨ Features
*	Select which ores to highlight
*	Simple and intuitive GUI
*	Automatic deepslate variant detection
*	Colored glow per ore type
*	Per-player visibility
*	Lightweight scheduled scanning
*	Multi-language support
*	Fully customizable messages

⸻

## ⛏ Supported Ores
* Diamond Ore (+ Deepslate)
* Emerald Ore (+ Deepslate)
* Gold Ore (+ Deepslate)
* Iron Ore (+ Deepslate)
* Copper Ore (+ Deepslate)
* Lapis Ore (+ Deepslate)
* Redstone Ore (+ Deepslate)
* Coal Ore (+ Deepslate)
* Ancient Debris

⸻

## 🎮 Command

/xray
Opens the ore selection menu.

⸻

## ⚙ Installation
1.	Download the latest release (see Download links)
2.	Place the .jar file inside your plugins/ folder.
3.	Restart your server.
4.	Configure language in config.yml if needed.

⸻

## 🌍 Configuration

Language

In config.yml:

`language: en_US`

Language files are located in:

`plugins/StaffXRay/lang/`

All messages and GUI text are fully customizable.

⸻

## 📦 Requirements
* Minecraft 1.20+
* Spigot or Paper (Paper recommended)
* Java 17+

⸻

## 🔐 Intended Usage

This plugin is made for:
* Staff teams
* Anti-cheat investigations
* Suspicious mining checks
* Server moderation

It is not intended for survival advantage or public gameplay use.

⸻

## ⚡ Performance Notes
* Scans are limited to a fixed radius
* Entities are refreshed periodically
* Designed for staff usage (not mass-player use)

For best performance:
* Use Paper
* Avoid enabling for many staff members simultaneously
* Only enable the ores you are looking for
