package org.leodreamer.wildcard_pattern.wildcard;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.core.mixins.IngredientAccessor;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.GenericGTTag;
import org.leodreamer.wildcard_pattern.mixin.IngredientTagValueAccessor;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.TagIOComponent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record WildcardPatternData(List<IWildcardIOComponent> inputs, List<IWildcardIOComponent> outputs,
                                  Set<Material> blacklist) {

    public static final WildcardPatternData EMPTY = new WildcardPatternData(List.of(), List.of(), Set.of());

    public WildcardPatternData {
        inputs = inputs.stream().filter(component -> !component.isEmpty()).toList();
        outputs = outputs.stream().filter(component -> !component.isEmpty()).toList();
        blacklist = Set.copyOf(blacklist);
    }

    public static @Nullable WildcardPatternData fromRecipe(GTRecipe recipe) {
        var inputs = readContents(recipe.inputs, true);
        var outputs = readContents(recipe.outputs, false);
        if (inputs == null || inputs.isEmpty() || outputs == null || outputs.isEmpty()) {
            return null;
        }
        return new WildcardPatternData(inputs, outputs, Set.of());
    }

    private static @Nullable List<IWildcardIOComponent> readContents(
        Map<RecipeCapability<?>, List<Content>> contents, boolean input
    ) {
        var components = new ArrayList<IWildcardIOComponent>();
        for (var entry : contents.entrySet()) {
            var capability = entry.getKey();
            if (capability != ItemRecipeCapability.CAP && capability != FluidRecipeCapability.CAP) {
                continue;
            }
            for (var content : entry.getValue()) {
                if (!input && content.chance == 0) {
                    continue;
                }
                boolean catalyst = input && content.chance == 0;
                var component = capability == ItemRecipeCapability.CAP ? readItem(content.content, catalyst) :
                    readFluid(FluidRecipeCapability.CAP.of(content.content), catalyst);
                if (component == null || component.isEmpty()) {
                    return null;
                }
                components.add(component);
            }
        }
        return components;
    }

    private static @Nullable IWildcardIOComponent readItem(Object content, boolean catalyst) {
        var ingredient = ItemRecipeCapability.CAP.of(content);
        var stack = readItemStack(ingredient);
        long amount = stack == null ? 1 : stack.getCount();
        if (ingredient instanceof SizedIngredient sized) {
            amount = sized.getAmount();
        }
        if (!catalyst) {
            var tag = GenericGTTag.fromIngredient(ingredient);
            if (!tag.equals(GenericGTTag.EMPTY)) {
                return new TagIOComponent(tag, amount);
            }
        }
        return stack == null ? null : new SimpleIOComponent(AEItemKey.of(stack), amount);
    }

    private static @Nullable IWildcardIOComponent readFluid(FluidIngredient ingredient, boolean catalyst) {
        for (var stack : ingredient.getStacks()) {
            if (!stack.isEmpty()) {
                var key = AEFluidKey.of(stack.getFluid(), stack.getTag());
                var tag = catalyst ? GenericGTTag.EMPTY : GenericGTTag.fromKey(key);
                return tag.equals(GenericGTTag.EMPTY) ? new SimpleIOComponent(key, ingredient.getAmount()) :
                    new TagIOComponent(tag, ingredient.getAmount());
            }
        }
        return null;
    }

    private static @Nullable ItemStack readItemStack(Ingredient ingredient) {
        while (ingredient instanceof SizedIngredient sized) {
            ingredient = sized.getInner();
        }
        if (ingredient.isVanilla()) {
            for (var value : ((IngredientAccessor) ingredient).getValues()) {
                if (value instanceof Ingredient.TagValue) {
                    var tag = ((IngredientTagValueAccessor) value).wildcard_pattern$getTag();
                    for (var item : ForgeRegistries.ITEMS.tags().getTag(tag)) {
                        return new ItemStack(item);
                    }
                } else {
                    for (var stack : value.getItems()) {
                        if (!stack.isEmpty()) {
                            return stack;
                        }
                    }
                }
            }
            return null;
        }
        for (var stack : ingredient.getItems()) {
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return null;
    }

    public static WildcardPatternData read(CompoundTag tag) {
        var blacklist = new HashSet<Material>();
        for (var entry : tag.getList("blacklist", Tag.TAG_STRING)) {
            var id = ResourceLocation.tryParse(entry.getAsString());
            if (id != null) {
                var material = GTCEuAPI.materialManager.getMaterial(id.toString());
                if (material != null) {
                    blacklist.add(material);
                }
            }
        }
        return new WildcardPatternData(WildcardSerializers.read(tag, "in"), WildcardSerializers.read(tag, "out"), blacklist);
    }

    public CompoundTag write() {
        var tag = new CompoundTag();
        WildcardSerializers.write(inputs, tag, "in");
        WildcardSerializers.write(outputs, tag, "out");
        var list = new ListTag();
        blacklist.stream().sorted(Comparator.comparing(Material::getResourceLocation))
            .forEach(material -> list.add(StringTag.valueOf(material.getResourceLocation().toString())));
        tag.put("blacklist", list);
        return tag;
    }
}
