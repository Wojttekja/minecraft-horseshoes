package horseshoes.client;

import java.util.Map;

import horseshoes.Horseshoes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;

public final class HorseshoesClient implements ClientModInitializer {
	public static final RenderStateDataKey<ItemStack> WORN_HORSESHOES = RenderStateDataKey.create(() -> "horseshoes:worn_horseshoes");

	/** Model scale of each animal, matching the vanilla body models. */
	private static final Map<EntityType<?>, Float> SCALES = Map.of(
		EntityTypes.HORSE, 1.1F, EntityTypes.DONKEY, 0.87F, EntityTypes.MULE, 0.92F, EntityTypes.SKELETON_HORSE, 1.0F, EntityTypes.ZOMBIE_HORSE, 1.0F
	);

	@Override
	public void onInitializeClient() {
		SCALES.forEach(
			(type, scale) -> ModelLayerRegistry.registerModelLayer(layer(type), () -> HorseshoesModel.createLayer().apply(MeshTransformer.scaling(scale)))
		);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (SCALES.containsKey(type)) {
				@SuppressWarnings("unchecked")
				RenderLayerParent<EquineRenderState, EntityModel<EquineRenderState>> parent =
					(RenderLayerParent<EquineRenderState, EntityModel<EquineRenderState>>)(Object)renderer;
				helper.register(
					new SimpleEquipmentLayer<EquineRenderState, EntityModel<EquineRenderState>, HorseshoesModel>(
						parent,
						context.getEquipmentRenderer(),
						EquipmentClientInfo.LayerType.HORSE_BODY,
						state -> state.getDataOrDefault(WORN_HORSESHOES, ItemStack.EMPTY),
						new HorseshoesModel(context.bakeLayer(layer(type))),
						null,
						2
					)
				);
			}
		});
	}

	private static ModelLayerLocation layer(final EntityType<?> type) {
		return new ModelLayerLocation(Horseshoes.id(EntityType.getKey(type).getPath()), "horseshoes");
	}
}
