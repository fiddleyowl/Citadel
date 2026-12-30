package com.github.alexthe666.citadel.client.model;

import net.minecraft.client.model.ArmorStandModelTransformer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.model.object.armorstand.ArmorStandModel;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class CitadelArmorStandModel extends HumanoidModel<HumanoidRenderState> {
    private static final ArmorStandArmorModel NORMAL = new ArmorStandArmorModel(ArmorStandModel.createBodyLayer().bakeRoot());
    private static final ArmorStandArmorModel SMALL = new ArmorStandArmorModel(ArmorStandModel.createBodyLayer().apply(ArmorStandModelTransformer.ARMOR_STAND_SMALL_ARMOR).bakeRoot());

    private final HumanoidModel<HumanoidRenderState> armor;

    @SuppressWarnings("unchecked")
    public CitadelArmorStandModel(HumanoidModel<?> armor) {
        super(armor.root());
        this.armor = (HumanoidModel<HumanoidRenderState>) armor;
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        armor.setupAnim(state);
        if (state instanceof ArmorStandRenderState stand) {
            // Copy the stand's pose after the equipment resets its parts, keeping slot visibility and animated children.
            ArmorStandArmorModel pose = stand.isSmall ? SMALL : NORMAL;
            pose.setupAnim(stand);
            copyPose(pose.head, head);
            copyPose(pose.body, body);
            copyPose(pose.leftArm, leftArm);
            copyPose(pose.rightArm, rightArm);
            copyPose(pose.leftLeg, leftLeg);
            copyPose(pose.rightLeg, rightLeg);
        }
    }

    private static void copyPose(ModelPart source, ModelPart target) {
        target.loadPose(source.getInitialPose());
        target.setRotation(source.xRot, source.yRot, source.zRot);
    }
}
