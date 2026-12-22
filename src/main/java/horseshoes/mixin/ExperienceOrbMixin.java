package horseshoes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import horseshoes.Horseshoes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
	/** Mending: experience left over after the rider's own gear repairs the horseshoes of the ridden horse. */
	@ModifyReturnValue(method = "repairPlayerItems", at = @At("RETURN"))
	private int horseshoes$mendHorseshoes(final int remaining, final ServerPlayer player, final int amount) {
		if (remaining <= 0 || !(player.getVehicle() instanceof AbstractHorse horse)) {
			return remaining;
		}

		ItemStack shoes = horse.getItemBySlot(EquipmentSlot.FEET);
		if (!shoes.is(Horseshoes.HORSESHOES) || !shoes.isDamaged() || !EnchantmentHelper.has(shoes, EnchantmentEffectComponents.REPAIR_WITH_XP)) {
			return remaining;
		}

		int repairable = EnchantmentHelper.modifyDurabilityToRepairFromXp(player.level(), shoes, remaining);
		int repair = Math.min(repairable, shoes.getDamageValue());
		if (repair <= 0) {
			return remaining;
		}

		shoes.setDamageValue(shoes.getDamageValue() - repair);
		return remaining - repair * remaining / repairable;
	}
}
