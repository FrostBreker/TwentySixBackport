<p align="center">
  <img src="banner.png" alt="TwentySixBackport Banner" width="100%"/>
</p>

# ❄️ TwentySixBackport

**TwentySixBackport** (`twentysix`) is a **NeoForge / Forge** mod that backports the **Minecraft Java 2026 game drops** (26.1 to 26.4) to **`1.21.1`**, **`1.20.1`**, **`1.19.2`**, **`1.18.2`**, **`1.16.5`** and **`1.12.2`**, powered by **[FrostBackportLib](https://github.com/FrostBreker/FrostBackportLib)**.

## 📦 Supported Versions

| Minecraft | Version | Loader | Java | Dependency |
| :--- | :--- | :--- | :--- | :--- |
| **1.21.1** | `1.3.2` | NeoForge 21.1.x | 21 | `FrostBackportLib 1.0.2+` |
| **1.20.1** | `1.3.1` | Forge 47.x | 17 | `FrostBackportLib 1.0.2+` |
| **1.19.2** | `1.3.1` | Forge 43.x | 17 | `FrostBackportLib 1.0.2+` |
| **1.18.2** | `1.3.1` | Forge 40.x | 17 | `FrostBackportLib 1.0.2+` |
| **1.16.5** | `1.3.1` | Forge 36.x | 8 | `FrostBackportLib 1.0.2+` |
| **1.12.2** | `1.3.1` | Forge 14.23.5.x | 8 | `FrostBackportLib 1.0.2+` |

---

## ✨ Highlights

- **Tiny Takeover** (26.1): new baby mob models and sounds, golden dandelion, trumpet note block, mob sound variants.
- **Chaos Cubed** (26.2): sulfur and cinnabar blocks, geysers, the **Sulfur Cube**, the Sulfur Caves biome, the *Bounce* disc.
- **Wilderness Bound** (26.3): poplar wood set, the Dappled Forest biome, abandoned camps and camp maps, cushions, straw bed.
- **Deep Freeze** (26.4): Ice Caves, brittle ice, ice crystals and icicles, the **Frostbite**, the Freezing effect, the *Flurry* disc.

Full list: [CHANGELOG.md](1.21.1-neoforge/CHANGELOG.md). Differences with the original drops: [PORTAGE_NOTES.md](1.21.1-neoforge/PORTAGE_NOTES.md).
Each older version lists what it leaves out in the `CHANGELOG.md` of its folder.

---

## 🔗 FrostBackport Ecosystem

| Mod | Backports | Repository |
| :--- | :--- | :--- |
| **FrostBackportLib** *(Required)* | Shared APIs, tags & config | [FrostBreker/FrostBackportLib](https://github.com/FrostBreker/FrostBackportLib) |
| **TwentySixBackport** *(this repo)* | Minecraft 26.1 to 26.4 game drops | — |
| **OneTwentyOneBackport** | Minecraft 1.21 *Tricky Trials* | [FrostBreker/OneTwentyOneBackport](https://github.com/FrostBreker/OneTwentyOneBackport) |
| **OneTwentyBackport** | Minecraft 1.20 *Trails & Tales* | [FrostBreker/OneTwentyBackport](https://github.com/FrostBreker/OneTwentyBackport) |
| **CavesAndCliffsBackport** | Minecraft 1.17 & 1.18 *Caves & Cliffs* | [FrostBreker/CavesAndCliffsBackport](https://github.com/FrostBreker/CavesAndCliffsBackport) |
| **NetherUpdate** | Minecraft 1.16 *Nether Update* | [FrostBreker/NetherUpdate-Backport-Mod](https://github.com/FrostBreker/NetherUpdate-Backport-Mod) |

---

## 🛠️ Building from Source

First build & install **FrostBackportLib** (the module of the same version) to your local Maven repository (`./gradlew publishToMavenLocal`), then:

```bash
# NeoForge 1.21.1 build (ModDevGradle) — requires JDK 21
cd 1.21.1-neoforge && ./gradlew build

# Forge 1.20.1, 1.19.2, 1.18.2 and 1.16.5 builds — requires JDK 17
./gradlew :1.20.1-forge:build :1.19.2-forge:build :1.18.2-forge:build :1.16.5-forge:build

# Forge 1.12.2 build — requires JDK 17
cd 1.12.2-forge && ./gradlew build
```

The resources of the older versions are generated, never edited by hand: `python3 tools/downport.py VERSION` for 1.20.1 to
1.16.5, then `python3 tools/convert_1122.py` for 1.12.2.

---

## 📄 License

All Rights Reserved — © 2026 **FrostBreker**. See [LICENSE](LICENSE) for details.
