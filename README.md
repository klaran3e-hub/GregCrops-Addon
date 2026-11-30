# GregCrops Addon

![GregCrops Addon: a central Crop Manager surrounded by crops on sticks](docs/media/banner-github-imagegen.png)

*Cover finished with ImageGen using a screenshot from the test world.*

[Beta releases](https://github.com/klaran3e-hub/GregCrops-Addon/releases) · [Crop catalog](docs/crops.md)

GregCrops Addon adds crop-stick breeding and automated harvesting to **GregTech CEu Modern on Minecraft 1.20.1 Forge**. Start with a few planted rows, breed new varieties, and connect your farm to a GregTech production line.

## Crops and breeding

The catalog contains **94 crop varieties**. It includes familiar crops grown on sticks, such as wheat, carrots, potatoes, beetroot, sugar cane and cocoa, alongside tomatoes, cucumbers, grapes, lemons, tea, coffee, hops, hemp, flowers, mushrooms and tree saplings.

Resource crops include Copper Cotton, Diamond Reed, Emerald Vine, Red Wheat, Oil Berries and Steeleafranks. Some varieties need a matching block below the farmland to finish growing. Many harvests can be processed into native GregTech materials or fluids.

On tilled farmland, place crop sticks and plant seeds. Put a second set of sticks on an empty block between mature parents to prepare a cross. The Cropnalyzer identifies unknown seeds and reveals **Growth, Gain and Resistance** through successive scans. Seeds in the GregCrops creative tab are identified and start at **1/1/1**.

To improve a line, scan the offspring and replant the strongest seeds. With two parents, each gene is their rounded-down average plus a random change from −2 to +2.

![Different crops growing on crop sticks](docs/media/crops-on-sticks.png)

![Resource crops on crop sticks](docs/media/resource-crops.png)

![Three stages of sugar cane on crop sticks](docs/media/sugar-cane-stages.png)

## Crop Managers

There is a Crop Manager for each voltage tier **LV, MV, HV, EV, IV, LuV, ZPM and UV**.

| Voltage | Horizontal radius | Working area |
| --- | ---: | ---: |
| LV | 5 | 11×11 |
| MV | 7 | 15×15 |
| HV | 9 | 19×19 |
| EV | 11 | 23×23 |
| IV | 13 | 27×27 |
| LuV | 15 | 31×31 |
| ZPM | 17 | 35×35 |
| UV | 19 | 39×39 |

The machine checks a square centered on itself and reaches two blocks above and below its level.

Supply GregTech EU and water, then choose how the machine tends and harvests nearby crops. Every tier uses 8 EU/t, and only while it harvests or tends crops. You can extract the harvest with an item pipe and conveyor. Each tier has its own crafting recipe and casing design.

![All eight Crop Managers in one labelled row](docs/media/crop-managers.png)

## Install and test

- Minecraft **1.20.1**, Forge **47.4.28**, Java **17**
- [GregTech CEu Modern **7.5.3**](https://www.curseforge.com/minecraft/mc-mods/gregtechceu-modern/files/7917773)
- Install the same addon and dependency on the client and server when playing multiplayer.

**0.0.1** is a beta. Report issues with the addon version, crop or machine, and steps to reproduce.

### Build from source

Place the compatible dependency jar at `dependencies/gtceu-1.20.1-7.5.3.jar` or set `-PgregTechJar=/path/to/the/jar`. Run `./gradlew build` with JDK 17.

[CurseForge project](https://www.curseforge.com/minecraft/mc-mods/gregcrops-addon) · [License and third-party notices](LICENSE.md)
