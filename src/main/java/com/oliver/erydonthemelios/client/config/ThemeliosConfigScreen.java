package com.oliver.erydonthemelios.client.config;

import com.oliver.erydonthemelios.ErydonThemelios;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import java.io.IOException;

/** Client drafts survive resize and navigation; only Save changes the shared notice preference. */
public final class ThemeliosConfigScreen extends ThemeliosSettingsPage {
    private final ConfigScreenFactory<?> erydon = ErydonSettingsBridge.find();
    private boolean notice = true;
    private Text error;

    public ThemeliosConfigScreen(Screen parent) {
        super(parent, Text.translatable("screen.themelios.config.title"));
        try {
            notice = FamilyClientOptions.readNotice();
        } catch (IOException failure) {
            ErydonThemelios.LOGGER.warn("Could not open ERYDON family client preferences", failure);
            error = Text.translatable("screen.erydon_family.config.load_failed");
        }
    }

    @Override protected void buildContent() {
        paragraph(assetInfo());
        paragraph(ownership());
        if (error != null) paragraph(error, ThemeliosConfigUi.ERROR_COLOR);
        var shared = button(Text.translatable("screen.erydon_family.config.open_erydon"), button -> openErydon());
        shared.active = erydon != null;
        shared.setTooltip(Tooltip.of(Text.translatable("screen.erydon_family.config.shared_help")));
        button(noticeLabel(), button -> {
            notice = !notice;
            button.setMessage(noticeLabel());
        }).setTooltip(Tooltip.of(Text.translatable("screen.erydon_family.config.notice_help")));
        buttonPair(Text.translatable("screen.erydon_family.pack.button"), Text.translatable("screen.erydon_family.pack.help"),
                button -> { if (client != null) client.setScreen(new CollectionPackStatusScreen(this)); },
                Text.translatable("screen.erydon_family.help.title"), Text.translatable("tooltip.themelios.help"),
                button -> { if (client != null) client.setScreen(new FamilyHelpScreen(this)); });
    }

    @Override protected void buildFooter() {
        int half = (panel.contentWidth() - 8) / 2;
        footerButton(panel.contentLeft(), half, Text.translatable("screen.erydon_family.config.save"),
                button -> save(), ThemeliosConfigUi.Button.Style.PRIMARY)
                .setTooltip(Tooltip.of(Text.translatable("tooltip.themelios.save")));
        footerButton(panel.contentLeft() + half + 8, half, ScreenTexts.CANCEL,
                button -> close(), ThemeliosConfigUi.Button.Style.QUIET)
                .setTooltip(Tooltip.of(Text.translatable("tooltip.themelios.cancel")));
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
        return Text.translatable("screen.erydon_family.config.notice", notice ? ScreenTexts.ON : ScreenTexts.OFF);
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
}
