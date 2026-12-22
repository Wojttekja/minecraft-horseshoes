package horseshoes.mixin;

import horseshoes.HorseshoeSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HorseInventoryMenu.class)
abstract class HorseInventoryMenuMixin extends AbstractMountInventoryMenu {
	private HorseInventoryMenuMixin(final int containerId, final Inventory playerInventory, final Container mountInventory, final LivingEntity mount) {
		super(containerId, playerInventory, mountInventory, mount);
	}

	/** Added last so that the indices of all vanilla slots stay unchanged. */
	@Inject(method = "<init>", at = @At("TAIL"))
	private void horseshoes$addSlot(
		final int containerId,
		final Inventory playerInventory,
		final Container horseInventory,
		final AbstractHorse horse,
		final int inventoryColumns,
		final CallbackInfo ci
	) {
		this.addSlot(new HorseshoeSlot(horse));
	}
}
