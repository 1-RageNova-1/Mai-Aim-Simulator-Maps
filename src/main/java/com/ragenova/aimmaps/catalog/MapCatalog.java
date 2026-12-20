package com.ragenova.aimmaps.catalog;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ragenova.aimmaps.AimMapsClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class MapCatalog {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private MapCatalog() { }

    public static List<MapEntry> fetch() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(AimMapsClient.CATALOG_URL))
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", "MaiAimSimulatorMaps/1.0")
                .GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Catalogue request failed (HTTP " + response.statusCode() + ")");
        }

        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray maps = root.getAsJsonArray("maps");
        if (maps == null) throw new IllegalStateException("Catalogue is missing its 'maps' array");

        List<MapEntry> entries = new ArrayList<>();
        for (JsonElement element : maps) {
            if (!element.isJsonObject()) continue;
            JsonObject item = element.getAsJsonObject();
            String id = string(item, "id");
            String name = string(item, "name");
            String description = optionalString(item, "description");
            String fileName = string(item, "fileName");
            String downloadUrl = string(item, "downloadUrl");
            if (id.isBlank() || name.isBlank() || fileName.isBlank()) continue;
            URI uri;
            try { uri = URI.create(downloadUrl); }
            catch (IllegalArgumentException ex) { continue; }
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) continue;
            if (!fileName.toLowerCase().endsWith(".zip")) continue;
            entries.add(new MapEntry(id, name, description, fileName, downloadUrl));
        }
        return List.copyOf(entries);
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString().trim() : "";
    }

    private static String optionalString(JsonObject object, String key) {
        return string(object, key);
    }
}
