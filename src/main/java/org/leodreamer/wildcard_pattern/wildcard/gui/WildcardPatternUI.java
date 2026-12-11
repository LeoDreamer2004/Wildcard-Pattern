package org.leodreamer.wildcard_pattern.wildcard.gui;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import org.leodreamer.wildcard_pattern.gui.AEStyle;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternData;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;

import java.util.List;
import java.util.function.Consumer;

@DataGenScanned
public class WildcardPatternUI extends WidgetGroup {

    public static final int WIDTH = 336;
    public static final int HEIGHT = 232;
    private static final int SAVE = 10;
    private static final int MATERIAL = 11;
    private static final int DATA = 12;
    @RegisterLanguage("Save")
    private static final String SAVE_LABEL = "item.wildcard_pattern.ui.save";

    private final ItemStack stack;
    private final WildcardPatternLogic logic;
    private final Consumer<ItemStack> onSave;
    private WildcardIOEditor input;
    private WildcardIOEditor output;
    private WildcardPatternPreview preview;
    private WildcardMaterialFilter filter;
    private WidgetGroup editor;
    private boolean initialized;

    public WildcardPatternUI(ItemStack stack, Consumer<ItemStack> onSave) {
        super(0, 0, WIDTH, HEIGHT);
        this.stack = stack;
        this.logic = WildcardPatternLogic.on(stack);
        this.onSave = onSave;
    }

    @Override
    public void initWidget() {
        super.initWidget();
        if (isRemote()) {
            filter = new WildcardMaterialFilter(logic, (material, enabled) -> {
                preview.refresh();
                writeClientAction(MATERIAL, buffer -> {
                    buffer.writeResourceLocation(material.getResourceLocation());
                    buffer.writeBoolean(enabled);
                });
            });
            editor = new WidgetGroup(0, 0, WIDTH, HEIGHT).setClientSideWidget();
            editor.setBackground(AEStyle.PANEL);
            preview = new WildcardPatternPreview(WIDTH - 12, logic, this::openMaterials);
            input = new WildcardIOEditor(6, 58, 158, 146, WildcardIOEditor.INPUT);
            output = new WildcardIOEditor(172, 58, 158, 146, WildcardIOEditor.OUTPUT);
            editor.addWidget(preview);
            editor.addWidget(input);
            editor.addWidget(output);
            editor.addWidget(AEStyle.button((WIDTH - 80) / 2, HEIGHT - 24, 80, SAVE_LABEL, () -> {
                if (initialized) {
                    var data = new WildcardPatternData(input.getComponents(), output.getComponents(), logic.getData().blacklist());
                    writeClientAction(SAVE, buffer -> buffer.writeNbt(data.write()));
                    input.removeEmpty();
                    output.removeEmpty();
                }
            }));
            addWidget(editor);
        }
    }

    @Override
    public void writeInitialData(FriendlyByteBuf buffer) {
        buffer.writeNbt(logic.getData().write());
    }

    @Override
    public void readInitialData(FriendlyByteBuf buffer) {
        receive(buffer);
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buffer) {
        if (id == SAVE) {
            var tag = buffer.readNbt();
            if (tag == null) {
                return;
            }
            var draft = WildcardPatternData.read(tag);
            logic.setData(new WildcardPatternData(draft.inputs(), draft.outputs(), logic.getData().blacklist()));
        } else if (id == MATERIAL) {
            var material = GTCEuAPI.materialManager.getMaterial(buffer.readResourceLocation().toString());
            boolean enabled = buffer.readBoolean();
            if (material == null || !logic.setMaterialEnabled(material, enabled)) {
                return;
            }
        } else {
            super.handleClientAction(id, buffer);
            return;
        }
        onSave.accept(stack);
        writeUpdateInfo(DATA, packet -> {
            packet.writeBoolean(id == SAVE);
            packet.writeNbt(logic.getData().write());
        });
    }

    @Override
    public void readUpdateInfo(int id, FriendlyByteBuf buffer) {
        if (id == DATA) {
            // Preserve the published 0.2.1 packet layout without resetting the client draft.
            buffer.readBoolean();
            receive(buffer);
        } else {
            super.readUpdateInfo(id, buffer);
        }
    }

    private void receive(FriendlyByteBuf buffer) {
        var tag = buffer.readNbt();
        if (tag == null) {
            return;
        }
        var data = WildcardPatternData.read(tag);
        logic.setData(data);
        if (!initialized) {
            input.setComponents(data.inputs());
            output.setComponents(data.outputs());
            initialized = true;
        }
        filter.refresh();
        preview.refresh();
    }

    public boolean transferRecipe(GTRecipe recipe, boolean doTransfer) {
        if (!initialized || !editor.isVisible() || !editor.isActive()) {
            return false;
        }
        var data = WildcardPatternData.fromRecipe(recipe);
        if (data == null) {
            return false;
        }
        if (doTransfer) {
            input.setComponents(data.inputs());
            output.setComponents(data.outputs());
        }
        return true;
    }

    private void openMaterials() {
        if (!initialized) {
            return;
        }
        var page = filter.createWidget(this::showEditor);
        editor.setVisible(false);
        editor.setActive(false);
        addWidget(page);
        setSize(page.getSizeWidth(), page.getSizeHeight());
        gui.setSize(page.getSizeWidth(), page.getSizeHeight());
    }

    private void showEditor() {
        for (var widget : List.copyOf(widgets)) {
            if (widget != editor) {
                removeWidget(widget);
            }
        }
        editor.setVisible(true);
        editor.setActive(true);
        setSize(WIDTH, HEIGHT);
        gui.setSize(WIDTH, HEIGHT);
    }
}
