# PvP Optimizer (Fabric mod, MC 1.21.11)

A custom Fabric mod with FPS optimizations and PvP quality-of-life features. This is a
**complete, buildable Gradle project** — not just loose source files.

## Features

**PvP (cosmetic/QoL only — nothing that touches knockback, hit detection, or reach):**
- Combat HUD: attack cooldown %, potion effect countdowns, average armor durability
- Hurt-flash reduction (drives vanilla's own FOV-effect setting to zero)
- Death coordinates shown on your death screen
- Shift + scroll a slot to instantly swap it into your current hotbar slot

**FPS:**
- Distance-based entity culling
- Particle throttling (extra aggressive during builds/redstone)
- Auto clouds-off + fast graphics mode

**Everything toggleable** from an in-game menu — press **Right Shift**.

## Easiest way to get a working .jar: let GitHub build it for you

You don't need Java, Gradle, or an IDE installed for this part.

1. Create a free account at https://github.com if you don't have one.
2. Create a new repository (any name, e.g. `pvp-optimizer`).
3. Upload every file/folder from this project into that repo (GitHub's web UI has an
   "Add file → Upload files" button — drag the whole extracted folder's contents in,
   keeping the folder structure intact).
4. Commit. GitHub Actions will automatically start building (check the **Actions** tab
   on your repo).
5. Once it finishes (green checkmark, a minute or two), open that workflow run and
   download the **Artifacts** zip at the bottom of the page — inside is your built
   `pvpoptimizer-1.0.0.jar`.
6. Drop that jar into your `.minecraft/mods` folder, alongside **Fabric API** (also
   needs to be in your mods folder — download it from Modrinth for MC 1.21.11).
7. Launch Minecraft with the Fabric 1.21.11 profile.

## Or build it locally (if you do want a dev setup)

Requires a JDK 21 install (e.g. Temurin 21 from https://adoptium.net).

```
./gradlew build          # produces build/libs/pvpoptimizer-1.0.0.jar
./gradlew runClient       # launches a test instance with the mod loaded
```

First run downloads Minecraft + Fabric's toolchain, takes a few minutes.

## In-game

- **Right Shift** opens the settings menu — every feature has its own on/off toggle plus
  two master switches (all PvP features / all FPS features).
- Settings save to `.minecraft/config/pvpoptimizer.json`.

## If the build fails

Two of the FPS mixins (`EntityRenderCullingMixin.java`, `ParticleThrottleMixin.java` in
`src/client/java/com/pvpoptimizer/mixin/`) hook into Minecraft's internal renderer
classes. I've left comments in those files flagging the exact method signatures to
double check — Minecraft's internal method names occasionally shift between versions,
and I wasn't able to compile-test against the real game to 100% verify them. If the
GitHub Actions build fails on one of those files, open the error log — it'll tell you
the exact line and expected signature, and it's normally a one-line fix (matching
whatever the actual method looks like in that class for 1.21.11).
