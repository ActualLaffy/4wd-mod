package com.amphibicar.client.model;

import com.amphibicar.AmphibiCarMod;
import com.amphibicar.entity.AmphibiousCarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AmphibiousCarModel extends EntityModel<AmphibiousCarEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(AmphibiCarMod.MODID, "amphibious_car"),
            "main"
    );

    private static final float WHEEL_BASE_X = 12.5F;
    private static final float WHEEL_BASE_Y = 19.0F;

    private final ModelPart root;
    private final WheelAssembly wheelFL;
    private final WheelAssembly wheelFR;
    private final WheelAssembly wheelRL;
    private final WheelAssembly wheelRR;

    private record WheelAssembly(
            ModelPart pivot,
            ModelPart spinHub,
            ModelPart tire,
            ModelPart[] paddles,
            float baseX,
            boolean isFront,
            boolean isLeft
    ) {}

    public AmphibiousCarModel(ModelPart root) {
        this.root = root;
        this.wheelFL = extractWheel(root.getChild("wheel_fl"), +WHEEL_BASE_X, true, true);
        this.wheelFR = extractWheel(root.getChild("wheel_fr"), -WHEEL_BASE_X, true, false);
        this.wheelRL = extractWheel(root.getChild("wheel_rl"), +WHEEL_BASE_X, false, true);
        this.wheelRR = extractWheel(root.getChild("wheel_rr"), -WHEEL_BASE_X, false, false);
    }

    private static WheelAssembly extractWheel(ModelPart pivot, float baseX, boolean isFront, boolean isLeft) {
        ModelPart spinHub = pivot.getChild("spin_hub");
        ModelPart tire = spinHub.getChild("tire");
        ModelPart[] paddles = new ModelPart[] {
                spinHub.getChild("paddle_0"),
                spinHub.getChild("paddle_1"),
                spinHub.getChild("paddle_2"),
                spinHub.getChild("paddle_3")
        };
        return new WheelAssembly(pivot, spinHub, tire, paddles, baseX, isFront, isLeft);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Watertight amphibious boat hull (lower tub)
        PartDefinition chassis = root.addOrReplaceChild("chassis",
                CubeListBuilder.create()
                        // Main boat hull
                        .texOffs(0, 0).addBox(-11.0F, 16.0F, -18.0F, 22.0F, 5.0F, 36.0F, CubeDeformation.NONE)
                        // Front angled amphibious bow/bumper
                        .texOffs(0, 42).addBox(-10.0F, 15.0F, -23.0F, 20.0F, 4.0F, 6.0F, CubeDeformation.NONE)
                        // Front engine hood
                        .texOffs(0, 53).addBox(-10.0F, 10.0F, -20.0F, 20.0F, 6.0F, 12.0F, CubeDeformation.NONE)
                        // Rear cargo deck
                        .texOffs(65, 53).addBox(-10.0F, 10.0F, 6.0F, 20.0F, 6.0F, 10.0F, CubeDeformation.NONE)
                        // Cabin side walls
                        .texOffs(0, 72).addBox(8.0F, 10.0F, -8.0F, 2.0F, 6.0F, 14.0F, CubeDeformation.NONE)
                        .texOffs(0, 72).addBox(-10.0F, 10.0F, -8.0F, 2.0F, 6.0F, 14.0F, CubeDeformation.NONE)
                        // Dashboard
                        .texOffs(52, 87).addBox(-9.0F, 11.0F, -8.0F, 18.0F, 4.0F, 3.0F, CubeDeformation.NONE)
                        // Roll cage posts & crossbar
                        .texOffs(78, 72).addBox(8.0F, 1.0F, 6.0F, 2.0F, 9.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(78, 72).addBox(-10.0F, 1.0F, 6.0F, 2.0F, 9.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(33, 72).addBox(-10.0F, 1.0F, 6.0F, 20.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                        // Driver & Passenger seats
                        .texOffs(33, 77).addBox(1.0F, 14.0F, -1.0F, 7.0F, 2.0F, 7.0F, CubeDeformation.NONE)
                        .texOffs(33, 87).addBox(1.0F, 7.0F, 4.0F, 7.0F, 7.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(33, 77).addBox(-8.0F, 14.0F, -1.0F, 7.0F, 2.0F, 7.0F, CubeDeformation.NONE)
                        .texOffs(33, 87).addBox(-8.0F, 7.0F, 4.0F, 7.0F, 7.0F, 2.0F, CubeDeformation.NONE)
                        // Front grille & headlights
                        .texOffs(98, 47).addBox(-5.0F, 11.0F, -20.5F, 10.0F, 4.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(98, 42).addBox(5.5F, 11.5F, -20.5F, 4.0F, 3.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(98, 42).addBox(-9.5F, 11.5F, -20.5F, 4.0F, 3.0F, 1.0F, CubeDeformation.NONE)
                        // Rear taillights
                        .texOffs(109, 42).addBox(5.5F, 11.5F, 15.5F, 4.0F, 3.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(109, 42).addBox(-9.5F, 11.5F, 15.5F, 4.0F, 3.0F, 1.0F, CubeDeformation.NONE)
                        // Axle struts
                        .texOffs(67, 97).addBox(9.0F, 18.0F, -13.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(67, 97).addBox(-13.0F, 18.0F, -13.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(67, 97).addBox(9.0F, 18.0F, 11.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(67, 97).addBox(-13.0F, 18.0F, 11.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // Angled windshield
        chassis.addOrReplaceChild("windshield",
                CubeListBuilder.create()
                        .texOffs(53, 42).addBox(-10.0F, -8.0F, -1.0F, 20.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 10.0F, -8.0F, -0.26F, 0.0F, 0.0F)
        );

        // 4 Wheel-to-Paddle Assemblies
        addWheelAssembly(root, "wheel_fl", +WHEEL_BASE_X, WHEEL_BASE_Y, -12.0F);
        addWheelAssembly(root, "wheel_fr", -WHEEL_BASE_X, WHEEL_BASE_Y, -12.0F);
        addWheelAssembly(root, "wheel_rl", +WHEEL_BASE_X, WHEEL_BASE_Y, +12.0F);
        addWheelAssembly(root, "wheel_rr", -WHEEL_BASE_X, WHEEL_BASE_Y, +12.0F);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addWheelAssembly(PartDefinition root, String name, float x, float y, float z) {
        PartDefinition pivot = root.addOrReplaceChild(name,
                CubeListBuilder.create(),
                PartPose.offset(x, y, z)
        );

        PartDefinition spinHub = pivot.addOrReplaceChild("spin_hub",
                CubeListBuilder.create()
                        // Central alloy hub / aquatic paddle drum
                        .texOffs(31, 97).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // Chunky 4x4 rubber tire
        spinHub.addOrReplaceChild("tire",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-2.5F, -5.0F, -5.0F, 5.0F, 10.0F, 10.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // 4 deployable aquatic paddle blades spaced 90 degrees around the hub
        for (int i = 0; i < 4; i++) {
            float angle = i * Mth.HALF_PI;
            spinHub.addOrReplaceChild("paddle_" + i,
                    CubeListBuilder.create()
                            .texOffs(52, 97).addBox(-3.0F, -8.5F, -0.5F, 6.0F, 6.0F, 1.0F, CubeDeformation.NONE),
                    PartPose.rotation(angle, 0.0F, 0.0F)
            );
        }
    }

    @Override
    public void setupAnim(AmphibiousCarEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Driven explicitly by setupCarAnim with exact partialTick
    }

    public void setupCarAnim(AmphibiousCarEntity entity, float partialTick) {
        float transform = entity.getTransformProgress(partialTick);
        float spin = entity.getWheelSpinAngle(partialTick);
        float steer = entity.getVisualSteer(partialTick) * 0.45F;

        animateWheel(this.wheelFL, transform, spin, steer);
        animateWheel(this.wheelFR, transform, spin, steer);
        animateWheel(this.wheelRL, transform, spin, steer);
        animateWheel(this.wheelRR, transform, spin, steer);
    }

    private static void animateWheel(WheelAssembly wheel, float transform, float spin, float steer) {
        // Extend outward & lower slightly into the water as paddles deploy
        float sideSign = wheel.isLeft ? 1.0F : -1.0F;
        wheel.pivot.x = wheel.baseX + sideSign * (2.2F * transform);
        wheel.pivot.y = WHEEL_BASE_Y + (1.4F * transform);

        // Front wheels steer on land, straighten out for paddlewheel thrust in water
        wheel.pivot.yRot = wheel.isFront ? steer : 0.0F;

        // Spin around the axle (forward travel rolls top forward -> -X rotation)
        wheel.spinHub.xRot = -spin;

        // Rubber tire retracts into a sleek paddle drum when entering water
        wheel.tire.xScale = Mth.lerp(transform, 1.0F, 0.45F);
        wheel.tire.yScale = Mth.lerp(transform, 1.0F, 0.65F);
        wheel.tire.zScale = Mth.lerp(transform, 1.0F, 0.65F);

        // 4 radial paddle blades unfold and telescope outward from the hub
        boolean showPaddles = transform > 0.03F;
        float bladeScale = Mth.clamp((transform - 0.05F) / 0.95F, 0.01F, 1.0F);
        for (ModelPart paddle : wheel.paddles) {
            paddle.visible = showPaddles;
            paddle.xScale = Mth.lerp(bladeScale, 0.4F, 1.15F);
            paddle.yScale = bladeScale;
            paddle.zScale = 1.0F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
