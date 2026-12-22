package horseshoes;

import java.util.List;
import java.util.Locale;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.Nullable;

/**
 * Horseshoes are vanilla boots whose "equippable" component only allows horses. The client therefore needs no mod,
 * and the vanilla enchantment system treats them as boots, both in the enchanting table and on the horse.
 */
public enum Horseshoe {
	COPPER(Material.COPPER_BOOTS, Material.COPPER_INGOT, Sound.ITEM_ARMOR_EQUIP_COPPER, "Miedziane", "Copper"),
	IRON(Material.IRON_BOOTS, Material.IRON_INGOT, Sound.ITEM_ARMOR_EQUIP_IRON, "Żelazne", "Iron"),
	GOLDEN(Material.GOLDEN_BOOTS, Material.GOLD_INGOT, Sound.ITEM_ARMOR_EQUIP_GOLD, "Złote", "Golden"),
	DIAMOND(Material.DIAMOND_BOOTS, Material.DIAMOND, Sound.ITEM_ARMOR_EQUIP_DIAMOND, "Diamentowe", "Diamond"),
	NETHERITE(Material.NETHERITE_BOOTS, null, Sound.ITEM_ARMOR_EQUIP_NETHERITE, "Netherytowe", "Netherite");

	private static final NamespacedKey MARKER = new NamespacedKey("horseshoes", "horseshoes");
	private static final List<EntityType> WEARERS = List.of(
		EntityType.HORSE, EntityType.DONKEY, EntityType.MULE, EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE
	);

	private final Material boots;
	private final @Nullable Material ingredient;
	private final Sound equipSound;
	private final String polish;
	private final String english;

	Horseshoe(final Material boots, final @Nullable Material ingredient, final Sound equipSound, final String polish, final String english) {
		this.boots = boots;
		this.ingredient = ingredient;
		this.equipSound = equipSound;
		this.polish = polish;
		this.english = english;
	}

	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	/** The crafting ingredient, or null for netherite, which is made in a smithing table. */
	public @Nullable Material ingredient() {
		return this.ingredient;
	}

	public ItemStack create(final boolean inPolish) {
		return this.applyTo(new ItemStack(this.boots), inPolish);
	}

	/** Turns boots of this material into horseshoes, keeping enchantments, damage and custom names. */
	public ItemStack applyTo(final ItemStack stack, final boolean inPolish) {
		stack.setData(DataComponentTypes.ITEM_NAME, Component.text(inPolish ? this.polish + " podkowy" : this.english + " Horseshoes"));
		stack.setData(
			DataComponentTypes.LORE,
			ItemLore.lore(
				List.of(
					hint(inPolish ? "Załóż: prawy przycisk na oswojonym koniu" : "Put on: right-click a tamed horse"),
					hint(inPolish ? "Zdejmij: nożyce" : "Take off: shears")
				)
			)
		);
		stack.setData(
			DataComponentTypes.EQUIPPABLE,
			Equippable.equippable(EquipmentSlot.FEET)
				.equipSound(this.equipSound)
				.allowedEntities(RegistrySet.keySetFromValues(RegistryKey.ENTITY_TYPE, WEARERS))
				.equipOnInteract(true)
				.canBeSheared(true)
				.shearSound(Sound.ITEM_HORSE_ARMOR_UNEQUIP)
		);
		// The resource pack shows horseshoes for this value; without the pack the item keeps looking like boots.
		stack.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData().addString("horseshoes"));
		stack.editPersistentDataContainer(data -> data.set(MARKER, PersistentDataType.BOOLEAN, true));
		return stack;
	}

	public static boolean is(final @Nullable ItemStack stack) {
		return stack != null && !stack.isEmpty() && stack.getPersistentDataContainer().has(MARKER);
	}

	/** The horseshoe matching the material of these boots, or null. */
	public static @Nullable Horseshoe ofBoots(final ItemStack stack) {
		for (Horseshoe horseshoe : values()) {
			if (horseshoe.boots == stack.getType()) {
				return horseshoe;
			}
		}

		return null;
	}

	/** Whether this is a tamed, living, adult horse, donkey, mule or undead horse. */
	public static boolean canWear(final Entity entity) {
		return entity instanceof AbstractHorse horse && WEARERS.contains(horse.getType()) && !horse.isDead() && horse.isAdult() && horse.isTamed();
	}

	private static Component hint(final String text) {
		return Component.text(text, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
	}
}
