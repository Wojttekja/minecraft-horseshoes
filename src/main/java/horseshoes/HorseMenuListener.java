package horseshoes;

import java.util.logging.Level;

import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.AbstractHorseInventory;

/** Replaces the vanilla horse screen, whose slots are fixed in the client, with {@link HorseMenu}. */
final class HorseMenuListener implements Listener {
	private final HorseshoesPlugin plugin;
	private final ResourcePack pack;
	private boolean broken;

	HorseMenuListener(final HorseshoesPlugin plugin, final ResourcePack pack) {
		this.plugin = plugin;
		this.pack = pack;
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onOpen(final InventoryOpenEvent event) {
		if (this.broken
			|| !(event.getPlayer() instanceof Player player)
			|| !(event.getInventory() instanceof AbstractHorseInventory inventory)
			|| !(inventory.getHolder() instanceof AbstractHorse horse)
			|| !Horseshoe.canWear(horse)) {
			return;
		}

		event.setCancelled(true);
		this.plugin.getServer().getScheduler().runTask(this.plugin, () -> {
			if (!player.isOnline() || !horse.isValid() || !Horseshoe.canWear(horse)) {
				return;
			}

			try {
				HorseMenu.open(player, horse, this.pack.isLoadedBy(player));
			} catch (LinkageError e) {
				// HorseMenu uses server internals, which may change between Minecraft versions.
				this.broken = true;
				this.plugin.getLogger().log(Level.WARNING, "The horse screen does not support this server version, using the vanilla one", e);
				player.openInventory(horse.getInventory());
			}
		});
	}
}
