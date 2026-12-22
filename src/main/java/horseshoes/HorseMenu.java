package horseshoes;

import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Material;
import org.bukkit.craftbukkit.entity.CraftAbstractHorse;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.InventoryView;
import org.jspecify.annotations.Nullable;

/**
 * A horse screen with a horseshoe slot, shown to the client as a three-row chest. Slots sit where the vanilla horse
 * screen has them: equipment in the first column, the chest of a donkey or mule in the last five.
 *
 * <p>Every slot reads and writes the horse itself. Nothing is copied, so nothing can be duplicated or lost.
 */
final class HorseMenu extends AbstractContainerMenu {
	private static final int SIZE = 27;
	private static final int FIRST_CHEST_COLUMN = 4;

	private final AbstractHorse horse;
	private final Container chest;
	private final InventoryView view;

	private HorseMenu(final int containerId, final Inventory playerInventory, final AbstractHorse horse, final boolean pack) {
		super(MenuType.GENERIC_9x3, containerId);
		this.horse = horse;
		this.chest = horse.inventory;
		HorseContainer container = new HorseContainer(horse, pack ? ItemStack.EMPTY : filler());
		for (int i = 0; i < SIZE; i++) {
			int x = 8 + i % 9 * 18;
			int y = 18 + i / 9 * 18;
			EquipmentSlot equipment = equipmentSlot(horse, i);
			if (equipment != null) {
				this.addSlot(new EquipmentMenuSlot(container, horse, equipment, i, x, y));
			} else if (chestIndex(horse, i) >= 0) {
				this.addSlot(new Slot(container, i, x, y, Slot.Section.CONTAINER));
			} else {
				this.addSlot(new BlockedSlot(container, i, x, y));
			}
		}

		this.addStandardInventorySlots(playerInventory, 8, 85);
		this.view = new CraftInventoryView<>(playerInventory.player.getBukkitEntity(), new CraftInventory(container), this);
	}

