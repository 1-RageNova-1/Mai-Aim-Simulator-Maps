# Mai Aim Simulator Maps & Kits

This repository hosts downloadable Minecraft map worlds and kits for use with the existing importer mod.

**This repository is a download/catalogue repository, not a Minecraft mod source project.** The mod is maintained separately.

## Repository layout

- `maps/` — upload your map ZIP archives here.
- `kits/` — upload your kit files/archives here.
- `catalog/maps.json` — list of downloadable maps.
- `catalog/kits.json` — list of downloadable kits.

## Adding a map

1. Upload the map archive into `maps/`.
2. Add an entry to `catalog/maps.json`:

```json
{
  "schemaVersion": 1,
  "maps": [
    {
      "id": "my-map",
      "name": "My Map",
      "description": "Description shown by the importer",
      "fileName": "my-map.zip",
      "downloadUrl": "https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/maps/my-map.zip"
    }
  ]
}
```

A map ZIP should contain a Minecraft world folder with `level.dat`.

## Adding a kit

1. Upload the kit file/archive into `kits/`.
2. Add an entry to `catalog/kits.json`:

```json
{
  "schemaVersion": 1,
  "kits": [
    {
      "id": "my-kit",
      "name": "My Kit",
      "description": "Description shown by the importer",
      "fileName": "my-kit.zip",
      "downloadUrl": "https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/kits/my-kit.zip"
    }
  ]
}
```

Keep the JSON valid and make sure each `id` is unique. Use direct HTTPS download URLs. For large archives, consider GitHub Releases instead of storing binaries in Git.

## Catalogue URLs

- Maps: https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/catalog/maps.json
- Kits: https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/catalog/kits.json
