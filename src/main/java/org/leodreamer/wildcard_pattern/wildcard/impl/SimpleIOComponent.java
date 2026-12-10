package org.leodreamer.wildcard_pattern.wildcard.impl;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record SimpleIOComponent(@Nullable AEKey key, long amount) implements IWildcardIOComponent {

    public static SimpleIOComponent empty() {
        return new SimpleIOComponent(null, 1);
    }

    @Override
    public @Nullable GenericStack apply(Material material) {
        return key == null || amount <= 0 ? null : new GenericStack(key, amount);
    }

    @Override
    public boolean isEmpty() {
        return key == null || amount <= 0;
    }

    @Override
    public SimpleIOComponent withAmount(long amount) {
        return new SimpleIOComponent(key, amount);
    }

    @Override
    public SimpleIOComponent withKey(@Nullable AEKey key) {
        return new SimpleIOComponent(key, amount);
    }

    @Override
    public IWildcardSerializer<IWildcardIOComponent> getSerializer() {
        return WildcardSerializers.IO_SIMPLE;
    }

    public static class Serializer implements IWildcardSerializer<IWildcardIOComponent> {

        @Override
        public String key() {
            return "simple";
        }

        @Override
        public CompoundTag serialize(IWildcardIOComponent component) {
            var simple = (SimpleIOComponent) component;
            return GenericStack.writeTag(simple.key == null ? null : new GenericStack(simple.key, simple.amount));
        }

        @Override
        public IWildcardIOComponent deserialize(CompoundTag nbt) {
            var stack = GenericStack.readTag(nbt);
            return stack == null ? empty() : new SimpleIOComponent(stack.what(), stack.amount());
        }
    }
}
