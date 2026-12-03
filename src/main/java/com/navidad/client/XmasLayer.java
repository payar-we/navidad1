package com.navidad.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;

/**
 * Cada mob se disfraza con una de 3 variantes (según su UUID):
 * 0 = Santa (gorro, barba, abrigo con cinturón), 1 = Reno (cuernos, nariz roja, bufanda),
 * 2 = Galleta de jengibre (cara y cuerpo de galleta, botones y corbatín).
 */
public class XmasLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final ModelPart hat;
    private final ModelPart beard;
    private final ModelPart antlers;
    private final ModelPart nose;
    private final ModelPart cookieHead;
    private final ModelPart scarf;
    private final ModelPart coat;
    private final ModelPart cookieBody;
    private final ModelPart bowtie;

    public XmasLayer(RenderLayerParent<T, M> parent, ModelPart root) {
        super(parent);
        this.hat = root.getChild("hat");
        this.beard = root.getChild("beard");
        this.antlers = root.getChild("antlers");
        this.nose = root.getChild("nose");
        this.cookieHead = root.getChild("cookieHead");
        this.scarf = root.getChild("scarf");
        this.coat = root.getChild("coat");
        this.cookieBody = root.getChild("cookieBody");
        this.bowtie = root.getChild("bowtie");
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return;
        }
        int variante = Math.floorMod(entity.getUUID().hashCode(), 3);
        M model = getParentModel();
        ModelPart head = part(model, "head");
        ModelPart body = part(model, "body");
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(XmasModels.TEXTURE));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);

        if (head != null) {
            poseStack.pushPose();
            head.translateAndRotate(poseStack);
            if (variante == 0) {
                hat.render(poseStack, vc, packedLight, overlay);
                beard.render(poseStack, vc, packedLight, overlay);
            } else if (variante == 1) {
                antlers.render(poseStack, vc, packedLight, overlay);
                nose.render(poseStack, vc, packedLight, overlay);
            } else {
                cookieHead.render(poseStack, vc, packedLight, overlay);
            }
            poseStack.popPose();
        }
        if (body != null) {
            poseStack.pushPose();
            body.translateAndRotate(poseStack);
            if (variante == 0) {
                coat.render(poseStack, vc, packedLight, overlay);
            } else if (variante == 1) {
                scarf.render(poseStack, vc, packedLight, overlay);
            } else {
                cookieBody.render(poseStack, vc, packedLight, overlay);
                bowtie.render(poseStack, vc, packedLight, overlay);
            }
            poseStack.popPose();
        }
    }

    private static ModelPart part(EntityModel<?> model, String name) {
        if (model instanceof HumanoidModel<?> humanoid) {
            return name.equals("head") ? humanoid.head : humanoid.body;
        }
        if (model instanceof HierarchicalModel<?> hierarchical) {
            return hierarchical.root().getChild(name);
        }
        return null;
    }
}
