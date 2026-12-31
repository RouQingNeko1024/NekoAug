package net.airplus.via;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.util.EnumFacing;

/** Fully colored modern icons must not inherit potion, egg, block or leather proxy tint. */
class ViaUntintedItemModel implements IBakedModel {
    private final IBakedModel source;
    private final List<BakedQuad> general;
    private final Map<EnumFacing, List<BakedQuad>> faces =
            new EnumMap<EnumFacing, List<BakedQuad>>(EnumFacing.class);

    static IBakedModel wrap(IBakedModel source) {
        if (source.isBuiltInRenderer()) return source;
        boolean tinted = tinted(source.getGeneralQuads());
        for (EnumFacing face : EnumFacing.values()) tinted |= tinted(source.getFaceQuads(face));
        if (!tinted) return source;
        return new ViaUntintedItemModel(source);
    }

    private ViaUntintedItemModel(IBakedModel source) {
        this.source = source;
        this.general = clearTint(source.getGeneralQuads());
        for (EnumFacing face : EnumFacing.values()) faces.put(face, clearTint(source.getFaceQuads(face)));
    }

    private static boolean tinted(List<BakedQuad> quads) {
        if (quads != null) for (BakedQuad quad : quads) if (quad.hasTintIndex()) return true;
        return false;
    }

    private static List<BakedQuad> clearTint(List<BakedQuad> quads) {
        if (quads == null || quads.isEmpty()) return Collections.emptyList();
        List<BakedQuad> result = new ArrayList<BakedQuad>(quads.size());
        for (BakedQuad quad : quads) result.add(quad.hasTintIndex()
                ? new BakedQuad(quad.getVertexData(), -1, quad.getFace()) : quad);
        return Collections.unmodifiableList(result);
    }

    public List<BakedQuad> getFaceQuads(EnumFacing face) { return faces.get(face); }
    public List<BakedQuad> getGeneralQuads() { return general; }
    public boolean isAmbientOcclusion() { return source.isAmbientOcclusion(); }
    public boolean isGui3d() { return source.isGui3d(); }
    public boolean isBuiltInRenderer() { return source.isBuiltInRenderer(); }
    public TextureAtlasSprite getParticleTexture() { return source.getParticleTexture(); }
    public ItemCameraTransforms getItemCameraTransforms() { return source.getItemCameraTransforms(); }
}
