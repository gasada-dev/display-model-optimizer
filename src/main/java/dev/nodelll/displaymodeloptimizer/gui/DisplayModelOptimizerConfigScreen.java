package dev.nodelll.displaymodeloptimizer.gui;

import dev.nodelll.displaymodeloptimizer.OptimizerSettings;
import dev.nodelll.displaymodeloptimizer.ProjectLinks;
import dev.nodelll.displaymodeloptimizer.compat.EntityCullingCompat;
import dev.nodelll.displaymodeloptimizer.debug.DebugReport;
import java.io.IOException;
import java.net.URI;
import java.util.EnumMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DisplayModelOptimizerConfigScreen extends Screen {
    private enum Page {
        GENERAL("general"), ADVANCED("advanced"), ABOUT("about");
        final String key;
        Page(String key) { this.key = "display_model_optimizer.config.page." + key; }
    }

    private final Screen parent;
    private final SettingsDraft draft;
    private final EnumMap<SettingsDraft.NumberOption, EditBox> fields = new EnumMap<>(SettingsDraft.NumberOption.class);
    private Button saveButton;
    private Page page = Page.GENERAL;
    private int left, contentWidth, top;
    private boolean saveError;
    private Component exportStatus;

    public static void openFromGame(Minecraft client) {
        if (client.level != null && client.gui.screen() == null) {
            client.gui.setScreen(new DisplayModelOptimizerConfigScreen(null));
        }
    }

    public DisplayModelOptimizerConfigScreen(Screen parent) {
        super(Component.translatable("display_model_optimizer.config.title"));
        this.parent = parent;
        draft = new SettingsDraft(OptimizerSettings.current());
    }

    @Override
    protected void init() {
        fields.clear();
        saveButton = null;
        contentWidth = Math.min(440, width - 32);
        left = (width - contentWidth) / 2;
        top = 60;
        int tabWidth = (contentWidth - 12) / 3;
        for (Page tab : Page.values()) {
            Button button = addRenderableWidget(Button.builder(Component.translatable(tab.key), pressed -> {
                page = tab;
                exportStatus = null;
                rebuildWidgets();
            }).bounds(left + tab.ordinal() * (tabWidth + 6), 34, tabWidth, 20).build());
            button.active = page != tab;
        }
        if (page == Page.GENERAL) addGeneralOptions();
        if (page == Page.ADVANCED) {
            addNumber(SettingsDraft.NumberOption.MODEL_LIMIT, 0);
            addNumber(SettingsDraft.NumberOption.MINIMUM_SIZE, 1);
            addNumber(SettingsDraft.NumberOption.VERIFY_EVERY, 2);
            addRenderableWidget(CycleButton.onOffBuilder(true)
                    .withTooltip(value -> Tooltip.create(Component.translatable("display_model_optimizer.option.cache_geometry.tooltip")))
                    .create(left, top + 66, contentWidth, 20, Component.translatable("display_model_optimizer.option.cache_geometry"),
                            (button, value) -> draft.cacheGeometry(value))).setValue(draft.cacheGeometry());
            addDebugOptions(4);
        }
        if (page == Page.ABOUT) addProjectLinks();
        int buttonWidth = (contentWidth - 12) / 3;
        int footer = height - 28;
        saveButton = addRenderableWidget(Button.builder(Component.translatable("display_model_optimizer.config.save"), button -> save())
                .bounds(left, footer, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(left + buttonWidth + 6, footer, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("display_model_optimizer.config.reset"), button -> {
                    draft.reset();
                    saveError = false;
                    rebuildWidgets();
                }).bounds(left + 2 * (buttonWidth + 6), footer, buttonWidth, 20).build());
        updateValidation();
    }

    private void addGeneralOptions() {
        addRenderableWidget(CycleButton.onOffBuilder(true)
                .withTooltip(value -> Tooltip.create(Component.translatable("display_model_optimizer.option.enabled.tooltip")))
                .create(left, top, contentWidth, 20, Component.translatable("display_model_optimizer.option.enabled"),
                        (button, value) -> draft.enabled(value))).setValue(draft.enabled());
        addRenderableWidget(CycleButton.onOffBuilder(true)
                .withTooltip(value -> Tooltip.create(Component.translatable("display_model_optimizer.option.cache_models.tooltip")))
                .create(left, top + 22, contentWidth, 20, Component.translatable("display_model_optimizer.option.cache_models"),
                        (button, value) -> draft.cacheModels(value))).setValue(draft.cacheModels());
        addRenderableWidget(CycleButton.onOffBuilder(true)
                .withTooltip(value -> Tooltip.create(Component.translatable("display_model_optimizer.option.offscreen.tooltip")))
                .create(left, top + 44, contentWidth, 20, Component.translatable("display_model_optimizer.option.offscreen"),
                        (button, value) -> draft.offscreen(value))).setValue(draft.offscreen());
        addRenderableWidget(CycleButton.onOffBuilder(true)
                .withTooltip(value -> Tooltip.create(Component.translatable("display_model_optimizer.option.occlusion.tooltip")))
                .create(left, top + 66, contentWidth, 20, Component.translatable("display_model_optimizer.option.occlusion"),
                        (button, value) -> draft.occlusion(value))).setValue(draft.occlusion());
        addRenderableWidget(CycleButton.booleanBuilder(option("unlimited"), option("limited"), draft.unlimitedDistance())
                .withTooltip(value -> Tooltip.create(option("distance_mode.tooltip")))
                .create(left, top + 88, contentWidth, 20, option("distance_mode"), (button, value) -> {
                    draft.unlimitedDistance(value);
                    rebuildWidgets();
                }));
        if (!draft.unlimitedDistance()) addNumber(SettingsDraft.NumberOption.DISTANCE, 5);
    }

    private void addDebugOptions(int row) {
        int y = top + row * 22;
        addRenderableWidget(CycleButton.onOffBuilder(draft.debugHud())
                .withTooltip(value -> Tooltip.create(option("debug_hud.tooltip")))
                .create(left, y, contentWidth, 20, option("debug_hud"), (button, value) -> draft.debugHud(value)));
        Component exportLabel = option("debug_export");
        int buttonWidth = Math.min(font.width(exportLabel) + 20, contentWidth / 2);
        EditBox path = new EditBox(font, left + buttonWidth + 6, y + 23, contentWidth - buttonWidth - 6, 18,
                option("debug_path"));
        path.setMaxLength(32767);
        path.setHint(option("debug_path_empty"));
        path.setEditable(false);
        updateReportPath(path);
        addRenderableWidget(Button.builder(exportLabel, button -> {
            try {
                DebugReport.export(minecraft.level != null);
                updateReportPath(path);
                exportStatus = option("debug_exported").withStyle(ChatFormatting.GREEN);
            } catch (IOException | RuntimeException error) {
                exportStatus = option("debug_export_failed").withStyle(ChatFormatting.RED);
                System.getLogger("Display Model Optimizer").log(System.Logger.Level.WARNING,
                        "[Display Model Optimizer] Cannot export debug report", error);
            }
        }).bounds(left, y + 22, buttonWidth, 20).tooltip(Tooltip.create(option("debug_export.tooltip"))).build());
        addRenderableWidget(path);
    }

    private static void updateReportPath(EditBox box) {
        var path = DebugReport.lastExport();
        if (path == null) return;
        box.setValue(path.toString());
        box.moveCursorToStart(false);
        box.setTooltip(Tooltip.create(option("debug_path.tooltip").append("\n").append(path.toString())));
    }

    private static net.minecraft.network.chat.MutableComponent option(String key) {
        return Component.translatable("display_model_optimizer.option." + key);
    }

    private void addNumber(SettingsDraft.NumberOption option, int row) {
        EditBox box = new EditBox(font, left + contentWidth - 76, top + row * 22 + 1, 76, 18,
                Component.translatable(option.key));
        box.setMaxLength(7);
        box.setValue(draft.text(option));
        Tooltip tooltip = Tooltip.create(Component.translatable(option.key + ".tooltip"));
        box.setTooltip(tooltip);
        Component label = Component.translatable(option.key);
        StringWidget labelWidget = addRenderableWidget(new StringWidget(left, top + row * 22 + 5,
                font.width(label), font.lineHeight, label, font));
        labelWidget.setTooltip(tooltip);
        fields.put(option, box);
        box.setResponder(value -> {
            draft.text(option, value);
            saveError = false;
            updateValidation();
        });
        addRenderableWidget(box);
    }

    private void addProjectLinks() {
        int buttonWidth = (contentWidth - 6) / 2;
        addLink("display_model_optimizer.link.project", ProjectLinks.HOME, left, top + 53, buttonWidth);
        addLink("display_model_optimizer.link.issues", ProjectLinks.ISSUES, left + buttonWidth + 6, top + 53, buttonWidth);
        addLink("display_model_optimizer.link.releases", ProjectLinks.DOWNLOAD, left, top + 75, buttonWidth);
        addLink("display_model_optimizer.link.guide", ProjectLinks.GUIDE, left + buttonWidth + 6, top + 75, buttonWidth);
        addLink("display_model_optimizer.link.overview", ProjectLinks.OVERVIEW, left, top + 97, contentWidth)
                .setTooltip(Tooltip.create(Component.translatable("display_model_optimizer.link.overview.tooltip")));
    }

    private Button addLink(String key, String url, int x, int y, int buttonWidth) {
        Button button = addRenderableWidget(Button.builder(Component.translatable(key),
                ConfirmLinkScreen.confirmLink(this, URI.create(url))).bounds(x, y, buttonWidth, 20).build());
        button.setTooltip(Tooltip.create(Component.literal(url)));
        return button;
    }

    private void updateValidation() {
        fields.forEach((option, box) -> box.setTextColor(draft.valid(option) ? 0xffffffff : 0xffff5555));
        if (saveButton != null) saveButton.active = draft.isValid();
    }

    private void save() {
        if (!draft.isValid()) return;
        try {
            OptimizerSettings.save(draft.values());
            onClose();
        } catch (IOException e) {
            saveError = true;
            System.getLogger("Display Model Optimizer").log(System.Logger.Level.WARNING,
                    "[Display Model Optimizer] Cannot save settings", e);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Minecraft's screen wrapper extracts the background before this method.
        // Extracting it again requests a second blur in the same frame.
        var text = graphics.textRenderer();
        text.accept(TextAlignment.CENTER, width / 2, 14, title);
        if (page == Page.ABOUT) {
            text.accept(TextAlignment.CENTER, width / 2, top, Component.translatable("display_model_optimizer.about.version", version(ProjectLinks.MOD_ID)));
            text.accept(TextAlignment.CENTER, width / 2, top + 14, Component.translatable("display_model_optimizer.about.author", authors()));
            text.accept(TextAlignment.CENTER, width / 2, top + 28,
                    Component.translatable(EntityCullingCompat.available() ? "display_model_optimizer.about.ec_present" : "display_model_optimizer.about.ec_absent",
                            version("entityculling")).withStyle(EntityCullingCompat.available() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            text.accept(TextAlignment.CENTER, width / 2, top + 42, Component.translatable("display_model_optimizer.about.modmenu", version("modmenu")));
        }
        text.accept(TextAlignment.CENTER, width / 2, height - 43, status());
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private Component status() {
        Component status = Component.translatable("display_model_optimizer.config.applies");
        if (draft.occlusion() && !EntityCullingCompat.available()) status = Component.translatable("display_model_optimizer.config.ec_missing");
        if (page == Page.ADVANCED && exportStatus != null) status = exportStatus;
        if (!draft.isValid()) status = Component.translatable("display_model_optimizer.config.invalid").withStyle(ChatFormatting.RED);
        if (OptimizerSettings.isDisabledForSession()) status = Component.translatable("display_model_optimizer.config.session_disabled").withStyle(ChatFormatting.RED);
        if (saveError) status = Component.translatable("display_model_optimizer.config.save_failed").withStyle(ChatFormatting.RED);
        return status;
    }

    private static String authors() {
        return FabricLoader.getInstance().getModContainer(ProjectLinks.MOD_ID)
                .map(container -> container.getMetadata().getAuthors().stream()
                        .map(net.fabricmc.loader.api.metadata.Person::getName)
                        .collect(java.util.stream.Collectors.joining(", ")))
                .orElse("");
    }

    private static String version(String id) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse("—");
    }

    @Override
    public Component getNarrationMessage() {
        return Component.empty().append(title).append(". ").append(Component.translatable(page.key)).append(". ").append(status());
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}
