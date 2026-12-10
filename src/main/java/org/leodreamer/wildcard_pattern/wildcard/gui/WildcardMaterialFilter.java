package org.leodreamer.wildcard_pattern.wildcard.gui;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import me.towdium.jecharacters.utils.Match;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.AEIngredientSlot;
import org.leodreamer.wildcard_pattern.gui.AEStyle;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic.MaterialPattern;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;

@DataGenScanned
public class WildcardMaterialFilter extends WidgetGroup {

    @RegisterLanguage("Materials")
    public static final String TITLE = "item.wildcard_pattern.ui.materials";
    @RegisterLanguage("Search materials")
    private static final String SEARCH = "item.wildcard_pattern.ui.search";
    @RegisterLanguage("No matching materials")
    private static final String EMPTY = "item.wildcard_pattern.ui.no_materials";

    private final BiConsumer<ResourceLocation, Boolean> onToggle;
    private final Set<ResourceLocation> blacklist = new HashSet<>();
    private final DraggableScrollableWidgetGroup grid;
    private List<Entry> entries = List.of();
    private String query = "";
    private boolean dirty;

    public WildcardMaterialFilter(int width, int height, Runnable onBack, BiConsumer<ResourceLocation, Boolean> onToggle) {
        super(0, 0, width, height);
        this.onToggle = onToggle;
        setClientSideWidget();
        setBackground(AEStyle.PANEL);
        var search = new TextFieldWidget(6, 6, width - 36, 18, null, null);
        search.setClientSideWidget();
        search.setMaxStringLength(128).setCurrentString(query);
        search.setHoverTooltips(Component.translatable(SEARCH));
        search.setTextResponder(text -> {
            query = text.toLowerCase(Locale.ROOT).strip();
            dirty = true;
        });
        addWidget(search);
        addWidget(AEStyle.iconButton(width - 24, 6, Icon.ARROW_LEFT, onBack));
        grid = new DraggableScrollableWidgetGroup(6, 30, width - 12, height - 36);
        grid.setDraggable(false).setScrollable(true).setYScrollBarWidth(4);
        grid.setBackground(AEStyle.INSET);
        addWidget(grid);
    }

    public void refresh(List<MaterialPattern> materials, Set<ResourceLocation> blacklist) {
        this.blacklist.clear();
        this.blacklist.addAll(blacklist);
        entries = materials.stream().map(pattern -> new Entry(pattern, icon(pattern.material()),
            (pattern.material().getLocalizedName().getString() + " " + pattern.material().getResourceLocation())
                .toLowerCase(Locale.ROOT))).sorted(Comparator.comparing(Entry::searchText)).toList();
        dirty = true;
    }

    @Override
    public void updateScreen() {
        if (dirty) {
            dirty = false;
            rebuild();
        }
        super.updateScreen();
    }

    private void rebuild() {
        grid.clearAllWidgets();
        int columns = getSizeWidth() >= 380 ? 3 : 2;
        int width = (grid.getSizeWidth() - 12) / columns;
        int index = 0;
        var terms = query.isEmpty() ? new String[0] : query.split("\\s+");
        for (var entry : entries) {
            boolean visible = true;
            for (String term : terms) {
                if (!contains(entry.searchText(), term)) {
                    visible = false;
                    break;
                }
            }
            if (visible) {
                grid.addWidget(new MaterialButton(4 + index % columns * width, 4 + index / columns * 26, width - 3, entry));
                index++;
            }
        }
        if (index == 0) {
            grid.addWidget(new LabelWidget(8, 8, EMPTY).setTextColor(AEStyle.TEXT));
        }
    }

    private static boolean contains(String text, String query) {
        return ModList.get().isLoaded("jecharacters") ? Match.contains(text, query) : text.contains(query);
    }

    private static @Nullable GenericStack icon(Material material) {
        var dust = ChemicalHelper.get(TagPrefix.dust, material);
        if (!dust.isEmpty()) {
            return GenericStack.fromItemStack(dust);
        }
        if (material.hasProperty(PropertyKey.FLUID)) {
            var fluid = material.getFluid(1000);
            if (!fluid.isEmpty()) {
                return new GenericStack(AEFluidKey.of(fluid.getFluid()), 1);
            }
        }
        for (var prefix : TagPrefix.values()) {
            var stack = ChemicalHelper.get(prefix, material);
            if (!stack.isEmpty()) {
                return GenericStack.fromItemStack(stack);
            }
        }
        return null;
    }

    private class MaterialButton extends ButtonWidget {

        private final Entry entry;

        private MaterialButton(int x, int y, int width, Entry entry) {
            super(x, y, width, 24, click -> {
                var id = entry.pattern().material().getResourceLocation();
                boolean enabled = !blacklist.add(id);
                if (enabled) {
                    blacklist.remove(id);
                }
                onToggle.accept(id, enabled);
            });
            this.entry = entry;
        }

        @Override
        public void drawInBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            var position = getPosition();
            int x = position.x, y = position.y;
            boolean enabled = !blacklist.contains(entry.pattern().material().getResourceLocation());
            var background = isMouseOverElement(mouseX, mouseY) ? AEStyle.HOVER : enabled ? AEStyle.BUTTON : AEStyle.DISABLED;
            background.draw(graphics, mouseX, mouseY, x, y, getSizeWidth(), 24);
            var font = Minecraft.getInstance().font;
            AEStyle.icon(enabled ? Icon.VALID : Icon.INVALID).draw(graphics, mouseX, mouseY, x + 3, y + 7, 10, 10);
            AEIngredientSlot.drawStack(graphics, x + 16, y + 4, entry.icon(), false);
            int available = getSizeWidth() - 38;
            String name = entry.pattern().material().getLocalizedName().getString();
            int textWidth = (int) (available / 0.75f);
            if (font.width(name) > textWidth) {
                name = font.plainSubstrByWidth(name, textWidth - font.width("…")) + "…";
            }
            graphics.pose().pushPose();
            graphics.pose().translate(x + 35, y + 9, 0);
            graphics.pose().scale(0.75f, 0.75f, 1);
            graphics.drawString(font, name, 0, 0, enabled ? 0xFFFFFFFF : AEStyle.TEXT, false);
            graphics.pose().popPose();
        }

        @Override
        public void drawInForeground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            if (grid.isMouseOverElement(mouseX, mouseY) && isMouseOverElement(mouseX, mouseY)) {
                WildcardPatternPreview.drawRecipe(graphics, entry.pattern(), mouseX, mouseY);
            }
        }
    }

    private record Entry(MaterialPattern pattern, @Nullable GenericStack icon, String searchText) {}
}
