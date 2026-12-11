package org.leodreamer.wildcard_pattern.gui;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.core.mixins.IngredientAccessor;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.mixin.IngredientTagValueAccessor;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record GenericGTTag(@Nullable TagPrefix itemTag, @Nullable FluidStorageKey fluidTag) {

    public static final GenericGTTag EMPTY = new GenericGTTag(null, null);

    public String name() {
        return itemTag != null ? itemTag.name : fluidTag != null ? fluidTag.getResourceLocation().getPath() : "empty";
    }

    public @Nullable GenericStack toGenericStack(Material material, long amount) {
        if (amount <= 0) {
            return null;
        }
        AEKey key = null;
        if (itemTag != null) {
            var item = ChemicalHelper.get(itemTag, material);
            if (!item.isEmpty()) {
                key = AEItemKey.of(item);
            }
        } else if (fluidTag != null) {
            var fluid = getFluid(material, fluidTag);
            if (fluid != null) {
                key = AEFluidKey.of(fluid);
            }
        }
        return key == null ? null : new GenericStack(key, amount);
    }

    public CompoundTag toNBT() {
        var nbt = new CompoundTag();
        if (itemTag != null) {
            nbt.putString("item", itemTag.name);
        } else if (fluidTag != null) {
            nbt.putString("fluid", fluidTag.getResourceLocation().toString());
        }
        return nbt;
    }

    public static GenericGTTag fromNBT(CompoundTag nbt) {
        if (nbt.contains("item")) {
            for (var prefix : TagPrefix.values()) {
                if (prefix.name.equals(nbt.getString("item"))) {
                    return new GenericGTTag(prefix, null);
                }
            }
        } else {
            var id = ResourceLocation.tryParse(nbt.getString("fluid"));
            if (id != null) {
                var key = FluidStorageKey.getByName(id);
                if (key != null) {
                    return new GenericGTTag(null, key);
                }
            }
        }
        return EMPTY;
    }

    public static GenericGTTag fromIngredient(Ingredient ingredient) {
        while (ingredient instanceof SizedIngredient sized) {
            ingredient = sized.getInner();
        }
        // Resolve tag definitions before Forge expands empty tags into barrier display stacks.
        if (ingredient.isVanilla()) {
            for (var value : ((IngredientAccessor) ingredient).getValues()) {
                if (value instanceof Ingredient.TagValue) {
                    var tag = ((IngredientTagValueAccessor) value).wildcard_pattern$getTag();
                    var entry = ChemicalHelper.getMaterialEntry(tag);
                    if (entry != null && entry.tagPrefix() != null && !"null".equals(entry.tagPrefix().name)) {
                        return new GenericGTTag(entry.tagPrefix(), null);
                    }
                }
            }
        }
        for (var stack : ingredient.getItems()) {
            var tag = fromKey(AEItemKey.of(stack));
            if (!tag.equals(EMPTY)) {
                return tag;
            }
        }
        return EMPTY;
    }

    public static GenericGTTag fromKey(@Nullable AEKey key) {
        if (key instanceof AEItemKey item) {
            var prefix = ChemicalHelper.getPrefix(item.getItem());
            if (prefix != null && !"null".equals(prefix.name)) {
                return new GenericGTTag(prefix, null);
            }
        } else if (key instanceof AEFluidKey fluid) {
            for (var material : GTCEuAPI.materialManager.getRegisteredMaterials()) {
                for (var storage : FluidStorageKey.allKeys()) {
                    if (getFluid(material, storage) == fluid.getFluid()) {
                        return new GenericGTTag(null, storage);
                    }
                }
            }
        }
        return EMPTY;
    }

    private static @Nullable Fluid getFluid(Material material, FluidStorageKey storage) {
        return material.hasProperty(PropertyKey.FLUID) ? material.getProperty(PropertyKey.FLUID).getStorage().get(storage) : null;
    }
}
