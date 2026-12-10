package org.leodreamer.wildcard_pattern;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IItemUIFactory;
import com.lowdragmc.lowdraglib.gui.factory.HeldItemUIFactory;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.TagTranslation;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardIOEditor;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardPatternUI;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.TagIOComponent;

import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WildcardPatternBehavior implements IItemUIFactory, IAddInformation {

    @RegisterLanguage("Blacklisted materials: %s")
    private static final String BLACKLIST = "item.wildcard_pattern.blacklist";

    @Override
    public ModularUI createUI(HeldItemUIFactory.HeldItemHolder holder, Player player) {
        var hand = holder.getHand();
        var stack = player.getItemInHand(hand);
        return new ModularUI(WildcardPatternUI.WIDTH, WildcardPatternUI.HEIGHT, holder, player)
            .widget(new WildcardPatternUI(stack, saved -> player.setItemInHand(hand, saved)));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        var data = WildcardPatternLogic.on(stack).getData();
        addEntries(tooltip, WildcardIOEditor.INPUT, data.inputs());
        addEntries(tooltip, WildcardIOEditor.OUTPUT, data.outputs());
        tooltip.add(Component.translatable(BLACKLIST, data.blacklist().size()));
    }

    private static void addEntries(List<Component> tooltip, String title, List<IWildcardIOComponent> components) {
        if (!components.isEmpty()) {
            tooltip.add(Component.translatable(title));
            for (var component : components) {
                Component name;
                if (component instanceof TagIOComponent tag) {
                    name = TagTranslation.translate(tag.tag());
                } else if (component instanceof SimpleIOComponent simple && simple.key() != null) {
                    name = simple.key().getDisplayName();
                } else {
                    continue;
                }
                tooltip.add(Component.literal("  ").append(name).append(" × " + component.amount()));
            }
        }
    }
}
