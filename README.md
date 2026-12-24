# Immersive Weathering for NeoForge 26.1.2

Immersive Weathering adds natural weathering systems to Minecraft. Iron blocks rust. Moss spreads on stone and
bricks. Blocks crack, frost grows, and leaves fall into leaf piles. The mod also adds soil types (earthen clay, silt,
sandy dirt, permafrost and their grassy variants), sand and snow layers, icicles, soot, charred wood and more.

This version is for Minecraft 26.1.2 with NeoForge.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 or later |
| [Moonlight Lib](https://modrinth.com/mod/moonlight) | 26.1.2-4.4.5 or later |
| Java | 25 |

## Build

```sh
./gradlew build
```

The jar is in `build/libs/`.

To load the mod and all its data in a test server, run:

```sh
./gradlew runGameTestServer
```

## Release

A push to `main` makes a release when the tag `v<mod_version>` does not exist. The workflow
`.github/workflows/release.yml` builds the jar, starts the GameTest server and creates a GitHub Release with the jar.
The release notes are the section `# V<mod_version>` of `changelog.md`. To make a release, change `mod_version` in
`gradle.properties` and add its section to `changelog.md`.

## Translations

The mod has English (`en_us.json`) and French (`fr_fr.json`) texts in
`src/main/resources/assets/immersive_weathering/lang/`. Put each new text in the two files.

## Known limits

- Charred blocks ignore projectile hits.

## Credits

- Original mod: Ordana, MehVahdJukaar and Keybounce
  ([Immersive Weathering](https://modrinth.com/mod/immersive-weathering)).
- NeoForge 1.21.1 port: Succubyte
  ([Immersive Weathering: Renewed](https://modrinth.com/mod/immersive-weather-renewed)).
- NeoForge 26.1.2 port: nicolas-goyon.
- Sound credits: see [ATTRIBUTIONS](ATTRIBUTIONS).

## License

This mod is licensed under the GNU Lesser General Public License v3.0. See [LICENSE](LICENSE).

Modification notice (LGPL-3.0, section 5(a)): this version is a modified version of Immersive Weathering. It was
changed in December 2026 to run on Minecraft 26.1.2 with NeoForge. The jar includes `LICENSE` and `ATTRIBUTIONS` in
`META-INF/`.
