package com.oliver.erydonthemelios.client.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Explicit links to the current public help and community pages. */
final class FamilyHelpScreen extends Screen {
    private final Screen parent;

    FamilyHelpScreen(Screen parent) {
        super(Text.translatable("screen.erydon_family.help.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(300, width - 24);
        int x = (width - buttonWidth) / 2;
        int y = Math.max(40, height / 2 - 48);
        link(x, y, buttonWidth, "support", "https://www.erydon.co.uk/support");
        link(x, y + 26, buttonWidth, "community", "https://discord.gg/MaqUvVgTFm");
        link(x, y + 52, buttonWidth, "product", "https://www.erydon.co.uk/collection/themelios");
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.back"), button -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }

    private void link(int x, int y, int width, String key, String url) {
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.erydon_family.help." + key),
                button -> ConfirmLinkScreen.open(url, this, false)).dimensions(x, y, width, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xEF151820);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
