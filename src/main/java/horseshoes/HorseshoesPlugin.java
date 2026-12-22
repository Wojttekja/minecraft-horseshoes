package horseshoes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import org.bukkit.plugin.java.JavaPlugin;

public final class HorseshoesPlugin extends JavaPlugin {
	private final List<NamespacedKey> recipes = new ArrayList<>();
	private boolean polish;

	@Override
	public void onEnable() {
		this.saveDefaultConfig();
		this.polish = !"en".equalsIgnoreCase(this.getConfig().getString("language"));
		for (Horseshoe horseshoe : Horseshoe.values()) {
			if (horseshoe.ingredient() != null) {
				NamespacedKey key = new NamespacedKey(this, horseshoe.id() + "_horseshoes");
				ShapedRecipe recipe = new ShapedRecipe(key, horseshoe.create(this.polish));
				recipe.shape("X X", "X X", " X ");
				recipe.setIngredient('X', horseshoe.ingredient());
				recipe.setCategory(CraftingBookCategory.EQUIPMENT);
				this.getServer().addRecipe(recipe);
				this.recipes.add(key);
			}
		}

		this.getServer().getPluginManager().registerEvents(new HorseshoesListener(this), this);
		ResourcePack pack = new ResourcePack(this);
		this.getServer().getPluginManager().registerEvents(pack, this);
		this.getServer().getPluginManager().registerEvents(new HorseMenuListener(this, pack), this);
	}

	@Override
	public void onDisable() {
		this.recipes.forEach(this.getServer()::removeRecipe);
	}

	public boolean polish() {
		return this.polish;
	}

	public List<NamespacedKey> recipes() {
		return this.recipes;
	}

	@Override
	public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
		Player target = args.length > 1 ? this.getServer().getPlayerExact(args[1]) : sender instanceof Player player ? player : null;
		if (args.length == 0 || target == null) {
			return false;
		}

		for (Horseshoe horseshoe : Horseshoe.values()) {
			if (horseshoe.id().equalsIgnoreCase(args[0])) {
				target.give(horseshoe.create(this.polish));
				return true;
			}
		}

		return false;
	}

	@Override
	public List<String> onTabComplete(final CommandSender sender, final Command command, final String alias, final String[] args) {
		// null makes the server suggest player names
		return args.length == 1
			? Arrays.stream(Horseshoe.values()).map(Horseshoe::id).filter(id -> id.startsWith(args[0].toLowerCase(Locale.ROOT))).toList()
			: args.length == 2 ? null : List.of();
	}
}
