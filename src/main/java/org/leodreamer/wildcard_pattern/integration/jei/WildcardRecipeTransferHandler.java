package org.leodreamer.wildcard_pattern.integration.jei;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.jei.recipe.GTRecipeWrapper;
import com.lowdragmc.lowdraglib.gui.modular.ModularUIContainer;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardPatternUI;

import java.util.Optional;

public class WildcardRecipeTransferHandler implements IUniversalRecipeTransferHandler<ModularUIContainer> {

    private final IRecipeTransferHandlerHelper helper;

    public WildcardRecipeTransferHandler(IRecipeTransferHandlerHelper helper) {
        this.helper = helper;
    }

    @Override
    public Class<ModularUIContainer> getContainerClass() {
        return ModularUIContainer.class;
    }

    @Override
    public Optional<MenuType<ModularUIContainer>> getMenuType() {
        return Optional.of(ModularUIContainer.MENUTYPE);
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(
        ModularUIContainer menu, Object recipe, IRecipeSlotsView slots,
        Player player, boolean maxTransfer, boolean doTransfer
    ) {
        var gtRecipe = recipe instanceof GTRecipeWrapper wrapper ? wrapper.recipe :
            recipe instanceof GTRecipe gt ? gt : null;
        if (gtRecipe != null) {
            for (var editor : menu.getModularUI().mainGroup.getWidgetsByType(WildcardPatternUI.class)) {
                if (editor.transferRecipe(gtRecipe, doTransfer)) {
                    return null;
                }
            }
        }
        return helper.createInternalError();
    }
}
