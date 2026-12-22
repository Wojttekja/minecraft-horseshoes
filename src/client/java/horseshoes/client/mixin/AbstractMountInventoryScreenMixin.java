package horseshoes.client.mixin;

import horseshoes.HorseshoeSlot;
import horseshoes.Horseshoes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMountInventoryScreen.class)
abstract class AbstractMountInventoryScreenMixin<T extends AbstractMountInventoryMenu> extends AbstractContainerScreen<T> {
	@Shadow
	@Final
	protected LivingEntity mount;

	private AbstractMountInventoryScreenMixin(final T menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title);
	}

	@Shadow
	protected abstract void extractSlot(GuiGraphicsExtractor graphics, int x, int y);

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void horseshoes$drawSlot(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
		if (Horseshoes.canWear(this.mount)) {
			int left = (this.width - this.imageWidth) / 2;
			int top = (this.height - this.imageHeight) / 2;
			this.extractSlot(graphics, left + HorseshoeSlot.X - 1, top + HorseshoeSlot.Y - 1);
		}
	}
}
