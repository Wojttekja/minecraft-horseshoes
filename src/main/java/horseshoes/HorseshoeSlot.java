package horseshoes;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.inventory.ArmorSlot;

/** The horseshoe slot in the horse screen, right below the horse armor. */
public final class HorseshoeSlot extends ArmorSlot {
	public static final int X = 8;
	public static final int Y = 54;

	private final AbstractHorse horse;

	public HorseshoeSlot(final AbstractHorse horse) {
		super(horse.createEquipmentSlotContainer(EquipmentSlot.FEET), horse, EquipmentSlot.FEET, 0, X, Y, Horseshoes.id("container/slot/horseshoes"));
		this.horse = horse;
	}

	@Override
	public boolean isActive() {
		return Horseshoes.canWear(this.horse);
	}

	@Override
	public Component getNarrationName() {
		return Component.translatable("narration.slot.name.horseshoes");
	}
}
