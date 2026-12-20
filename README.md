# Mai Aim Simulator Maps

A standalone Fabric client mod for Minecraft **1.21.11** that lets you browse a map catalogue hosted in this repository and download/import worlds into your local `saves` folder.

This project is independent. Map entries and download links are managed in this repository's own `catalog/maps.json`.

## Features

- Adds an **Import Carpet Maps** button to the singleplayer world-selection screen.
- Loads the catalogue from this repository's raw GitHub URL.
- Downloads map archives over HTTPS.
- Extracts ZIP archives safely (archive path traversal is blocked).
- Finds the actual Minecraft world folder by locating `level.dat`, including when the archive has an extra wrapper folder.
- Installs worlds into `.minecraft/saves` without overwriting an existing world. Duplicate names receive a numbered suffix.
- Keeps downloads and extraction temporary files outside the saves folder and cleans them up afterward.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Java 21
- Fabric API 0.141.7+1.21.11

## Build

Open this repository in IntelliJ IDEA (or another Gradle IDE), or use an installed Gradle 9.x:

```bash
gradle build
```

The mod JAR will be in `build/libs/`.

## Add your own maps

Edit `catalog/maps.json`. Add one object inside the top-level `maps` array for each world:

```json
{
  "schemaVersion": 1,
  "maps": [
    {
      "id": "my-map",
      "name": "My Map",
      "description": "A short description shown in the importer.",
      "fileName": "my-map.zip",
      "downloadUrl": "https://example.com/my-map.zip"
    }
  ]
}
```

- `id` must be unique.
- `name` is the display name.
- `description` is optional.
- `fileName` should end in `.zip`.
- `downloadUrl` must be a direct HTTPS link to the ZIP archive.

You can host archives in GitHub Releases, another stable HTTPS file host, or this repository (prefer GitHub Releases for large archives). For a file hosted in this repository, use a raw URL such as:

`https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/maps/my-map.zip`

After editing the JSON, commit and push it to `main`. The mod fetches the catalogue when its screen opens, so users do not need a new mod JAR for catalogue updates.

## Catalogue URL

`https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/catalog/maps.json`

The catalogue is intentionally empty initially. Add your own maps when ready.

## Safety notes

Only import archives from sources you trust. The importer accepts ZIP archives, validates extracted paths, and refuses to replace existing worlds. Back up important saves before importing unfamiliar maps.

## License

MIT. See [LICENSE](LICENSE).
