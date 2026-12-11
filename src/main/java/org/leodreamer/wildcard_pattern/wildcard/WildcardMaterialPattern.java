package org.leodreamer.wildcard_pattern.wildcard;

import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import net.minecraft.MethodsReturnNonnullByDefault;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record WildcardMaterialPattern(Material material, List<GenericStack> inputs, List<GenericStack> outputs) {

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

    public static @Nullable WildcardMaterialPattern create(Material material, WildcardPatternData data) {
        var inputs = createStacks(data.inputs(), material);
        if (inputs == null || inputs.isEmpty()) {
            return null;
        }
        var outputs = createStacks(data.outputs(), material);
        if (outputs == null || outputs.isEmpty()) {
            return null;
        }
        return new WildcardMaterialPattern(material, inputs, outputs);
    }
}
