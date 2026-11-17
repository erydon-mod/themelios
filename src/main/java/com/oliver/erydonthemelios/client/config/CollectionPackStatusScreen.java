package com.oliver.erydonthemelios.client.config;

import com.oliver.erydonthemelios.client.texturealias.CollectionPackProfile;
import com.oliver.erydonthemelios.client.texturealias.CollectionResourcePackCompatibility;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Uses marker reports without texture preloading or changes to the enabled resource packs. */
public final class CollectionPackStatusScreen extends Screen {
    private final Screen parent;
    private final List<Entry> entries = new ArrayList<>();
    private int page;

    public CollectionPackStatusScreen(Screen parent) {
        super(Text.translatable("screen.erydon_family.pack.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        entries.clear();
        if (client != null) {
            for (var profile : client.getResourcePackManager().getEnabledProfiles()) {
                if ((Object) profile instanceof CollectionPackProfile source) {
                    var report = source.erydon$collectionStatus();
                    if (report != null && report.isCollection()) entries.add(new Entry(profile.getDisplayName(), report));
                }
            }
        }
        page = Math.min(page, Math.max(0, entries.size() - 1));
        ButtonWidget previous = addDrawableChild(ButtonWidget.builder(Text.translatable(
                "screen.erydon_family.pack.previous"), button -> { page--; clearAndInit(); })
                .dimensions(width / 2 - 144, height - 28, 90, 20).build());
        previous.active = page > 0;
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.back"), button -> close())
                .dimensions(width / 2 - 46, height - 28, 92, 20).build());
        ButtonWidget next = addDrawableChild(ButtonWidget.builder(Text.translatable(
                "screen.erydon_family.pack.next"), button -> { page++; clearAndInit(); })
                .dimensions(width / 2 + 54, height - 28, 90, 20).build());
        next.active = page + 1 < entries.size();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xEF151820);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        int y = draw(context, Text.translatable("screen.erydon_family.pack.help"), 32, 0xBFC8D8) + 10;
        if (entries.isEmpty()) {
            draw(context, Text.translatable("screen.erydon_family.pack.empty"), y, 0xFFFFFF);
        } else {
            Entry entry = entries.get(page);
            var report = entry.report();
            y = draw(context, entry.name(), y, 0xFFFFFF) + 8;
            y = draw(context, Text.translatable(report.reason().translationKey()), y,
                    report.compatible() ? 0x99DD99 : 0xFF9999) + 8;
            draw(context, metadata(report), y, 0xBFC8D8);
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.erydon_family.pack.page",
                    page + 1, entries.size()), width / 2, height - 45, 0xBFC8D8);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private Text metadata(CollectionResourcePackCompatibility.Report report) {
        return Text.translatable("screen.erydon_family.pack.metadata", known(report.release()),
                report.resolution() == null ? unknown() : report.resolution() + "x",
                known(report.assetGeneration()), known(report.familyGeneration()));
    }

    @Override
    public Text getNarratedTitle() {
        var narration = title.copy().append(". ").append(Text.translatable("screen.erydon_family.pack.help"));
        if (entries.isEmpty()) {
            narration.append(". ").append(Text.translatable("screen.erydon_family.pack.empty"));
        } else {
            Entry entry = entries.get(page);
            narration.append(". ").append(entry.name()).append(". ")
                    .append(Text.translatable(entry.report().reason().translationKey())).append(". ")
                    .append(metadata(entry.report())).append(". ")
                    .append(Text.translatable("screen.erydon_family.pack.page", page + 1, entries.size()));
        }
        return narration;
    }

    private Text known(Object value) {
        return value == null ? unknown() : Text.literal(value.toString());
    }

    private Text unknown() {
        return Text.translatable("screen.erydon_family.pack.unknown");
    }

    private int draw(DrawContext context, Text text, int y, int color) {
        int maxWidth = Math.min(360, width - 24);
        for (var line : textRenderer.wrapLines(text, maxWidth)) {
            context.drawTextWithShadow(textRenderer, line, (width - maxWidth) / 2, y, color);
            y += textRenderer.fontHeight;
        }
        return y;
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    private record Entry(Text name, CollectionResourcePackCompatibility.Report report) { }
}
