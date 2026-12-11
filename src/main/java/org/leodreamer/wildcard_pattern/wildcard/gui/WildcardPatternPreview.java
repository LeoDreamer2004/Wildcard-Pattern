package org.leodreamer.wildcard_pattern.wildcard.gui;

import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.AEIngredientSlot;
import org.leodreamer.wildcard_pattern.gui.AEStyle;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardMaterialPattern;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;

import java.util.List;

@DataGenScanned
public class WildcardPatternPreview extends WidgetGroup {

    @RegisterLanguage("Wildcard Pattern Preview")
    private static final String TITLE = "item.wildcard_pattern.ui.preview";
    @RegisterLanguage("%s Patterns Available")
    private static final String AVAILABLE = "item.wildcard_pattern.ui.available";

    private List<WildcardMaterialPattern> patterns = List.of();
    private final WildcardPatternLogic logic;
    private final DraggableScrollableWidgetGroup inputs;
    private final DraggableScrollableWidgetGroup outputs;
    private int tick;

    public WildcardPatternPreview(int width, WildcardPatternLogic logic, Runnable openMaterials) {
        super(6, 6, width, 48);
        this.logic = logic;
        setClientSideWidget();
        setBackground(AEStyle.INSET);
        addWidget(new LabelWidget(5, 5, TITLE).setTextColor(AEStyle.TITLE).setDropShadow(true));
        addWidget(new LabelWidget(width - 113, 5,
            () -> Component.translatable(AVAILABLE, patterns.size()).getString())
                .setTextColor(AEStyle.TITLE).setDropShadow(true));
        addWidget(AEStyle.iconButton(width - 23, 3, Icon.WRENCH, openMaterials)
            .setHoverTooltips(Component.translatable(WildcardMaterialFilter.TITLE)));
        int start = (width - 184) / 2;
        inputs = createGrid(start);
        outputs = createGrid(start + 112);
        addWidget(inputs);
        addWidget(outputs);
        addWidget(new ImageWidget(start + 84, 25, 16, 16, AEStyle.icon(Icon.ARROW_RIGHT)));
    }

    public void refresh() {
        patterns = logic.getMaterialPatterns(true).stream().filter(logic::isMaterialEnabled).toList();
        tick = 0;
        fillGrid(inputs, true);
        fillGrid(outputs, false);
    }

    private DraggableScrollableWidgetGroup createGrid(int x) {
        var grid = new DraggableScrollableWidgetGroup(x, 24, 76, 18);
        grid.setDraggable(false).setScrollable(true).setYScrollBarWidth(3);
        return grid;
    }

    private void fillGrid(DraggableScrollableWidgetGroup grid, boolean input) {
        grid.clearAllWidgets();
        var pattern = current();
        int count = pattern == null ? 4 : Math.max(4, input ? pattern.inputs().size() : pattern.outputs().size());
        for (int index = 0; index < count; index++) {
            int slot = index;
            grid.addWidget(new AEIngredientSlot(index % 4 * 18, index / 4 * 18, () -> {
                var displayed = current();
                if (displayed == null) {
                    return null;
                }
                var stacks = input ? displayed.inputs() : displayed.outputs();
                return slot < stacks.size() ? stacks.get(slot) : null;
            }, null, true));
        }
    }

    private @Nullable WildcardMaterialPattern current() {
        return patterns.isEmpty() ? null : patterns.get((tick / 20) % patterns.size());
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        tick++;
    }

    public static void drawRecipe(GuiGraphics graphics, WildcardMaterialPattern pattern, int mouseX, int mouseY) {
        var minecraft = Minecraft.getInstance();
        int slots = pattern.inputs().size() + pattern.outputs().size();
        int width = Math.max(140, Math.max(slots * 18 + 32, minecraft.font.width(pattern.material().getLocalizedName()) + 12));
        int rows = Math.max(1, (width + 11) / Math.max(1, minecraft.getWindow().getGuiScaledWidth() - 24));
        // Wrap long recipes rather than clipping outside the screen.
        width = Math.min(width, minecraft.getWindow().getGuiScaledWidth() - 24);
        int perLine = Math.max(1, (width - 12) / 18);
        int count = slots + 1;
        rows = Math.max(rows, (count + perLine - 1) / perLine);
        int height = 22 + rows * 18;
        int x = Math.min(mouseX + 10, minecraft.getWindow().getGuiScaledWidth() - width - 4);
        int y = Math.min(mouseY + 10, minecraft.getWindow().getGuiScaledHeight() - height - 4);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 450);
        AEStyle.PANEL.draw(graphics, mouseX, mouseY, x, y, width, height);
        graphics.drawString(minecraft.font, pattern.material().getLocalizedName(), x + 6, y + 5, AEStyle.TITLE, true);
        int index = 0;
        for (var stack : pattern.inputs()) {
            drawRecipeSlot(graphics, stack, index++, perLine, x, y);
        }
        AEStyle.icon(Icon.ARROW_RIGHT).draw(graphics, mouseX, mouseY,
            x + 7 + index % perLine * 18, y + 21 + index / perLine * 18, 16, 16);
        index++;
        for (var stack : pattern.outputs()) {
            drawRecipeSlot(graphics, stack, index++, perLine, x, y);
        }
        graphics.pose().popPose();
    }

    private static void drawRecipeSlot(GuiGraphics graphics, GenericStack stack, int index,
                                       int perLine, int x, int y) {
        int slotX = x + 6 + index % perLine * 18;
        int slotY = y + 20 + index / perLine * 18;
        AEStyle.SLOT.draw(graphics, 0, 0, slotX, slotY, 18, 18);
        AEIngredientSlot.drawStack(graphics, slotX + 1, slotY + 1, stack, true);
    }
}
