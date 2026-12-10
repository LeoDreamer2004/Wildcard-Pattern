package org.leodreamer.wildcard_pattern.wildcard.feature;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import net.minecraft.MethodsReturnNonnullByDefault;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWildcardIOComponent extends IWildcardSerializable<IWildcardIOComponent> {

    @Nullable GenericStack apply(Material material);
    long amount();
    boolean isEmpty();
    IWildcardIOComponent withAmount(long amount);
    IWildcardIOComponent withKey(@Nullable AEKey key);
}
