package com.sololeveling.client;

import com.sololeveling.NpcEntity;
import com.sololeveling.SoloLeveling;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

public class NpcRenderer extends MobEntityRenderer<NpcEntity, PlayerEntityModel<NpcEntity>> {
    private static final Identifier[] SKINS = new Identifier[10];

    static {
        for (int i = 0; i < SKINS.length; i++) SKINS[i] = Identifier.of(SoloLeveling.MOD, "textures/entity/npc/npc_" + i + ".png");
    }

    public NpcRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new PlayerEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER), false), 0.5f);
        addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
    }

    @Override
    public Identifier getTexture(NpcEntity e) {
        return SKINS[Math.floorMod(e.getSkin(), SKINS.length)];
    }
}
