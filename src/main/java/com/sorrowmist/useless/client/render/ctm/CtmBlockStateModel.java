package com.sorrowmist.useless.client.render.ctm;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.1.2 的 CTM 模型：在 {@code collectParts} 阶段把原模型分部件按连接位掩码切成四象限，
 * 每个象限改用 base 或 ctm 贴图。原实现的插值逻辑保持不变，只换了顶点与 UV 的存取方式。
 */
final class CtmBlockStateModel implements DynamicBlockStateModel {
    private final BlockStateModel original;
    private final List<SpritePair> spritePairs;

    CtmBlockStateModel(BlockStateModel original, TextureAtlasSprite baseSprite,
                       TextureAtlasSprite ctmSprite) {
        this(original, baseSprite, ctmSprite, null, null);
    }

    CtmBlockStateModel(BlockStateModel original, TextureAtlasSprite baseSprite,
                       TextureAtlasSprite ctmSprite,
                       TextureAtlasSprite overlayBaseSprite,
                       TextureAtlasSprite overlayCtmSprite) {
        this.original = original;
        List<SpritePair> pairs = new ArrayList<>(2);
        pairs.add(new SpritePair(baseSprite, ctmSprite));
        if (overlayBaseSprite != null && overlayCtmSprite != null) {
            pairs.add(new SpritePair(overlayBaseSprite, overlayCtmSprite));
        }
        this.spritePairs = List.copyOf(pairs);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        original.collectParts(random, output);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
                             RandomSource random, List<BlockStateModelPart> output) {
        List<BlockStateModelPart> source = new ArrayList<>();
        original.collectParts(level, pos, state, random, source);
        long packed = CtmConnectionMask.collect(level, pos, state);
        for (BlockStateModelPart part : source) {
            output.add(new CtmPart(part, packed, spritePairs));
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return original.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return original.materialFlags();
    }

    private record SpritePair(TextureAtlasSprite base, TextureAtlasSprite ctm) {
    }

    /** 单次输出：四个象限各一条四元组。 */
    private static final class CtmPart implements BlockStateModelPart {
        private final BlockStateModelPart source;
        private final long mask;
        private final List<SpritePair> spritePairs;
        private final List<BakedQuad>[] cache = new List[7];

        CtmPart(BlockStateModelPart source, long mask, List<SpritePair> spritePairs) {
            this.source = source;
            this.mask = mask;
            this.spritePairs = spritePairs;
        }

        @Override
        public List<BakedQuad> getQuads(Direction face) {
            if (face == null) {
                List<BakedQuad> all = new ArrayList<>();
                for (Direction dir : Direction.values()) {
                    all.addAll(getQuads(dir));
                }
                return all;
            }
            int index = face.ordinal();
            List<BakedQuad> cached = cache[index];
            if (cached == null) {
                cached = sliceAll(source.getQuads(face), face, mask, spritePairs);
                cache[index] = cached;
            }
            return cached;
        }

        @Override
        public boolean useAmbientOcclusion() {
            return source.useAmbientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return source.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return source.materialFlags();
        }
    }

    private static List<BakedQuad> sliceAll(List<BakedQuad> source, Direction face, long packed,
                                            List<SpritePair> spritePairs) {
        if (source.isEmpty()) {
            return List.of();
        }
        List<BakedQuad> result = new ArrayList<>(source.size() * 4);
        int mask = CtmConnectionMask.forFace(packed, face);
        for (BakedQuad quad : source) {
            SpritePair pair = spritePairFor(quad, spritePairs);
            if (pair == null) {
                result.add(quad);
                continue;
            }
            result.addAll(slice(quad, mask, face, pair.base(), pair.ctm()));
        }
        return List.copyOf(result);
    }

    private static List<BakedQuad> slice(BakedQuad source, int mask, Direction face,
                                         TextureAtlasSprite baseSprite,
                                         TextureAtlasSprite ctmSprite) {
        Vector3fc[] positions = new Vector3fc[4];
        float[][][] uv = new float[2][2][2];
        float[][][] corners = new float[2][2][3];
        boolean[][] found = new boolean[2][2];
        CtmFaceAxes axes = CtmFaceAxes.forFace(face);
        for (int vertex = 0; vertex < 4; vertex++) {
            positions[vertex] = source.position(vertex);
            float x = positions[vertex].x();
            float y = positions[vertex].y();
            float z = positions[vertex].z();
            int cornerX = snap(coordinate(axes.right(), x, y, z));
            int cornerY = snap(coordinate(axes.down(), x, y, z));
            found[cornerX][cornerY] = true;
            corners[cornerX][cornerY][0] = x;
            corners[cornerX][cornerY][1] = y;
            corners[cornerX][cornerY][2] = z;
            float localU = baseSprite.getU(uOf(source.packedUV(vertex)));
            float localV = baseSprite.getV(vOf(source.packedUV(vertex)));
            uv[cornerX][cornerY] = new float[]{localU, localV};
        }
        if (!found[0][0] || !found[1][0] || !found[0][1] || !found[1][1]) {
            return List.of(source);
        }

        List<BakedQuad> result = new ArrayList<>(4);
        for (int cornerY = 0; cornerY < 2; cornerY++) {
            for (int cornerX = 0; cornerX < 2; cornerX++) {
                CtmQuadrantSelector.Tile tile = CtmQuadrantSelector.select(mask, cornerX, cornerY);
                TextureAtlasSprite sprite = tile.baseTexture() ? baseSprite : ctmSprite;
                Vector3f[] outPositions = new Vector3f[4];
                long[] outUv = new long[4];
                for (int vertex = 0; vertex < 4; vertex++) {
                    float x = positions[vertex].x();
                    float y = positions[vertex].y();
                    float z = positions[vertex].z();
                    float vertexU = coordinate(axes.right(), x, y, z);
                    float vertexV = coordinate(axes.down(), x, y, z);
                    float geometryU = (cornerX + snap(vertexU)) * 0.5F;
                    float geometryV = (cornerY + snap(vertexV)) * 0.5F;
                    outPositions[vertex] = new Vector3f(
                            bilinear(corners[0][0][0], corners[1][0][0], corners[0][1][0], corners[1][1][0], geometryU, geometryV),
                            bilinear(corners[0][0][1], corners[1][0][1], corners[0][1][1], corners[1][1][1], geometryU, geometryV),
                            bilinear(corners[0][0][2], corners[1][0][2], corners[0][1][2], corners[1][1][2], geometryU, geometryV));
                    float interpolatedU = bilinear(uv[0][0][0], uv[1][0][0], uv[0][1][0], uv[1][1][0], geometryU, geometryV);
                    float interpolatedV = bilinear(uv[0][0][1], uv[1][0][1], uv[0][1][1], uv[1][1][1], geometryU, geometryV);
                    float textureU = tile.baseTexture()
                            ? interpolatedU
                            : (tile.x() + normalizeWithin(interpolatedU,
                                    bilinear(uv[0][0][0], uv[1][0][0], uv[0][1][0], uv[1][1][0], cornerX * 0.5F, geometryV),
                                    bilinear(uv[0][0][0], uv[1][0][0], uv[0][1][0], uv[1][1][0], (cornerX + 1) * 0.5F, geometryV))) * 0.25F;
                    float textureV = tile.baseTexture()
                            ? interpolatedV
                            : (tile.y() + normalizeWithin(interpolatedV,
                                    bilinear(uv[0][0][1], uv[1][0][1], uv[0][1][1], uv[1][1][1], geometryU, cornerY * 0.5F),
                                    bilinear(uv[0][0][1], uv[1][0][1], uv[0][1][1], uv[1][1][1], geometryU, (cornerY + 1) * 0.5F))) * 0.25F;
                    outUv[vertex] = packUv(sprite.getU(textureU), sprite.getV(textureV));
                }
                result.add(new BakedQuad(outPositions[0], outPositions[1], outPositions[2], outPositions[3],
                        outUv[0], outUv[1], outUv[2], outUv[3],
                        source.direction(), quadMaterial(sprite, source)));
            }
        }
        return result;
    }

    private static BakedQuad.MaterialInfo quadMaterial(TextureAtlasSprite sprite, BakedQuad source) {
        BakedQuad.MaterialInfo info = source.materialInfo();
        return new BakedQuad.MaterialInfo(sprite, info.layer(), info.itemRenderType(),
                info.tintIndex(), info.shade(), info.lightEmission());
    }

    private static SpritePair spritePairFor(BakedQuad quad, List<SpritePair> spritePairs) {
        for (SpritePair sprites : spritePairs) {
            if (quad.materialInfo().sprite() == sprites.base()
                    || quad.materialInfo().sprite().contents().name()
                    .equals(sprites.base().contents().name())) {
                return sprites;
            }
        }
        return null;
    }

    private static float coordinate(Direction direction, float x, float y, float z) {
        float value = switch (direction.getAxis()) {
            case X -> x;
            case Y -> y;
            case Z -> z;
        };
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? value : 1.0F - value;
    }

    private static float normalizeWithin(float value, float min, float max) {
        if (Math.abs(max - min) < 1.0e-6F) {
            return 0.5F;
        }
        return Math.max(0.0F, Math.min(1.0F, (value - min) / (max - min)));
    }

    private static int snap(float coordinate) {
        return coordinate < 0.5F ? 0 : 1;
    }

    private static float bilinear(float topLeft, float topRight, float bottomLeft,
                                  float bottomRight, float u, float v) {
        float top = topLeft + (topRight - topLeft) * u;
        float bottom = bottomLeft + (bottomRight - bottomLeft) * u;
        return top + (bottom - top) * v;
    }

    private static long packUv(float u, float v) {
        return UVPair.pack(u, v);
    }

    private static float uOf(long packed) {
        return UVPair.unpackU(packed);
    }

    private static float vOf(long packed) {
        return UVPair.unpackV(packed);
    }
}
