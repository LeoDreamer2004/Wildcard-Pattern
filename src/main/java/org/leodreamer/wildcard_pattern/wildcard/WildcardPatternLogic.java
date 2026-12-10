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
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WildcardPatternLogic {

    private final ItemStack stack;

    private WildcardPatternLogic(ItemStack stack) {
        this.stack = stack;
    }

    public static WildcardPatternLogic on(ItemStack stack) {
        return new WildcardPatternLogic(stack);
    }

    public WildcardPatternData getData() {
        return WildcardPatternData.read(stack.getOrCreateTag());
    }

    public void setData(WildcardPatternData data) {
        var tag = stack.getOrCreateTag();
        var updated = data.write();
        tag.put("in", updated.get("in"));
        tag.put("out", updated.get("out"));
        tag.put("blacklist", updated.get("blacklist"));
        tag.remove("filter");
    }

    public List<MaterialPattern> availablePatterns() {
        var data = getData();
        if (data.inputs().isEmpty() || data.outputs().isEmpty()) {
            return List.of();
        }
        return GTCEuAPI.materialManager.getRegisteredMaterials().stream()
            .sorted(Comparator.comparing(Material::getResourceLocation))
            .map(material -> {
                var input = createStacks(data.inputs(), material);
                var output = createStacks(data.outputs(), material);
                return input == null || output == null ? null : new MaterialPattern(material, input, output);
            })
            .filter(Objects::nonNull).toList();
    }

    private static @Nullable List<GenericStack> createStacks(List<IWildcardIOComponent> components, Material material) {
        var stacks = new ArrayList<GenericStack>(components.size());
        for (var component : components) {
            var stack = component.apply(material);
            if (stack == null || stack.amount() <= 0) {
                return null;
            }
            stacks.add(stack);
        }
        return stacks;
    }

    public Stream<IPatternDetails> generateAllPatterns(Level level) {
        var blacklist = getData().blacklist();
        return availablePatterns().stream()
            .filter(pattern -> !blacklist.contains(pattern.material().getResourceLocation()))
            .map(pattern -> PatternDetailsHelper.decodePattern(
                PatternDetailsHelper.encodeProcessingPattern(
                    pattern.inputs().toArray(GenericStack[]::new), pattern.outputs().toArray(GenericStack[]::new)), level))
            .filter(Objects::nonNull);
    }

    public static Stream<IPatternDetails> decodePatterns(ItemStack stack, Level level) {
        return on(stack).generateAllPatterns(level);
    }

    public record MaterialPattern(Material material, List<GenericStack> inputs, List<GenericStack> outputs) {}
}