	static void open(final org.bukkit.entity.Player bukkitPlayer, final org.bukkit.entity.AbstractHorse bukkitHorse, final boolean pack) {
		ServerPlayer player = ((CraftPlayer)bukkitPlayer).getHandle();
		AbstractHorse horse = ((CraftAbstractHorse)bukkitHorse).getHandle();
		Component title = pack ? title(horse) : horse.getDisplayName();
		player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HorseMenu(id, inventory, horse, pack), title));
	}

	@Override
	public InventoryView getBukkitView() {
		return this.view;
	}

	@Override
	public boolean stillValid(final Player player) {
		return Horseshoe.canWear(this.horse.getBukkitEntity())
			&& !this.horse.isRemoved()
			&& !this.horse.hasInventoryChanged(this.chest)
			&& player.isWithinEntityInteractionRange(this.horse, 4.0);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		Slot slot = this.slots.get(slotIndex);
		if (!slot.hasItem() || slot instanceof BlockedSlot) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack clicked = stack.copy();
		int hotbar = SIZE + 27;
		int end = this.slots.size();
		boolean moved;
		if (slotIndex < SIZE) {
			moved = this.moveItemStackTo(stack, SIZE, end, true);
		} else {
			// Equipment first, or horseshoes would land in a mule's chest.
			moved = this.moveItemStackTo(stack, 0, 1, false)
				|| this.moveItemStackTo(stack, 9, 10, false)
				|| this.moveItemStackTo(stack, 18, 19, false)
				|| this.moveItemStackTo(stack, 0, SIZE, false)
				|| (slotIndex < hotbar ? this.moveItemStackTo(stack, hotbar, end, false) : this.moveItemStackTo(stack, SIZE, hotbar, false));
		}

		if (!moved) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		return clicked;
	}

	/** The equipment at this position of the screen, or null when this animal has none there. */
	private static @Nullable EquipmentSlot equipmentSlot(final AbstractHorse horse, final int index) {
		return switch (index) {
			case 0 -> horse.is(EntityTypeTags.CAN_EQUIP_SADDLE) ? EquipmentSlot.SADDLE : null;
			case 9 -> horse.is(EntityTypeTags.CAN_WEAR_HORSE_ARMOR) ? EquipmentSlot.BODY : null;
			case 18 -> EquipmentSlot.FEET;
			default -> null;
		};
	}

	/** The index in the animal's own chest at this position of the screen, or -1. */
	private static int chestIndex(final AbstractHorse horse, final int index) {
		int columns = horse.getInventoryColumns();
		int column = index % 9 - FIRST_CHEST_COLUMN;
		return column >= 0 && column < columns ? column + index / 9 * columns : -1;
	}

	private static ItemStack filler() {
		ItemStack pane = CraftItemStack.asNMSCopy(new org.bukkit.inventory.ItemStack(Material.GRAY_STAINED_GLASS_PANE));
		pane.set(DataComponents.ITEM_NAME, Component.empty());
		return pane;
	}

	/** Draws the horse screen over the chest with glyphs of the resource pack; the client puts items on top of the title. */
	private static Component title(final AbstractHorse horse) {
		Glyphs glyphs = new Glyphs();
		glyphs.draw('\uE010', 7, 162);
		if (horse.getInventoryColumns() > 0) {
			glyphs.draw('\uE011', 79, 90);
		}

		for (int row = 0; row < 3; row++) {
			EquipmentSlot equipment = equipmentSlot(horse, row * 9);
			if (equipment != null) {
				glyphs.draw((char)('\uE020' + row), 7, 18);
				if (horse.getItemBySlot(equipment).isEmpty()) {
					glyphs.draw((char)('\uE030' + row), 8, 15);
				}
			}
		}

		glyphs.moveTo(Glyphs.TITLE_X);
		Style style = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("horseshoes", "gui"))).withColor(0xFFFFFF);
		return Component.empty().append(Component.literal(glyphs.text.toString()).withStyle(style)).append(horse.getDisplayName());
	}

	/** Places glyphs at absolute positions by moving the text cursor left. */
	private static final class Glyphs {
		static final int TITLE_X = 8;

		final StringBuilder text = new StringBuilder();
		private int cursor = TITLE_X;

		void draw(final char glyph, final int x, final int width) {
			this.moveTo(x);
			this.text.append(glyph);
			this.cursor += width + 1;
		}

		void moveTo(final int x) {
			int distance = this.cursor - x;
			for (int bit = 7; bit >= 0; bit--) {
				for (; distance >= 1 << bit; distance -= 1 << bit) {
					this.text.append((char)('\uE000' + bit));
				}
			}

			this.cursor = x;
		}
	}

	/** Maps the 27 positions of the screen to the animal's real equipment and chest. */
	private static final class HorseContainer extends SimpleContainer {
		private final @Nullable Container[] targets = new Container[SIZE];
		private final int[] indices = new int[SIZE];
		private final ItemStack filler;

		HorseContainer(final AbstractHorse horse, final ItemStack filler) {
			super(SIZE);
			this.filler = filler;
			for (int i = 0; i < SIZE; i++) {
				EquipmentSlot equipment = equipmentSlot(horse, i);
				int chestIndex = chestIndex(horse, i);
				if (equipment != null) {
					this.targets[i] = horse.createEquipmentSlotContainer(equipment);
				} else if (chestIndex >= 0) {
					this.targets[i] = horse.inventory;
					this.indices[i] = chestIndex;
				}
			}
		}

		@Override
		public ItemStack getItem(final int slot) {
			return this.targets[slot] == null ? this.filler : this.targets[slot].getItem(this.indices[slot]);
		}

		@Override
		public void setItem(final int slot, final ItemStack stack) {
			if (this.targets[slot] != null) {
				this.targets[slot].setItem(this.indices[slot], stack);
			}
		}

		@Override
		public ItemStack removeItem(final int slot, final int count) {
			return this.targets[slot] == null ? ItemStack.EMPTY : this.targets[slot].removeItem(this.indices[slot], count);
		}

		@Override
		public ItemStack removeItemNoUpdate(final int slot) {
			return this.targets[slot] == null ? ItemStack.EMPTY : this.targets[slot].removeItemNoUpdate(this.indices[slot]);
		}

		@Override
		public List<ItemStack> getContents() {
			return IntStream.range(0, SIZE).mapToObj(this::getItem).toList();
		}

		@Override
		public boolean isEmpty() {
			return IntStream.range(0, SIZE).allMatch(i -> this.targets[i] == null || this.getItem(i).isEmpty());
		}

		@Override
		public void clearContent() {
			for (int i = 0; i < SIZE; i++) {
				this.setItem(i, ItemStack.EMPTY);
			}
		}

		@Override
		public void setChanged() {
			for (Container target : this.targets) {
				if (target != null) {
					target.setChanged();
				}
			}
		}
	}

	private static final class EquipmentMenuSlot extends ArmorSlot {
		private final EquipmentSlot equipment;

		EquipmentMenuSlot(final Container container, final AbstractHorse horse, final EquipmentSlot equipment, final int index, final int x, final int y) {
			super(container, horse, equipment, index, x, y, null);
			this.equipment = equipment;
		}

		@Override
		public boolean mayPlace(final ItemStack stack) {
			// The game itself would let a horse wear ordinary boots.
			return super.mayPlace(stack) && (this.equipment != EquipmentSlot.FEET || Horseshoe.is(CraftItemStack.asBukkitCopy(stack)));
		}
	}

	private static final class BlockedSlot extends Slot {
		BlockedSlot(final Container container, final int index, final int x, final int y) {
			super(container, index, x, y, Slot.Section.CONTAINER);
		}

		@Override
		public boolean mayPlace(final ItemStack stack) {
			return false;
		}

		@Override
		public boolean mayPickup(final Player player) {
			return false;
		}
	}
}
