package horseshoes;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;

import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

/** Offers the optional resource pack and remembers who loaded it. */
final class ResourcePack implements Listener {
	private static final UUID ID = UUID.nameUUIDFromBytes("horseshoes".getBytes(StandardCharsets.UTF_8));

	private final Set<UUID> loaded = new HashSet<>();
	private final boolean enabled;
	private final ResourcePackRequest request;

	ResourcePack(final HorseshoesPlugin plugin) {
		Properties pack = new Properties();
		try (Reader reader = new InputStreamReader(Objects.requireNonNull(plugin.getResource("pack.properties")), StandardCharsets.UTF_8)) {
			pack.load(reader);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		String url = plugin.getConfig().getString("resource-pack.url", "");
		this.enabled = plugin.getConfig().getBoolean("resource-pack.enabled", true);
		this.request = ResourcePackRequest.resourcePackRequest()
			.packs(ResourcePackInfo.resourcePackInfo(ID, URI.create(url.isBlank() ? pack.getProperty("url") : url), pack.getProperty("sha1")))
			.prompt(Component.text(plugin.polish() ? "Ikony podków i okno konia" : "Horseshoe icons and the horse screen"))
			.required(false)
			.build();
	}

	boolean isLoadedBy(final Player player) {
		return this.loaded.contains(player.getUniqueId());
	}

	@EventHandler
	public void onJoin(final PlayerJoinEvent event) {
		if (this.enabled) {
			event.getPlayer().sendResourcePacks(this.request);
		}
	}

	@EventHandler
	public void onStatus(final PlayerResourcePackStatusEvent event) {
		if (event.getID().equals(ID)) {
			if (event.getStatus() == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) {
				this.loaded.add(event.getPlayer().getUniqueId());
			} else {
				this.loaded.remove(event.getPlayer().getUniqueId());
			}
		}
	}

	@EventHandler
	public void onQuit(final PlayerQuitEvent event) {
		this.loaded.remove(event.getPlayer().getUniqueId());
	}
}
