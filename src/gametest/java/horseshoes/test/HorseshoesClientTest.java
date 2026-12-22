package horseshoes.test;

import horseshoes.Horseshoes;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Rides a real, client-controlled horse over a lake and takes screenshots. */
public final class HorseshoesClientTest implements FabricClientGameTest {
	@Override
	public void runTest(final ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			context.waitTicks(40);
			server.runCommand("gamemode survival @a");
			server.runCommand("time set noon");
			server.runCommand("fill -12 99 -6 12 99 60 minecraft:stone");
			server.runCommand("fill -12 100 -6 12 100 60 minecraft:grass_block");
			server.runCommand("fill -9 100 4 9 100 50 minecraft:water");
			server.runCommand("tp @a 0.5 101 0.5 0 0");
			server.runCommand(
				"summon minecraft:horse 0.5 101 0.5 {Tame:1b,Variant:0,Tags:[\"t\"],attributes:[{id:\"minecraft:movement_speed\",base:0.3}],"
					+ "equipment:{saddle:{id:\"minecraft:saddle\"},feet:{id:\"horseshoes:diamond_horseshoes\",components:{\"minecraft:enchantments\":{\"minecraft:frost_walker\":2}}}}}"
			);
			context.waitTicks(10);
			server.runCommand("ride @p mount @e[tag=t,limit=1]");
			context.waitFor(client -> client.player.getVehicle() instanceof LivingEntity);
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			double startY = context.computeOnClient(client -> client.player.getVehicle().getY());
			context.getInput().lookAt(0.0F, 15.0F);
			context.getInput().holdKey(options -> options.keyUp);
			context.waitFor(client -> client.player.getZ() > 20.0, 200);
			context.takeScreenshot("frost_walker_ride");
			context.waitFor(client -> client.player.getZ() > 40.0, 200);
			context.getInput().releaseKey(options -> options.keyUp);
			double endY = context.computeOnClient(client -> client.player.getVehicle().getY());
			if (Math.abs(startY - endY) > 0.1) {
				throw new AssertionError("The horse sank while galloping: " + startY + " -> " + endY);
			}

			boolean synced = context.computeOnClient(
				client -> ((LivingEntity)client.player.getVehicle()).getItemBySlot(EquipmentSlot.FEET).is(Horseshoes.DIAMOND)
			);
			if (!synced) {
				throw new AssertionError("The client does not see the horseshoes");
			}

			context.waitTicks(20);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(HorseInventoryScreen.class);
			context.waitTicks(5);
			context.takeScreenshot("horse_screen");
			context.setScreen(() -> null);

			// Line-up of every animal and material on dry land.
			server.runCommand("ride @p dismount");
			server.runCommand("kill @e[tag=t]");
			server.runCommand("gamemode spectator @a");
			String[] animals = {"horse", "donkey", "mule", "skeleton_horse", "zombie_horse"};
			String[] materials = {"iron", "golden", "copper", "diamond", "netherite"};
			for (int i = 0; i < animals.length; i++) {
				server.runCommand(
					"summon minecraft:" + animals[i] + " " + (i * 2.5 - 5.0) + " 101 -2 {NoAI:1b,Tame:1b,Rotation:[90f,0f],equipment:{feet:{id:\"horseshoes:"
						+ materials[i] + "_horseshoes\"}}}"
				);
			}

			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			server.runCommand("tp @a 0 100.2 2.5 180 5");
			context.waitTicks(40);
			context.takeScreenshot("line_up");
		}
	}
}
