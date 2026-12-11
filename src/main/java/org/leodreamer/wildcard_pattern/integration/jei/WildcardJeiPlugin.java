package org.leodreamer.wildcard_pattern.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;
import org.leodreamer.wildcard_pattern.WildcardPattern;

import java.util.Objects;

@JeiPlugin
public class WildcardJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return Objects.requireNonNull(ResourceLocation.tryBuild(WildcardPattern.MOD_ID, "jei"));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addUniversalRecipeTransferHandler(new WildcardRecipeTransferHandler(registration.getTransferHelper()));
    }
}
