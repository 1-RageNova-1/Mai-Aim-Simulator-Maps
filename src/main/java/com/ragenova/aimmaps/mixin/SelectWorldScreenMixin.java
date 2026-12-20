package com.ragenova.aimmaps.mixin;

import com.ragenova.aimmaps.screen.ImportScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectWorldScreen.class)
public abstract class SelectWorldScreenMixin {
    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T drawableElement);

    @Inject(method = "init", at = @At("TAIL"))
    private void maiAimMaps$addImportButton(CallbackInfo ci) {
        int buttonWidth = 180;
        int x = (MinecraftClient.getInstance().getWindow().getScaledWidth() - buttonWidth) / 2;
        int y = MinecraftClient.getInstance().getWindow().getScaledHeight() - 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("Import Carpet Maps"), button -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.setScreen(new ImportScreen((Screen) (Object) this));
        }).dimensions(x, y, buttonWidth, 20).build());
    }
}
