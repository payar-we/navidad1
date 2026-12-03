package com.navidad.client;

import com.navidad.NavidadMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Disfraces navideños (generado): gorro de Santa, barba, abrigo, cuernos de reno, bufanda, galleta de jengibre... */
public final class XmasModels {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(NavidadMod.MOD_ID, "xmas"), "main");
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NavidadMod.MOD_ID, "textures/entity/xmas.png");

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 2.0F, 9.0F)
                .texOffs(36, 0).addBox(-3.5F, -12.0F, -3.5F, 7.0F, 3.0F, 7.0F)
                .texOffs(64, 0).addBox(-2.5F, -14.5F, -2.0F, 5.0F, 3.0F, 5.0F)
                .texOffs(84, 0).addBox(-1.5F, -16.5F, -0.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(96, 0).addBox(-1.5F, -15.0F, 2.5F, 3.0F, 3.0F, 3.0F)
                , PartPose.ZERO);
        root.addOrReplaceChild("beard", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-4.0F, -2.5F, -4.8F, 8.0F, 3.0F, 2.0F)
                .texOffs(0, 11).addBox(-2.5F, 0.5F, -4.8F, 5.0F, 4.0F, 2.0F)
                , PartPose.ZERO);
        root.addOrReplaceChild("antlers", CubeListBuilder.create()
                .texOffs(14, 11).addBox(-3.5F, -13.0F, -0.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(18, 11).addBox(-5.5F, -12.0F, -0.5F, 2.0F, 1.0F, 1.0F)
                .texOffs(24, 11).addBox(-4.5F, -15.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(14, 11).addBox(2.5F, -13.0F, -0.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(18, 11).addBox(3.5F, -12.0F, -0.5F, 2.0F, 1.0F, 1.0F)
                .texOffs(24, 11).addBox(3.5F, -15.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                , PartPose.ZERO);
        root.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(28, 11).addBox(-1.0F, -3.5F, -4.9F, 2.0F, 2.0F, 1.0F)
                , PartPose.ZERO);
        root.addOrReplaceChild("cookieHead", CubeListBuilder.create()
                .texOffs(34, 11).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.35F))
                , PartPose.ZERO);
        root.addOrReplaceChild("scarf", CubeListBuilder.create()
                .texOffs(66, 11).addBox(-4.5F, -0.5F, -2.5F, 9.0F, 3.0F, 5.0F)
                .texOffs(94, 11).addBox(0.5F, 2.5F, -3.1F, 2.0F, 6.0F, 1.0F)
                , PartPose.ZERO);
        root.addOrReplaceChild("coat", CubeListBuilder.create()
                .texOffs(100, 11).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.3F))
                , PartPose.ZERO);
        root.addOrReplaceChild("cookieBody", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.3F))
                , PartPose.ZERO);
        root.addOrReplaceChild("bowtie", CubeListBuilder.create()
                .texOffs(24, 27).addBox(-2.8F, -0.2F, -2.9F, 2.0F, 2.0F, 1.0F)
                .texOffs(24, 27).addBox(0.8F, -0.2F, -2.9F, 2.0F, 2.0F, 1.0F)
                .texOffs(30, 27).addBox(-0.8F, 0.2F, -3.2F, 1.0F, 1.0F, 1.0F)
                , PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private XmasModels() {
    }
}
