# ERYDON Themelios for Fabric 1.21.1

![ERYDON Themelios animated logo](docs/branding/themelios-logo.gif)

ERYDON Themelios provides ERYDON's compact catalogue of basic architectural shapes
for Minecraft 1.21.1.

Version 1.7.1 uses native 16x textures. The unified ERYDON Collection 32x and
64x resource packs support ERYDON Themelios, ERYDON, and Daedalon together.
Connected textures are rendered by the built-in Synapheia engine; Continuity
is neither required nor bundled.

For Minecraft 1.21.1, use Java 21, Fabric Loader 0.19.3 or newer and Fabric API
0.116.2+1.21.1 or newer. Earlier Fabric API versions lack the registry aliases
needed to load older block and item names.
Sodium and Iris are optional. Sodium 0.6 supports connected textures directly
and does not need Indium.

Version 1.7.0 introduced the 648 Tiled blocks from Themelios for Minecraft 1.20.1
to this target. Search for `tile` or `grout` to find the 12 shapes in 27 stones,
each in standard and aged finishes. Older 1.21.1 versions lack these blocks.

**Changed in 1.7.1**

Mod Menu now shows the full ERYDON Themelios logo. Open the settings to see
the animated plaque. If there is too little room or the artwork is missing,
the header shows the mod name as text.

This repository is source-available under Oliver's restricted licence. It is
not open-source software; see `LICENSE`. Source build-tool licences and
attributions are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
Publishing this source does not change those licence terms.

Source and issue tracking are available at
[erydon-mod/themelios](https://github.com/erydon-mod/themelios).
This branch targets Minecraft 1.21.1. Choose
[Minecraft 1.20.1 (`main`)](https://github.com/erydon-mod/themelios/tree/main) or
[Minecraft 1.21.1 (`codex/fabric-1.21.1`)](https://github.com/erydon-mod/themelios/tree/codex/fabric-1.21.1)
for the matching source.

## Development checks

Use Java 21 and Python 3 to run source validation without packaging a JAR:

```text
python -m pip install Pillow
bash ./gradlew --no-daemon check
bash ./gradlew --no-daemon runGameTest
```

The catalogue, search terms and help text support English, German, Spanish,
French and Japanese.

`check` verifies the catalogue, translations, loot resources, ID aliases,
inventory previews and texture packaging. Plain and patterned previews match
their native connected-texture artwork; composed metal-inlay previews retain
their dedicated artwork. `runGameTest` tests real server loot in an isolated
`build/gametest` world, including stacked quantities and a data-pack override;
it writes `build/reports/gametest/loot.xml`. The test mod is separate from
production sources and does not open player saves.

On Windows PowerShell, use `.\gradlew.bat` instead of `bash ./gradlew`.
GitHub Actions runs these same source and server checks without packaging a JAR.
To build the release JAR after validation, run:

```text
bash ./gradlew --no-daemon remapJar
```

The output is
`build/libs/themelios-fabric-mc1.21.1-compat2-1.7.1.jar`.
