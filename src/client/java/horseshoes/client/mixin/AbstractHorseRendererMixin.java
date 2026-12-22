package horseshoes.client.mixin;

import horseshoes.client.HorseshoesClient;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorseRenderer.class)
abstract class AbstractHorseRendererMixin {
	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/animal/equine/AbstractHorse;Lnet/minecraft/client/renderer/entity/state/EquineRenderState;F)V",
		at = @At("TAIL")
	)
	private void horseshoes$extract(final AbstractHorse horse, final EquineRenderState state, final float partialTicks, final CallbackInfo ci) {
		state.setData(HorseshoesClient.WORN_HORSESHOES, horse.getItemBySlot(EquipmentSlot.FEET).copy());
	}
}
