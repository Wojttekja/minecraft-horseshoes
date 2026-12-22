package horseshoes;

import java.util.Collection;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.block.data.type.Dispenser;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.tag.DamageTypeTags;
import org.jspecify.annotations.Nullable;

/** Everything the vanilla game does not already do for boots worn by a horse. */
final class HorseshoesListener implements Listener {
	private final HorseshoesPlugin plugin;

	HorseshoesListener(final HorseshoesPlugin plugin) {
		this.plugin = plugin;
	}

	@EventHandler
	public void onJoin(final PlayerJoinEvent event) {
		event.getPlayer().discoverRecipes(this.plugin.recipes());
	}

	/** Vanilla would let players shoe foals and wild donkeys. */
	@EventHandler(ignoreCancelled = true)
	public void onInteract(final PlayerInteractEntityEvent event) {
		if (event.getRightClicked() instanceof AbstractHorse horse
			&& Horseshoe.is(event.getPlayer().getInventory().getItem(event.getHand()))
			&& !Horseshoe.canWear(horse)) {
			event.setCancelled(true);
		}
	}

	/** Hits wear horseshoes down as they do boots; vanilla only damages horse armor. */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onDamage(final EntityDamageEvent event) {
		if (event.getEntity() instanceof AbstractHorse horse
			&& event.getDamage() > 0.0
			&& Horseshoe.is(horse.getEquipment().getBoots())
			&& !DamageTypeTags.BYPASSES_ARMOR.isTagged(event.getDamageSource().getDamageType())) {
			horse.damageItemStack(EquipmentSlot.FEET, (int)Math.max(1.0, event.getDamage() / 4.0));
		}
	}

	/** Mending: experience left over after the rider's own gear repairs the horseshoes of the ridden horse. */
	@EventHandler(priority = EventPriority.HIGH)
	public void onExperience(final PlayerExpChangeEvent event) {
		if (event.getAmount() <= 0 || !(event.getSource() instanceof ExperienceOrb) || !(event.getPlayer().getVehicle() instanceof AbstractHorse horse)) {
			return;
		}

		ItemStack shoes = horse.getEquipment().getBoots();
		if (!Horseshoe.is(shoes) || !shoes.containsEnchantment(Enchantment.MENDING)) {
			return;
		}

		int damage = shoes.getDataOrDefault(DataComponentTypes.DAMAGE, 0);
		int repair = Math.min(event.getAmount() * 2, damage);
		if (repair > 0) {
			shoes.setData(DataComponentTypes.DAMAGE, damage - repair);
			horse.getEquipment().setBoots(shoes, true);
			event.setAmount(event.getAmount() - repair / 2);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onDispense(final BlockDispenseEvent event) {
		ItemStack item = event.getItem();
		if (!Horseshoe.is(item) || !(event.getBlock().getBlockData() instanceof Dispenser dispenser)) {
			return;
		}

		Block block = event.getBlock();
		Collection<AbstractHorse> horses = horsesIn(block.getRelative(dispenser.getFacing()));
		if (horses.isEmpty()) {
			return;
		}

		// The dispenser still holds the item during the event, so move it once the event is over.
		event.setCancelled(true);
		AbstractHorse horse = horses.iterator().next();
		ItemStack shoes = item.asOne();
		this.plugin.getServer().getScheduler().runTask(this.plugin, () -> {
			if (canBeShod(horse) && block.getState(false) instanceof Container container && container.getInventory().removeItem(shoes.clone()).isEmpty()) {
				horse.getEquipment().setBoots(shoes);
				horse.getEquipment().setBootsDropChance(2.0F);
			}
		});
	}

	private static Collection<AbstractHorse> horsesIn(final Block block) {
		return block.getWorld().getNearbyEntitiesByType(AbstractHorse.class, block.getLocation().toCenterLocation(), 0.5, HorseshoesListener::canBeShod);
	}

	private static boolean canBeShod(final AbstractHorse horse) {
		return horse.isValid() && Horseshoe.canWear(horse) && horse.getEquipment().getBoots().isEmpty();
	}

	/** Diamond horseshoes become netherite horseshoes; horseshoes cannot be trimmed. */
	@EventHandler
	public void onSmithing(final PrepareSmithingEvent event) {
		ItemStack result = event.getResult();
		if (result == null || result.isEmpty() || !Horseshoe.is(event.getInventory().getInputEquipment())) {
			return;
		}

		Horseshoe horseshoe = Horseshoe.ofBoots(result);
		if (horseshoe == null || result.hasData(DataComponentTypes.TRIM)) {
			event.setResult(null);
		} else {
			event.setResult(horseshoe.applyTo(result, this.plugin.polish()));
		}
	}

	/** Repairing two horseshoes in the crafting grid gives horseshoes, not boots. */
	@EventHandler
	public void onCraft(final PrepareItemCraftEvent event) {
		ItemStack result = event.getInventory().getResult();
		if (!event.isRepair() || result == null) {
			return;
		}

		int items = 0;
		int horseshoes = 0;
		for (ItemStack stack : event.getInventory().getMatrix()) {
			if (stack != null && !stack.isEmpty()) {
				items++;
				horseshoes += Horseshoe.is(stack) ? 1 : 0;
			}
		}

		Horseshoe horseshoe = Horseshoe.ofBoots(result);
		if (horseshoes > 0) {
			event.getInventory().setResult(horseshoes == items && horseshoe != null ? horseshoe.applyTo(result, this.plugin.polish()) : null);
		}
	}

	@EventHandler
	public void onAnvil(final PrepareAnvilEvent event) {
		if (mixesBootsWithHorseshoes(event.getInventory().getFirstItem(), event.getInventory().getSecondItem())) {
			event.setResult(null);
		}
	}

	@EventHandler
	public void onGrindstone(final PrepareGrindstoneEvent event) {
		if (mixesBootsWithHorseshoes(event.getInventory().getUpperItem(), event.getInventory().getLowerItem())) {
			event.setResult(null);
		}
	}

	private static boolean mixesBootsWithHorseshoes(final @Nullable ItemStack first, final @Nullable ItemStack second) {
		return first != null && second != null && first.getType() == second.getType() && Horseshoe.is(first) != Horseshoe.is(second);
	}
}
