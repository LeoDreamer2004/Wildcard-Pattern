package org.leodreamer.wildcard_pattern.wildcard.impl;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.GenericGTTag;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record TagIOComponent(GenericGTTag tag, long amount) implements IWildcardIOComponent {

    public static TagIOComponent empty() {
        return new TagIOComponent(GenericGTTag.EMPTY, 1);
    }

    @Override
    public @Nullable GenericStack apply(Material material) {
        return tag.toGenericStack(material, amount);
    }

    @Override
    public boolean isEmpty() {
        return tag.equals(GenericGTTag.EMPTY) || amount <= 0;
    }

    @Override
    public TagIOComponent withAmount(long amount) {
        return new TagIOComponent(tag, amount);
    }

    @Override
    public TagIOComponent withKey(@Nullable AEKey key) {
        return new TagIOComponent(GenericGTTag.fromKey(key), amount);
    }

    @Override
    public IWildcardSerializer<IWildcardIOComponent> getSerializer() {
        return WildcardSerializers.IO_TAG;
    }

    public static class Serializer implements IWildcardSerializer<IWildcardIOComponent> {

        @Override
        public String key() {
            return "tag_prefix";
        }

        @Override
        public CompoundTag serialize(IWildcardIOComponent component) {
            var tagged = (TagIOComponent) component;
            var nbt = new CompoundTag();
            nbt.put("tag", tagged.tag.toNBT());
            nbt.putLong("amount", tagged.amount);
            return nbt;
        }

        @Override
        public IWildcardIOComponent deserialize(CompoundTag nbt) {
            return new TagIOComponent(GenericGTTag.fromNBT(nbt.getCompound("tag")), nbt.getLong("amount"));
        }
    }
}
