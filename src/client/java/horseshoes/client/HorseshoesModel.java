package horseshoes.client;

import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EquineRenderState;

/** A thin metal rim around each hoof, animated together with the legs of the vanilla horse model. */
public final class HorseshoesModel extends AbstractEquineModel<EquineRenderState> {
	public HorseshoesModel(final ModelPart root) {
		super(root);
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// The animation code expects these parts to exist; they stay empty.
		root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 5.0F))
			.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("head_parts", CubeListBuilder.create(), PartPose.ZERO);
		addShoe(root, "left_hind_leg", -3.0F, -1.0F, 4.0F, 7.0F);
		addShoe(root, "right_hind_leg", -1.0F, -1.0F, -4.0F, 7.0F);
		addShoe(root, "left_front_leg", -3.0F, -1.9F, 4.0F, -10.0F);
		addShoe(root, "right_front_leg", -1.0F, -1.9F, -4.0F, -10.0F);
		return LayerDefinition.create(mesh, 16, 16);
	}

	private static void addShoe(final PartDefinition root, final String leg, final float x, final float z, final float pivotX, final float pivotZ) {
		root.addOrReplaceChild(
			leg,
			CubeListBuilder.create().texOffs(0, 0).addBox(x, 8.995F, z, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.25F, 0.0F, 0.25F)),
			PartPose.offset(pivotX, 14.0F, pivotZ)
		);
	}
}
