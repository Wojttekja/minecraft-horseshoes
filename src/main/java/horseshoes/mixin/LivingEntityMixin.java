package horseshoes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import horseshoes.Horseshoes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@Shadow
	protected abstract void doHurtEquipment(DamageSource damageSource, float damage, EquipmentSlot... slots);

	@ModifyReturnValue(method = "isEquippableInSlot", at = @At("RETURN"))
	private boolean horseshoes$restrictFeetSlot(final boolean original, final ItemStack stack, final EquipmentSlot slot) {
		return original && (slot != EquipmentSlot.FEET || Horseshoes.allowsFeetItem((LivingEntity)(Object)this, stack));
	}

	@ModifyReturnValue(method = "canEquipWithDispenser", at = @At("RETURN"))
	private boolean horseshoes$restrictDispenser(final boolean original, final ItemStack stack) {
		if (!original) {
			return false;
		}

		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable == null || equippable.slot() != EquipmentSlot.FEET || Horseshoes.allowsFeetItem((LivingEntity)(Object)this, stack);
	}

	/** Horses only wear down their body armor in vanilla, so wear the horseshoes down here, as boots do. */
	@Inject(
		method = "getDamageAfterArmorAbsorb",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtArmor(Lnet/minecraft/world/damagesource/DamageSource;F)V")
	)
	private void horseshoes$hurtHorseshoes(final DamageSource source, final float damage, final CallbackInfoReturnable<Float> cir) {
		if ((Object)this instanceof AbstractHorse) {
			this.doHurtEquipment(source, damage, EquipmentSlot.FEET);
		}
	}
}
