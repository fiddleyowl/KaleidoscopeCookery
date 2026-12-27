package com.github.ysbbbbbb.kaleidoscopecookery.inventory.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.ItemStackHandler;

public record RecipeBinderTooltip(ItemStackHandler handler, int selectedSlot) implements TooltipComponent {
}
