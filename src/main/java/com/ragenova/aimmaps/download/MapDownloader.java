package com.ragenova.aimmaps.download;

import com.ragenova.aimmaps.catalog.MapEntry;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Comparator;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class MapDownloader {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private static final long MAX_ARCHIVE_BYTES = 2L * 1024 * 1024 * 1024;
    private static final long MAX_UNPACKED_BYTES = 8L * 1024 * 1024 * 1024;

    private MapDownloader() { }

    public static String downloadAndInstall(MapEntry map, Path gameDirectory) throws Exception {
        Path saves = gameDirectory.resolve("saves");
        Files.createDirectories(saves);
        Path tempRoot = gameDirectory.resolve(".mai-aim-map-import").resolve(UUID.randomUUID().toString());
        Files.createDirectories(tempRoot);
        try {
            Path archive = tempRoot.resolve("download.zip");
            download(map, archive);
            Path extracted = tempRoot.resolve("extracted");
            Files.createDirectories(extracted);
            unzipSafely(archive, extracted);

            Path world = findWorldFolder(extracted);
            if (world == null) throw new IOException("This ZIP does not contain a Minecraft world (level.dat was not found).");

            String safeName = sanitizeName(map.name());
            Path destination = uniqueDestination(saves, safeName);
            try {
                Files.move(world, destination, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveUnsupported) {
                Files.move(world, destination);
            }
            return destination.getFileName().toString();
        } finally {
            deleteTree(tempRoot);
            Path parent = tempRoot.getParent();
            if (parent != null && Files.isDirectory(parent)) {
                try (var children = Files.list(parent)) {
                    if (children.findAny().isEmpty()) Files.deleteIfExists(parent);
                }
            }
        }
    }

    private static void download(MapEntry map, Path target) throws Exception {
        URI uri = URI.create(map.downloadUrl());
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new IOException("Only HTTPS download links are allowed.");
        }
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofMinutes(5))
                .header("User-Agent", "MaiAimSimulatorMaps/1.0").GET().build();
        HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() != 200) {
            response.body().close();
            throw new IOException("Map download failed (HTTP " + response.statusCode() + ").");
        }
        try (InputStream input = response.body(); var output = Files.newOutputStream(target)) {
            byte[] buffer = new byte[8192];
            long copied = 0;
            int read;
            while ((read = input.read(buffer)) != -1) {
                copied += read;
                if (copied > MAX_ARCHIVE_BYTES) throw new IOException("Archive exceeds the 2 GiB download limit.");
                output.write(buffer, 0, read);
            }
            if (copied == 0) throw new IOException("The downloaded archive is empty.");
        }
    }

    private static void unzipSafely(Path archive, Path destination) throws IOException {
        Path root = destination.toAbsolutePath().normalize();
        long total = 0;
        int files = 0;
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(archive))) {
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while ((entry = zip.getNextEntry()) != null) {
                Path output = root.resolve(entry.getName()).normalize();
                if (!output.startsWith(root)) throw new IOException("Unsafe ZIP entry path: " + entry.getName());
                if (entry.isDirectory()) {
                    Files.createDirectories(output);
                } else {
                    Files.createDirectories(output.getParent());
                    try (var out = Files.newOutputStream(output)) {
                        int read;
                        while ((read = zip.read(buffer)) != -1) {
                            total += read;
                            if (total > MAX_UNPACKED_BYTES) throw new IOException("Unpacked archive exceeds the 8 GiB safety limit.");
                            out.write(buffer, 0, read);
                        }
                    }
                    if (++files > 100_000) throw new IOException("Archive contains too many files.");
                }
                zip.closeEntry();
            }
        }
        if (files == 0) throw new IOException("The ZIP archive is empty.");
    }

    private static Path findWorldFolder(Path extracted) throws IOException {
        try (var paths = Files.walk(extracted, 8)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equalsIgnoreCase("level.dat"))
                    .map(Path::getParent).filter(path -> path != null)
                    .findFirst().orElse(null);
        }
    }

    private static Path uniqueDestination(Path saves, String baseName) {
        Path candidate = saves.resolve(baseName);
        int suffix = 2;
        while (Files.exists(candidate)) candidate = saves.resolve(baseName + " (" + suffix++ + ")");
        return candidate;
    }

    private static String sanitizeName(String input) {
        String cleaned = input.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        if (cleaned.isBlank() || cleaned.equals(".") || cleaned.equals("..")) cleaned = "Imported Map";
        return cleaned.length() > 80 ? cleaned.substring(0, 80).trim() : cleaned;
    }

    private static void deleteTree(Path path) throws IOException {
        if (!Files.exists(path)) return;
        try (var paths = Files.walk(path)) {
            for (Path item : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(item);
        }
    }
}
