package org.leodreamer.wildcard_pattern.wildcard;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WildcardPatternLogic {

    private final ItemStack stack;
    @Nullable
    private WildcardPatternData data;
    private WildcardPatternData materialData = WildcardPatternData.EMPTY;
    private List<WildcardMaterialPattern> materials = List.of();
    @Nullable
    private List<WildcardMaterialPattern> stableMaterials;

    private WildcardPatternLogic(ItemStack stack) {
        this.stack = stack;
    }

    public static WildcardPatternLogic on(ItemStack stack) {
        return new WildcardPatternLogic(stack);
    }

    public WildcardPatternData getData() {
        if (data == null) {
            data = WildcardPatternData.read(stack.getOrCreateTag());
        }
        return data;
    }

    public void setData(WildcardPatternData data) {
        var tag = stack.getOrCreateTag();
        tag.merge(data.write());
        tag.remove("filter");
        this.data = data;
    }

    public List<WildcardMaterialPattern> getMaterialPatterns(boolean stable) {
        var data = getData();
        if (!materialData.inputs().equals(data.inputs()) || !materialData.outputs().equals(data.outputs())) {
            materials = data.inputs().isEmpty() || data.outputs().isEmpty() ? List.of() :
                GTCEuAPI.materialManager.getRegisteredMaterials().stream()
                    .map(material -> WildcardMaterialPattern.create(material, data))
                    .filter(Objects::nonNull)
                    .toList();
            stableMaterials = null;
            materialData = data;
        }
        if (!stable) {
            return materials;
        }
        if (stableMaterials == null) {
            stableMaterials = materials.stream()
                .sorted(Comparator.comparing(pattern -> pattern.material().getResourceLocation()))
                .toList();
        }
        return stableMaterials;
    }

    public boolean isMaterialEnabled(WildcardMaterialPattern pattern) {
        return !getData().blacklist().contains(pattern.material());
    }

    public boolean setMaterialEnabled(Material material, boolean enabled) {
        var data = getData();
        var blacklist = new HashSet<>(data.blacklist());
        boolean changed = enabled ? blacklist.remove(material) : blacklist.add(material);
        if (changed) {
            setData(new WildcardPatternData(data.inputs(), data.outputs(), blacklist));
        }
        return changed;
    }

    public Stream<IPatternDetails> generateAllPatterns(Level level) {
        return generateAllPatterns(level, false);
    }

    public Stream<IPatternDetails> generateAllPatterns(Level level, boolean stable) {
        return getMaterialPatterns(stable).stream()
            .filter(this::isMaterialEnabled)
            .map(pattern -> {
                var encoded = PatternDetailsHelper.encodeProcessingPattern(
                    pattern.inputs().toArray(GenericStack[]::new), pattern.outputs().toArray(GenericStack[]::new));
                return PatternDetailsHelper.decodePattern(encoded, level);
            })
            .filter(Objects::nonNull);
    }
}
