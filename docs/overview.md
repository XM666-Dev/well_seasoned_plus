# Overview

Well Seasoned replaces Minecraft's hunger loop with direct healing and
data-driven food effects. The mod supplies the food system. Modpacks and
datapacks supply the food profiles.

## What changes

- The hunger HUD is hidden.
- Hunger, exhaustion, starvation, and hunger-based regeneration are disabled.
- Players can always sprint and eat.
- Unconfigured food restores health instead of hunger.
- Datapacks can set the healing, status effects, and preparation tier of any
  existing food item.
- Food tooltips show the final heart value and configured status effects.
- The same data works with vanilla items and items from other mods.

An unconfigured food with positive nutrition starts at half its original
nutrition value, with a minimum of one health point. Two health points equal
one heart.

On 1.21.1, changing the food component scales this base or the profile's
tier-adjusted healing by the ratio of current to original food points.
Food points are nutrition plus saturation. For example, an apple changed
from 4 nutrition and 2.4 saturation to 8 and 4.8 heals 4 points instead of 2.
The original values come from item construction, before default component
patches. With no positive baseline, each extra food point adds half a health
point. A profile that explicitly sets healing to zero always stays at zero.

With Partial Hearts' Single Row Health enabled, the held-food preview uses
the selected pixel pattern and scales health above 20 points to ten hearts.
Absorption hearts never count toward the predicted healing.

## Supported targets

| Minecraft | Mod loader | Java |
|-----------|------------|------|
| 1.20.1    | Fabric     | 17   |
| 1.20.1    | Forge      | 17   |
| 1.21.1    | Fabric     | 21   |
| 1.21.1    | NeoForge   | 21   |

Fabric requires Fabric API. All targets require Syrup Library 0.5.0 or newer,
installed separately. Install Well Seasoned and its required dependencies on
both the client and server.
