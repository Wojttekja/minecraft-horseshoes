package horseshoes.mixin;

import horseshoes.HorseshoeSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractMountInventoryMenu.class)
abstract class AbstractMountInventoryMenuMixin extends AbstractContainerMenu {
	@Shadow
	@Final
	protected Container mountContainer;

	private AbstractMountInventoryMenuMixin(final MenuType<?> type, final int containerId) {
		super(type, containerId);
	}

	/** Shift-click between the player's inventory and the horseshoe slot. */
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void horseshoes$quickMove(final Player player, final int slotIndex, final CallbackInfoReturnable<ItemStack> cir) {
		int shoeIndex = -1;
		for (int i = this.slots.size() - 1; i >= 0; i--) {
			if (this.slots.get(i) instanceof HorseshoeSlot) {
				shoeIndex = i;
				break;
			}
		}

		if (shoeIndex < 0) {
			return;
		}

		int playerStart = 2 + this.mountContainer.getContainerSize();
		Slot source = this.slots.get(slotIndex);
		Slot shoes = this.slots.get(shoeIndex);
		ItemStack stack = source.getItem();
		int from;
		int to;
		if (stack.isEmpty()) {
			return;
		} else if (slotIndex == shoeIndex) {
			from = playerStart;
			to = shoeIndex;
		} else if (slotIndex >= playerStart && !shoes.hasItem() && shoes.mayPlace(stack)) {
			from = shoeIndex;
			to = shoeIndex + 1;
		} else {
			return;
		}

		ItemStack clicked = stack.copy();
		if (!this.moveItemStackTo(stack, from, to, slotIndex == shoeIndex)) {
			cir.setReturnValue(ItemStack.EMPTY);
			return;
		}

		if (stack.isEmpty()) {
			source.setByPlayer(ItemStack.EMPTY);
		} else {
			source.setChanged();
		}

		cir.setReturnValue(clicked);
	}
}
