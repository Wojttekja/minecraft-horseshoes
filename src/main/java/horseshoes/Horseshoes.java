package horseshoes;

import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Horseshoes are ordinary equipment worn in a horse's FEET slot. Because of that the vanilla
 * enchantment system runs every boots enchantment on the horse without any special casing.
 */
public final class Horseshoes implements ModInitializer {
	public static final String MOD_ID = "horseshoes";

	public static final TagKey<Item> HORSESHOES = TagKey.create(Registries.ITEM, id("horseshoes"));
	public static final TagKey<EntityType<?>> CAN_WEAR_HORSESHOES = TagKey.create(Registries.ENTITY_TYPE, id("can_wear_horseshoes"));

	public static final Item COPPER = register("copper", ArmorMaterials.COPPER, new Item.Properties());
	public static final Item IRON = register("iron", ArmorMaterials.IRON, new Item.Properties());
	public static final Item GOLDEN = register("golden", ArmorMaterials.GOLD, new Item.Properties());
	public static final Item DIAMOND = register("diamond", ArmorMaterials.DIAMOND, new Item.Properties());
	public static final Item NETHERITE = register("netherite", ArmorMaterials.NETHERITE, new Item.Properties().fireResistant());
	public static final List<Item> ALL = List.of(COPPER, IRON, GOLDEN, DIAMOND, NETHERITE);

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
			.register(output -> output.insertAfter(Items.NETHERITE_HORSE_ARMOR, ALL.toArray(Item[]::new)));
	}

	public static Identifier id(final String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Whether this animal can be shod right now: a tamed adult horse, donkey, mule or undead horse. */
	public static boolean canWear(final LivingEntity entity) {
		return entity instanceof AbstractHorse horse && horse.is(CAN_WEAR_HORSESHOES) && horse.isAlive() && !horse.isBaby() && horse.isTamed();
	}

	/** Keeps player boots off horses, and horseshoes off foals and untamed horses. */
	public static boolean allowsFeetItem(final LivingEntity entity, final ItemStack stack) {
		return !(entity instanceof AbstractHorse) || stack.is(HORSESHOES) && canWear(entity);
	}

	private static Item register(final String material, final ArmorMaterial stats, final Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(material + "_horseshoes"));
		// Same durability, armor, enchantability and repair material as boots.
		properties.humanoidArmor(stats, ArmorType.BOOTS)
			.delayedComponent(
				DataComponents.EQUIPPABLE,
				context -> Equippable.builder(EquipmentSlot.FEET)
					.setEquipSound(stats.equipSound())
					.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, id(material)))
					.setAllowedEntities(context.getOrThrow(CAN_WEAR_HORSESHOES))
					.setEquipOnInteract(true)
					.setCanBeSheared(true)
					.setShearingSound(SoundEvents.HORSE_ARMOR_UNEQUIP)
					.build()
			)
			.setId(key);
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties));
	}
}
