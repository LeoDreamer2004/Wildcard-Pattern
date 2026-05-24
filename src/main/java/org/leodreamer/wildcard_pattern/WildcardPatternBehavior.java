package org.leodreamer.wildcard_pattern;

import com.gregtechceu.gtceu.api.item.component.IItemUIFactory;
import com.lowdragmc.lowdraglib.gui.factory.HeldItemUIFactory;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardFancyUIProvider;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardHeldItemUI;

import java.util.function.Consumer;

@DataGenScanned
public class WildcardPatternBehavior implements IItemUIFactory {

    @Override
    public ModularUI createUI(HeldItemUIFactory.HeldItemHolder heldItemHolder, Player player) {
        InteractionHand hand = heldItemHolder.getHand();
        ItemStack stack = player.getItemInHand(hand);

        WildcardPatternLogic logic = WildcardPatternLogic.on(stack);

        Consumer<ItemStack> save = s -> player.setItemInHand(hand, s);
        int heldSlotIndex = hand == InteractionHand.MAIN_HAND
            ? player.getInventory().selected
            : 40; // offhand slot index

        WildcardFancyUIProvider provider = new WildcardFancyUIProvider(logic, player.level(), save, heldSlotIndex);

        return new ModularUI(176, 166, heldItemHolder, player)
            .widget(new WildcardHeldItemUI(provider, 176, 166));
    }
}
