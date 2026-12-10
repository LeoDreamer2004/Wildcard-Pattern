package org.leodreamer.wildcard_pattern.wildcard;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable.IWildcardSerializer;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.TagIOComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WildcardSerializers {

    public static final IWildcardSerializer<IWildcardIOComponent> IO_SIMPLE = new SimpleIOComponent.Serializer();
    public static final IWildcardSerializer<IWildcardIOComponent> IO_TAG = new TagIOComponent.Serializer();
    private static final Map<String, IWildcardSerializer<IWildcardIOComponent>> SERIALIZERS =
        Map.of(IO_SIMPLE.key(), IO_SIMPLE, IO_TAG.key(), IO_TAG);

    private WildcardSerializers() {}

    public static List<IWildcardIOComponent> read(CompoundTag tag, String key) {
        var components = new ArrayList<IWildcardIOComponent>();
        for (var entry : tag.getList(key, Tag.TAG_COMPOUND)) {
            var compound = (CompoundTag) entry;
            var serializer = SERIALIZERS.get(compound.getString("type"));
            if (serializer != null) {
                var component = serializer.deserialize(compound.getCompound("data"));
                if (!component.isEmpty()) {
                    components.add(component);
                }
            }
        }
        return List.copyOf(components);
    }

    public static void write(List<IWildcardIOComponent> components, CompoundTag tag, String key) {
        var list = new ListTag();
        for (var component : components) {
            if (!component.isEmpty()) {
                var serializer = component.getSerializer();
                var entry = new CompoundTag();
                entry.putString("type", serializer.key());
                entry.put("data", serializer.serialize(component));
                list.add(entry);
            }
        }
        tag.put(key, list);
    }
}
