package org.leodreamer.wildcard_pattern.gui;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.lowdragmc.lowdraglib.gui.ingredient.IGhostIngredientTarget;
import com.lowdragmc.lowdraglib.gui.ingredient.IRecipeIngredientSlot;
import com.lowdragmc.lowdraglib.gui.ingredient.Target;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import dev.emi.emi.api.stack.EmiStack;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AEIngredientSlot extends Widget implements IGhostIngredientTarget, IRecipeIngredientSlot {

    private final Supplier<@Nullable GenericStack> sample;
    private final @Nullable Consumer<@Nullable AEKey> onSelect;
    private final boolean showAmount;

    public AEIngredientSlot(int x, int y, Supplier<@Nullable GenericStack> sample,
                            @Nullable Consumer<@Nullable AEKey> onSelect, boolean showAmount) {
        super(x, y, 18, 18);
        this.sample = sample;
        this.onSelect = onSelect;
        this.showAmount = showAmount;
        setClientSideWidget();
    }

    @Override
    public void drawInBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        var position = getPosition();
        AEStyle.SLOT.draw(graphics, mouseX, mouseY, position.x, position.y, 18, 18);
        drawStack(graphics, position.x + 1, position.y + 1, sample.get(), showAmount);
        if (isMouseOverElement(mouseX, mouseY)) {
            graphics.fill(position.x + 1, position.y + 1, position.x + 17, position.y + 17, 0x60FFFFFF);
        }
    }

    public static void drawStack(GuiGraphics graphics, int x, int y, @Nullable GenericStack stack, boolean amount) {
        if (stack == null) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        AEKeyRendering.drawInGui(minecraft, graphics, x, y, stack.what());
        if (amount) {
            String text = Long.toString(stack.amount());
            graphics.pose().pushPose();
            graphics.pose().translate(x + 17, y + 10, 200);
            graphics.pose().scale(0.65f, 0.65f, 1);
            graphics.drawString(minecraft.font, text, -minecraft.font.width(text), 0, 0xFFFFFFFF);
            graphics.pose().popPose();
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        var stack = sample.get();
        setHoverTooltips(stack == null ? List.of() : AEKeyRendering.getTooltip(stack.what()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        var player = Minecraft.getInstance().player;
        if (onSelect == null || player == null || !isMouseOverElement(mouseX, mouseY) || button > 1) {
            return false;
        }
        onSelect.accept(button == 1 ? null : key(player.containerMenu.getCarried()));
        return true;
    }

    private static @Nullable AEKey key(Object ingredient) {
        if (ModList.get().isLoaded("jei") && ingredient instanceof ITypedIngredient<?> typed) {
            ingredient = typed.getIngredient();
        }
        if (ModList.get().isLoaded("emi") && ingredient instanceof EmiStack emi) {
            var fluid = emi.getKeyOfType(Fluid.class);
            if (fluid != null) {
                return AEFluidKey.of(new FluidStack(fluid, 1000, emi.getNbt()));
            }
            ingredient = emi.getItemStack();
        }
        if (ingredient instanceof ItemStack item) {
            var stack = GenericStack.fromItemStack(item);
            return stack == null ? null : stack.what();
        }
        return ingredient instanceof FluidStack fluid ? AEFluidKey.of(fluid) : null;
    }

    @Override
    public List<Target> getPhantomTargets(Object ingredient) {
        if (onSelect == null || key(ingredient) == null) {
            return List.of();
        }
        return List.of(new Target() {
            @Override
            public Rect2i getArea() {
                return toRectangleBox();
            }

            @Override
            public void accept(Object ingredient) {
                onSelect.accept(key(ingredient));
            }
        });
    }

    @Override
    public List<Object> getXEIIngredients() {
        var stack = sample.get();
        if (stack != null && stack.what() instanceof AEItemKey item) {
            return List.of(item.toStack());
        }
        if (stack != null && stack.what() instanceof AEFluidKey fluid) {
            return List.of(fluid.toStack(1000));
        }
        return List.of();
    }
}
