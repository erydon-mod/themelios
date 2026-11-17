package com.oliver.erydonthemelios.client.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Keeps a failed save readable at every GUI scale while preserving the parent's draft. */
final class FamilyMessageScreen extends Screen {
    private final Screen parent;
    private final Text message;

    FamilyMessageScreen(Screen parent, Text message) {
        super(parent.getTitle());
        this.parent = parent;
        this.message = message;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.back"), button -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xEF151820);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        int maxWidth = Math.min(340, width - 24);
        int y = 42;
        for (var line : textRenderer.wrapLines(message, maxWidth)) {
            context.drawTextWithShadow(textRenderer, line, (width - maxWidth) / 2, y, 0xFF9999);
            y += textRenderer.fontHeight;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public Text getNarratedTitle() {
        return title.copy().append(". ").append(message);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
