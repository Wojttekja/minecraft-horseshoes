package horseshoes.test;

import java.util.List;

import horseshoes.HorseshoeSlot;
import horseshoes.Horseshoes;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;

public final class HorseshoesGameTest {
	private static final BlockPos CENTER = new BlockPos(3, 2, 3);

	private static AbstractHorse horse(final GameTestHelper helper, final EntityType<? extends AbstractHorse> type) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(x, 1, z, Blocks.STONE);
			}
		}

		AbstractHorse horse = helper.spawnWithNoFreeWill(type, CENTER);
		horse.setTamed(true);
		horse.setAge(0);
		horse.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0);
		horse.setHealth(30.0F);
		return horse;
	}

	private static ItemStack enchanted(final GameTestHelper helper, final Item item, final ResourceKey<Enchantment> enchantment, final int level) {
		ItemStack stack = new ItemStack(item);
		stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment), level);
		return stack;
	}

	private static ItemStack shoes(final AbstractHorse horse) {
		return horse.getItemBySlot(EquipmentSlot.FEET);
	}

	@GameTest
	public void acceptsExactlyTheBootsEnchantments(final GameTestHelper helper) {
		int supported = 0;
		for (Holder<Enchantment> holder : helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().toList()) {
			boolean boots = holder.value().canEnchant(new ItemStack(Items.IRON_BOOTS));
			for (Item item : Horseshoes.ALL) {
				helper.assertValueEqual(holder.value().canEnchant(new ItemStack(item)), boots, holder.getRegisteredName() + " on " + item);
			}

			supported += boots ? 1 : 0;
		}

		helper.assertTrue(supported >= 12, "Expected many boots enchantments but found " + supported);
		helper.succeed();
	}

	@GameTest
	public void playerCanShoeEveryKindOfHorse(final GameTestHelper helper) {
		for (EntityType<? extends AbstractHorse> type : List.of(
			EntityTypes.HORSE, EntityTypes.DONKEY, EntityTypes.MULE, EntityTypes.SKELETON_HORSE, EntityTypes.ZOMBIE_HORSE
		)) {
			AbstractHorse horse = horse(helper, type);
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Horseshoes.IRON));
			player.interactOn(horse, InteractionHand.MAIN_HAND, horse.position());
			helper.assertTrue(shoes(horse).is(Horseshoes.IRON), type + " was not shod");
			helper.assertTrue(player.getMainHandItem().isEmpty(), "Horseshoes were not consumed for " + type);
			horse.discard();
		}

		helper.succeed();
	}

	@GameTest
	public void rejectsWildHorsesFoalsAndBoots(final GameTestHelper helper) {
		for (EntityType<? extends AbstractHorse> type : List.of(EntityTypes.HORSE, EntityTypes.DONKEY)) {
			AbstractHorse horse = horse(helper, type);
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			horse.setTamed(false);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Horseshoes.IRON));
			player.interactOn(horse, InteractionHand.MAIN_HAND, horse.position());
			helper.assertTrue(shoes(horse).isEmpty(), "A wild animal was shod");
			horse.setTamed(true);
			horse.setBaby(true);
			player.interactOn(horse, InteractionHand.MAIN_HAND, horse.position());
			helper.assertTrue(shoes(horse).isEmpty(), "A foal was shod");
			horse.setBaby(false);
			helper.assertFalse(horse.isEquippableInSlot(new ItemStack(Items.IRON_BOOTS), EquipmentSlot.FEET), "Horse accepted boots");
			helper.assertFalse(horse.canEquipWithDispenser(new ItemStack(Items.IRON_BOOTS)), "Dispenser put boots on a horse");
			horse.discard();
		}

		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void frostWalkerFreezesWaterUnderHorse(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		for (int x = 2; x < 8; x++) {
			for (int z = 1; z < 7; z++) {
				helper.setBlock(x, 1, z, Blocks.WATER);
			}
		}

		helper.moveTo(horse, 1.0F, 2.0F, 3.5F);
		horse.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Horseshoes.IRON, Enchantments.FROST_WALKER, 2));
		double y = horse.getY();
		double goal = helper.absolutePos(new BlockPos(6, 2, 3)).getX();
		helper.onEachTick(() -> horse.setDeltaMovement(horse.getX() < goal ? 0.25 : 0.0, horse.getDeltaMovement().y, 0.0));
		helper.succeedWhen(() -> {
			helper.assertTrue(horse.getX() >= goal, "Horse has not crossed yet");
			helper.assertTrue(Math.abs(horse.getY() - y) < 0.1, "Horse sank");
			helper.assertBlockPresent(Blocks.FROSTED_ICE, 6, 1, 3);
		});
	}

	@GameTest(maxTicks = 60)
	public void soulSpeedAndDepthStriderAffectHorse(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		helper.setBlock(CENTER.below(), Blocks.SOUL_SOIL);
		for (int x = 2; x < 5; x++) {
			for (int z = 2; z < 5; z++) {
				helper.setBlock(x, 1, z, Blocks.SOUL_SOIL);
			}
		}

		double speed = horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
		ItemStack stack = enchanted(helper, Horseshoes.GOLDEN, Enchantments.SOUL_SPEED, 3);
		stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.DEPTH_STRIDER), 3);
		helper.runAfterDelay(5, () -> horse.setItemSlot(EquipmentSlot.FEET, stack));
		helper.succeedWhen(() -> {
			helper.assertTrue(horse.getAttributeValue(Attributes.MOVEMENT_SPEED) > speed, "Soul Speed is not active");
			helper.assertTrue(horse.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) > 0.9, "Depth Strider is not active");
		});
	}

	@GameTest
	public void featherFallingReducesFallDamage(final GameTestHelper helper) {
		AbstractHorse plain = horse(helper, EntityTypes.HORSE);
		AbstractHorse shod = horse(helper, EntityTypes.HORSE);
		shod.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Horseshoes.IRON, Enchantments.FEATHER_FALLING, 4));
		plain.causeFallDamage(30.0, 1.0F, plain.damageSources().fall());
		shod.causeFallDamage(30.0, 1.0F, shod.damageSources().fall());
		helper.assertTrue(plain.getHealth() < 30.0F, "The unshod horse took no fall damage");
		helper.assertTrue(shod.getHealth() > plain.getHealth() + 1.0F, "Feather Falling did not help: " + shod.getHealth() + " vs " + plain.getHealth());
		helper.succeed();
	}

	@GameTest
	public void hitsWearHorseshoesDown(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		horse.setItemSlot(EquipmentSlot.FEET, new ItemStack(Horseshoes.IRON));
		horse.hurtServer(helper.getLevel(), horse.damageSources().mobAttack(horse(helper, EntityTypes.DONKEY)), 8.0F);
		helper.assertTrue(shoes(horse).getDamageValue() == 2, "Unexpected wear: " + shoes(horse).getDamageValue());
		helper.succeed();
	}

	@GameTest
	public void mendingRepairsShoesOfRiddenHorse(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		ItemStack stack = enchanted(helper, Horseshoes.IRON, Enchantments.MENDING, 1);
		stack.setDamageValue(50);
		horse.setItemSlot(EquipmentSlot.FEET, stack);
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.snapTo(horse.position());
		ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), horse.getX(), horse.getY(), horse.getZ(), 10);
		orb.playerTouch(player);
		helper.assertValueEqual(shoes(horse).getDamageValue(), 50, "damage while not riding");
		player.takeXpDelay = 0;
		helper.assertTrue(player.startRiding(horse, true, false), "Could not mount");
		new ExperienceOrb(helper.getLevel(), horse.getX(), horse.getY(), horse.getZ(), 10).playerTouch(player);
		helper.assertValueEqual(shoes(horse).getDamageValue(), 30, "damage while riding");
		player.stopRiding();
		helper.succeed();
	}

	@GameTest
	public void shearsRemoveHorseshoes(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		horse.setItemSlot(EquipmentSlot.FEET, new ItemStack(Horseshoes.DIAMOND));
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
		player.interactOn(horse, InteractionHand.MAIN_HAND, horse.position());
		helper.assertTrue(shoes(horse).isEmpty(), "Horseshoes were not sheared off");
		helper.assertItemEntityPresent(Horseshoes.DIAMOND);
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void deadHorseDropsUndamagedHorseshoes(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Horseshoes.NETHERITE));
		player.interactOn(horse, InteractionHand.MAIN_HAND, horse.position());
		horse.kill(helper.getLevel());
		helper.succeedWhen(() -> helper.assertItemEntityPresent(Horseshoes.NETHERITE));
	}

	@GameTest(maxTicks = 60)
	public void dispenserShoesHorse(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		BlockPos pos = new BlockPos(2, 2, 3);
		helper.moveTo(horse, 3.7F, 2.0F, 3.5F);
		helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
		helper.getBlockEntity(pos, DispenserBlockEntity.class).setItem(0, new ItemStack(Horseshoes.COPPER));
		helper.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
		helper.succeedWhen(() -> helper.assertTrue(shoes(horse).is(Horseshoes.COPPER), "Dispenser did not shoe the horse"));
	}

	@GameTest
	public void shiftClickMovesHorseshoes(final GameTestHelper helper) {
		AbstractHorse horse = horse(helper, EntityTypes.HORSE);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.getInventory().setItem(0, new ItemStack(Horseshoes.GOLDEN));
		player.getInventory().setItem(1, new ItemStack(Items.IRON_BOOTS));
		HorseInventoryMenu menu = new HorseInventoryMenu(1, player.getInventory(), new SimpleContainer(0), horse, 0);
		int shoeSlot = menu.slots.size() - 1;
		helper.assertTrue(menu.getSlot(shoeSlot) instanceof HorseshoeSlot && menu.getSlot(shoeSlot).isActive(), "No active horseshoe slot");
		menu.quickMoveStack(player, 30);
		helper.assertTrue(shoes(horse).isEmpty(), "Boots went into the horseshoe slot");
		menu.quickMoveStack(player, 29);
		helper.assertTrue(shoes(horse).is(Horseshoes.GOLDEN), "Horseshoes were not equipped");
		menu.quickMoveStack(player, shoeSlot);
		helper.assertTrue(shoes(horse).isEmpty(), "Horseshoes were not taken off");
		helper.assertTrue(player.getInventory().contains(new ItemStack(Horseshoes.GOLDEN)), "Horseshoes were lost");
		helper.succeed();
	}

	@GameTest
	public void allRecipesLoad(final GameTestHelper helper) {
		for (String name : new String[] {"copper_horseshoes", "iron_horseshoes", "golden_horseshoes", "diamond_horseshoes", "netherite_horseshoes_smithing"}) {
			Identifier id = Horseshoes.id(name);
			helper.assertTrue(
				helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, id)).isPresent(), "Missing recipe " + id
			);
			helper.assertTrue(
				helper.getLevel().getServer().getAdvancements().get(Horseshoes.id("recipes/combat/" + name)) != null, "Missing recipe advancement " + id
			);
		}

		helper.succeed();
	}

	@GameTest
	public void enchantingTableGivesFrostWalkerAtMediumLevels(final GameTestHelper helper) {
		var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		var table = enchantments.getOrThrow(EnchantmentTags.IN_ENCHANTING_TABLE);
		Holder<Enchantment> frostWalker = enchantments.getOrThrow(Enchantments.FROST_WALKER);
		RandomSource random = RandomSource.create(42L);
		int rolls = 5000;
		for (Item item : List.of(Items.IRON_BOOTS, Items.DIAMOND_BOOTS, Horseshoes.IRON, Horseshoes.DIAMOND)) {
			for (int cost : new int[] {5, 10, 15, 20, 25, 30}) {
				int[] found = new int[3];
				for (int i = 0; i < rolls; i++) {
					for (EnchantmentInstance result : EnchantmentHelper.selectEnchantment(random, new ItemStack(item), cost, table.stream())) {
						if (result.enchantment().equals(frostWalker)) {
							found[result.level()]++;
						}
					}
				}

				System.out.printf("FROST %s cost=%d I=%.1f%% II=%.1f%%%n", item, cost, found[1] * 100.0 / rolls, found[2] * 100.0 / rolls);
				helper.assertTrue(cost < 15 || found[1] + found[2] > 0, "No Frost Walker for " + item + " at level " + cost);
			}
		}

		helper.succeed();
	}

	@GameTest
	public void anvilCombinesFrostWalkerWithDepthStrider(final GameTestHelper helper) {
		var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		Holder<Enchantment> frostWalker = enchantments.getOrThrow(Enchantments.FROST_WALKER);
		Holder<Enchantment> depthStrider = enchantments.getOrThrow(Enchantments.DEPTH_STRIDER);
		for (Item item : List.of(Items.DIAMOND_BOOTS, Horseshoes.DIAMOND)) {
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			AnvilMenu anvil = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(CENTER)));
			anvil.getSlot(0).set(enchanted(helper, item, Enchantments.FROST_WALKER, 2));
			anvil.getSlot(1).set(EnchantmentHelper.createBook(new EnchantmentInstance(depthStrider, 3)));
			ItemStack result = anvil.getSlot(2).getItem();
			helper.assertValueEqual(EnchantmentHelper.getItemEnchantmentLevel(frostWalker, result), 2, "Frost Walker on " + item);
			helper.assertValueEqual(EnchantmentHelper.getItemEnchantmentLevel(depthStrider, result), 3, "Depth Strider on " + item);
		}

		helper.succeed();
	}
}
