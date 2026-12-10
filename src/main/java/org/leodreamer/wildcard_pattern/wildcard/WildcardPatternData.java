package org.leodreamer.wildcard_pattern.wildcard;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record WildcardPatternData(List<IWildcardIOComponent> inputs, List<IWildcardIOComponent> outputs,
                                  Set<ResourceLocation> blacklist) {

    public WildcardPatternData {
        inputs = inputs.stream().filter(component -> !component.isEmpty()).toList();
        outputs = outputs.stream().filter(component -> !component.isEmpty()).toList();
        blacklist = Set.copyOf(blacklist);
    }

    public static WildcardPatternData read(CompoundTag tag) {
        var blacklist = new HashSet<ResourceLocation>();
        for (var entry : tag.getList("blacklist", Tag.TAG_STRING)) {
            var id = ResourceLocation.tryParse(entry.getAsString());
            if (id != null) {
                blacklist.add(id);
            }
        }
        return new WildcardPatternData(WildcardSerializers.read(tag, "in"), WildcardSerializers.read(tag, "out"), blacklist);
    }

    public CompoundTag write() {
        var tag = new CompoundTag();
        WildcardSerializers.write(inputs, tag, "in");
        WildcardSerializers.write(outputs, tag, "out");
        var list = new ListTag();
        blacklist.stream().sorted().forEach(id -> list.add(StringTag.valueOf(id.toString())));
        tag.put("blacklist", list);
        return tag;
    }
}
