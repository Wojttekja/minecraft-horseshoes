package horseshoes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import horseshoes.Horseshoes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractHorse.class)
abstract class AbstractHorseMixin {
	@ModifyReturnValue(method = "canDispenserEquipIntoSlot", at = @At("RETURN"))
	private boolean horseshoes$dispenseHorseshoes(final boolean original, final EquipmentSlot slot) {
		return original || slot == EquipmentSlot.FEET && Horseshoes.canWear((LivingEntity)(Object)this);
	}
}
