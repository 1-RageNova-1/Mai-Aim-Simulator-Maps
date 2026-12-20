package com.ragenova.aimmaps.screen;

import com.ragenova.aimmaps.catalog.MapCatalog;
import com.ragenova.aimmaps.catalog.MapEntry;
import com.ragenova.aimmaps.download.MapDownloader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public final class ImportScreen extends Screen {
    private final Screen parent;
    private String status = "Loading map catalogue...";
    private List<MapEntry> maps = List.of();
    private boolean busy;

    public ImportScreen(Screen parent) {
        super(Text.literal("Import Carpet Maps"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(10, height - 28, 80, 20).build());
        if (maps.isEmpty() && !busy && status.startsWith("Loading")) loadCatalogue();
        rebuildMapButtons();
    }

    private void loadCatalogue() {
        busy = true;
        Thread.ofVirtual().start(() -> {
            try {
                List<MapEntry> result = MapCatalog.fetch();
                MinecraftClient.getInstance().execute(() -> {
                    maps = result;
                    status = maps.isEmpty() ? "No maps yet. Add entries to catalog/maps.json in the GitHub repository." : "Select a map to download and install it.";
                    busy = false;
                    rebuildMapButtons();
                });
            } catch (Exception exception) {
                MinecraftClient.getInstance().execute(() -> {
                    status = "Could not load catalogue: " + safeMessage(exception);
                    busy = false;
                });
            }
        });
    }

    private void rebuildMapButtons() {
        clearChildren();
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(10, height - 28, 80, 20).build());
        int visible = Math.min(maps.size(), Math.max(0, (height - 105) / 27));
        for (int i = 0; i < visible; i++) {
            MapEntry map = maps.get(i);
            int y = 62 + i * 27;
            addDrawableChild(ButtonWidget.builder(Text.literal(map.name()), button -> startImport(map))
                    .dimensions(24, y, width - 48, 22).build());
        }
    }

    private void startImport(MapEntry map) {
        if (busy) return;
        busy = true;
        status = "Downloading and importing " + map.name() + "...";
        Thread.ofVirtual().start(() -> {
            try {
                String installedName = MapDownloader.downloadAndInstall(map, MinecraftClient.getInstance().runDirectory.toPath());
                MinecraftClient.getInstance().execute(() -> {
                    status = "Installed successfully: " + installedName;
                    busy = false;
                });
            } catch (Exception exception) {
                MinecraftClient.getInstance().execute(() -> {
                    status = "Import failed: " + safeMessage(exception);
                    busy = false;
                });
            }
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, 40, 0xCCCCCC);
        if (!busy && maps.isEmpty() && status.startsWith("Could not")) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("Check your internet connection and try reopening this screen."), width / 2, 58, 0xAAAAAA);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    private static String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }
}
