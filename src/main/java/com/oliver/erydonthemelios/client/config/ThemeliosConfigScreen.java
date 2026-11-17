package com.oliver.erydonthemelios.client.config;

import com.oliver.erydonthemelios.ErydonThemelios;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import java.io.IOException;

/** Small client-only page. Drafts survive resize/navigation and are applied only by Save. */
public final class ThemeliosConfigScreen extends Screen {
    private final Screen parent;
    private final ConfigScreenFactory<?> erydon = ErydonSettingsBridge.find();
    private boolean notice = true;
    private Text error;
    private int infoY;
    private int ownershipY;

    public ThemeliosConfigScreen(Screen parent) {
        super(Text.translatable("screen.themelios.config.title"));
        this.parent = parent;
        try {
            notice = FamilyClientOptions.readNotice();
        } catch (IOException failure) {
            ErydonThemelios.LOGGER.warn("Could not open ERYDON family client preferences", failure);
            error = Text.translatable("screen.erydon_family.config.load_failed");
        }
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(340, width - 24);
        int left = (width - buttonWidth) / 2;
        infoY = 30;
        ownershipY = infoY + textRenderer.wrapLines(assetInfo(), buttonWidth).size() * textRenderer.fontHeight + 6;
        int y = ownershipY + textRenderer.wrapLines(ownership(), buttonWidth).size() * textRenderer.fontHeight + 6;
        ButtonWidget shared = addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.erydon_family.config.open_erydon"), button -> openErydon())
                .dimensions(left, y, buttonWidth, 20).build());
        shared.active = erydon != null;
        shared.setTooltip(Tooltip.of(Text.translatable("screen.erydon_family.config.shared_help")));
        y += 22;
        addDrawableChild(ButtonWidget.builder(noticeLabel(), button -> {
            notice = !notice;
            button.setMessage(noticeLabel());
        }).dimensions(left, y, buttonWidth, 20).tooltip(Tooltip.of(
                Text.translatable("screen.erydon_family.config.notice_help"))).build());
        int half = (buttonWidth - 8) / 2;
        y += 22;
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.erydon_family.pack.button"),
                button -> { if (client != null) client.setScreen(new CollectionPackStatusScreen(this)); })
                .dimensions(left, y, half, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.erydon_family.help.title"),
                button -> { if (client != null) client.setScreen(new FamilyHelpScreen(this)); })
                .dimensions(left + half + 8, y, half, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.erydon_family.config.save"),
                button -> save()).dimensions(left, height - 28, half, 20).build());
        addDrawableChild(ButtonWidget.builder(ScreenTexts.CANCEL, button -> close())
                .dimensions(left + half + 8, height - 28, half, 20).build());
    }

    private Text assetInfo() {
        String generation = FabricLoader.getInstance().getModContainer("themelios")
                .map(mod -> mod.getMetadata().getCustomValue("erydon:family_compatibility_generation"))
                .map(value -> Integer.toString(value.getAsNumber().intValue())).orElse("?");
        return Text.translatable("screen.erydon_family.config.assets", generation);
    }

    private Text ownership() {
        return Text.translatable(erydon == null ? "screen.erydon_family.config.standalone"
                : "screen.erydon_family.config.shared");
    }

    private Text noticeLabel() {
        return Text.translatable("screen.erydon_family.config.notice",
                notice ? ScreenTexts.ON : ScreenTexts.OFF);
    }

    private void openErydon() {
        if (client == null || erydon == null) return;
        try {
            Screen screen = erydon.create(this);
            if (screen == null) throw new IllegalStateException("ERYDON returned no settings screen");
            client.setScreen(screen);
        } catch (RuntimeException | LinkageError failure) {
            ErydonThemelios.LOGGER.warn("Could not open ERYDON settings", failure);
            showError(Text.translatable("screen.erydon_family.config.open_failed"));
        }
    }

    private void save() {
        try {
            FamilyClientOptions.saveNotice(notice);
            close();
        } catch (IOException failure) {
            ErydonThemelios.LOGGER.warn("Could not save ERYDON family client preferences", failure);
            showError(Text.translatable("screen.erydon_family.config.save_failed"));
        }
    }

    private void showError(Text message) {
        if (client != null) client.setScreen(new FamilyMessageScreen(this, message));
        else error = message;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xEF151820);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        int contentWidth = Math.min(340, width - 24);
        drawWrapped(context, assetInfo(), infoY, contentWidth, 0xBFC8D8);
        drawWrapped(context, ownership(), ownershipY, contentWidth, 0xBFC8D8);
        if (error != null) drawWrapped(context, error, height - 55, contentWidth, 0xFF8888);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawWrapped(DrawContext context, Text text, int y, int maxWidth, int color) {
        int x = (width - maxWidth) / 2;
        for (var line : textRenderer.wrapLines(text, maxWidth)) {
            context.drawTextWithShadow(textRenderer, line, x, y, color);
            y += textRenderer.fontHeight;
        }
    }

    @Override
    public Text getNarratedTitle() {
        var narration = title.copy().append(". ").append(assetInfo()).append(". ").append(ownership());
        if (error != null) narration.append(". ").append(error);
        return narration;
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
