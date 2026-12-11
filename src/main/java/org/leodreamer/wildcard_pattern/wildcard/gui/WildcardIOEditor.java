package org.leodreamer.wildcard_pattern.wildcard.gui;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.AEIngredientSlot;
import org.leodreamer.wildcard_pattern.gui.AEStyle;
import org.leodreamer.wildcard_pattern.gui.TagTranslation;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.TagIOComponent;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public class WildcardIOEditor extends WidgetGroup {

    @RegisterLanguage("Inputs")
    public static final String INPUT = "item.wildcard_pattern.ui.inputs";
    @RegisterLanguage("Outputs")
    public static final String OUTPUT = "item.wildcard_pattern.ui.outputs";
    @RegisterLanguage("Single")
    private static final String SINGLE = "item.wildcard_pattern.ui.single";
    @RegisterLanguage("Tag")
    private static final String TAG = "item.wildcard_pattern.ui.tag";
    @RegisterLanguage("Remove entry")
    private static final String REMOVE = "item.wildcard_pattern.ui.remove";

    private final List<Row> rows = new ArrayList<>();
    private final DraggableScrollableWidgetGroup list;

    public WildcardIOEditor(int x, int y, int width, int height, String title) {
        super(x, y, width, height);
        setClientSideWidget();
        setBackground(AEStyle.INSET);
        addWidget(new ImageWidget(4, 3, width - 8, 18,
            new TextTexture(title).setColor(AEStyle.TITLE).setDropShadow(true)));
        list = new DraggableScrollableWidgetGroup(4, 23, width - 8, height - 49);
        list.setDraggable(false).setScrollable(true).setYScrollBarWidth(3);
        addWidget(list);
        int buttonWidth = (width - 12) / 2;
        addWidget(AEStyle.button(4, height - 22, buttonWidth, SINGLE, () -> add(SimpleIOComponent.empty())));
        addWidget(AEStyle.button(width - 4 - buttonWidth, height - 22, buttonWidth, TAG, () -> add(TagIOComponent.empty())));
    }

    public void setComponents(List<IWildcardIOComponent> components) {
        rows.clear();
        components.forEach(component -> rows.add(new Row(component)));
        rebuild();
    }

    public List<IWildcardIOComponent> getComponents() {
        return rows.stream().map(row -> row.component).filter(component -> !component.isEmpty()).toList();
    }

    public void removeEmpty() {
        if (rows.removeIf(row -> row.component.isEmpty())) {
            rebuild();
        }
    }

    private void add(IWildcardIOComponent component) {
        rows.add(new Row(component));
        rebuild();
        list.setScrollYOffset(Math.max(0, rows.size() * 24 - list.getSizeHeight()));
    }

    private void rebuild() {
        int scroll = list.getScrollYOffset();
        list.clearAllWidgets();
        int width = list.getSizeWidth() - 4;
        for (int index = 0; index < rows.size(); index++) {
            var row = rows.get(index);
            row.create(width);
            row.setSelfPosition(new Position(0, index * 24));
            list.addWidget(row);
        }
        list.setScrollYOffset(Math.min(scroll, Math.max(0, rows.size() * 24 - list.getSizeHeight())));
    }

    private class Row extends WidgetGroup {

        private IWildcardIOComponent component;
        private @Nullable GenericStack sample;

        private Row(IWildcardIOComponent component) {
            super(0, 0, 0, 23);
            this.component = component;
            refreshSample();
        }

        private void create(int width) {
            clearAllWidgets();
            setSizeWidth(width);
            boolean tagged = component instanceof TagIOComponent;
            setBackground(tagged ? AEStyle.TAG_ROW : AEStyle.ITEM_ROW);
            addWidget(new AEIngredientSlot(2, 2, () -> sample, this::select, false));
            int fieldX = tagged ? width - 74 : 34;
            if (tagged) {
                int labelWidth = fieldX - 32;
                addWidget(new ImageWidget(22, 5, labelWidth, 14,
                    new TextTexture(() -> TagTranslation.translate(((TagIOComponent) component).tag()).getString())
                        .setWidth(labelWidth).setType(TextTexture.TextType.ROLL).setDropShadow(false)));
            }
            addWidget(new LabelWidget(fieldX - 8, 9, "×").setTextColor(0xFFD0D0D8));
            var amount = new TextFieldWidget(fieldX, 4, width - fieldX - 24, 16, null, null);
            amount.setClientSideWidget();
            amount.setNumbersOnly(1L, Long.MAX_VALUE).setCurrentString(component.amount());
            amount.setTextResponder(text -> {
                if (!text.isEmpty()) {
                    try {
                        component = component.withAmount(Long.parseLong(text));
                    } catch (NumberFormatException ignored) {
                        // Keep the last complete value while the field is being edited.
                    }
                }
            });
            addWidget(amount);
            addWidget(AEStyle.iconButton(width - 21, 4, Icon.CLEAR, () -> {
                rows.remove(this);
                rebuild();
            }).setHoverTooltips(Component.translatable(REMOVE)));
        }

        private void select(@Nullable AEKey key) {
            var selected = component.withKey(key);
            if (key != null && selected.isEmpty()) {
                return;
            }
            component = selected;
            refreshSample();
        }

        private void refreshSample() {
            sample = null;
            if (component instanceof SimpleIOComponent simple && simple.key() != null) {
                sample = new GenericStack(simple.key(), 1);
            } else {
                for (var material : GTCEuAPI.materialManager.getRegisteredMaterials()) {
                    sample = component.apply(material);
                    if (sample != null) {
                        break;
                    }
                }
            }
        }
    }
}
