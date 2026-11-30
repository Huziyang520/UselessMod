package com.sorrowmist.useless.client.render.supervisor;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Quadrant;
import com.sorrowmist.useless.UselessMod;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedElementsHelper;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 读取 {@code supervisor_model} 描述的方块模型，用于样板总成的自绘几何。 */
public final class SupervisorModelLoader implements UnbakedModelLoader<SupervisorModelLoader.Model> {
    public static final SupervisorModelLoader INSTANCE = new SupervisorModelLoader();

    private SupervisorModelLoader() {
    }

    @Override
    public Model read(JsonObject jsonObject, JsonDeserializationContext context) {
        JsonObject source = GsonHelper.getAsJsonObject(jsonObject, "supervisor_model");
        return new Model(StandardModelParameters.parse(jsonObject, context), Geometry.read(source));
    }

    /** 未烘焙的模型，几何体在首次烘焙时生成。 */
    public static final class Model extends AbstractUnbakedModel {
        private final UnbakedGeometry geometry;

        Model(StandardModelParameters parameters, UnbakedGeometry geometry) {
            super(parameters);
            this.geometry = geometry;
        }

        @Override
        public UnbakedGeometry geometry() {
            return geometry;
        }
    }

    /** 元素集合；贴图引用在读取阶段就解析成绝对路径。 */
    static final class Geometry implements UnbakedGeometry {
        private final List<CuboidModelElement> elements;

        private Geometry(List<CuboidModelElement> elements) {
            this.elements = List.copyOf(elements);
        }

        @Override
        public QuadCollection bake(TextureSlots slots, ModelBaker baker, ModelState state, ModelDebugName name) {
            QuadCollection.Builder builder = new QuadCollection.Builder();
            UnbakedElementsHelper.bakeElements(
                    baker, builder, elements,
                    texture -> baker.materials().get(new Material(Identifier.parse(texture)), name),
                    state);
            return builder.build();
        }

        static Geometry read(JsonObject source) {
            Map<String, String> textures = new HashMap<>();
            JsonObject textureObject = GsonHelper.getAsJsonObject(source, "textures");
            for (Map.Entry<String, JsonElement> entry : textureObject.entrySet()) {
                if (!entry.getValue().isJsonPrimitive() || !entry.getValue().getAsJsonPrimitive().isString()) {
                    throw new JsonParseException("Supervisor texture must be a string: " + entry.getKey());
                }
                textures.put(entry.getKey(), entry.getValue().getAsString());
            }

            List<CuboidModelElement> elements = new ArrayList<>();
            JsonArray elementArray = GsonHelper.getAsJsonArray(source, "elements");
            for (int index = 0; index < elementArray.size(); index++) {
                JsonObject element = elementArray.get(index).getAsJsonObject();
                Vector3f from = readVector(element, "from");
                Vector3f to = readVector(element, "to");
                elements.add(new CuboidModelElement(
                        new Vector3f(from),
                        new Vector3f(to),
                        readFaces(GsonHelper.getAsJsonObject(element, "faces"), textures, from, to),
                        readRotation(element.has("rotation")
                                ? GsonHelper.getAsJsonObject(element, "rotation") : null),
                        GsonHelper.getAsBoolean(element, "shade", true),
                        0
                ));
            }
            return new Geometry(elements);
        }

        private static Map<Direction, CuboidFace> readFaces(JsonObject facesObject, Map<String, String> textures,
                                                            Vector3f from, Vector3f to) {
            EnumMap<Direction, CuboidFace> faces = new EnumMap<>(Direction.class);
            for (Map.Entry<String, JsonElement> entry : facesObject.entrySet()) {
                Direction direction = Direction.byName(entry.getKey());
                if (direction == null) {
                    throw new JsonParseException("Unknown Supervisor face: " + entry.getKey());
                }

                JsonObject face = entry.getValue().getAsJsonObject();
                CuboidFace.UVs uvs;
                if (face.has("uv")) {
                    JsonArray uvArray = GsonHelper.getAsJsonArray(face, "uv");
                    if (uvArray.size() != 4) {
                        throw new JsonParseException("Supervisor face UV must contain four values");
                    }
                    uvs = new CuboidFace.UVs(
                            GsonHelper.convertToFloat(uvArray.get(0), "uv[0]"),
                            GsonHelper.convertToFloat(uvArray.get(1), "uv[1]"),
                            GsonHelper.convertToFloat(uvArray.get(2), "uv[2]"),
                            GsonHelper.convertToFloat(uvArray.get(3), "uv[3]"));
                } else {
                    uvs = defaultUvs(from, to, direction);
                }

                int uvRotation = GsonHelper.getAsInt(face, "rotation", 0);
                if (uvRotation < 0 || uvRotation % 90 != 0 || uvRotation > 270) {
                    throw new JsonParseException("Invalid Supervisor UV rotation: " + uvRotation);
                }

                faces.put(direction, new CuboidFace(
                        null,
                        GsonHelper.getAsInt(face, "tintindex", -1),
                        resolveTexture(GsonHelper.getAsString(face, "texture"), textures),
                        uvs,
                        QUADRANTS[uvRotation / 90]
                ));
            }
            if (faces.isEmpty()) {
                throw new JsonParseException("Supervisor element must contain at least one face");
            }
            return Map.copyOf(faces);
        }

        private static final Quadrant[] QUADRANTS = {Quadrant.R0, Quadrant.R90, Quadrant.R180, Quadrant.R270};

        private static CuboidFace.UVs defaultUvs(Vector3f from, Vector3f to, Direction direction) {
            return switch (direction) {
                case DOWN -> new CuboidFace.UVs(from.x(), 16 - to.z(), to.x(), 16 - from.z());
                case UP -> new CuboidFace.UVs(from.x(), from.z(), to.x(), to.z());
                case NORTH -> new CuboidFace.UVs(16 - to.x(), 16 - to.y(), 16 - from.x(), from.y());
                case SOUTH -> new CuboidFace.UVs(from.x(), 16 - to.y(), to.x(), from.y());
                case WEST -> new CuboidFace.UVs(from.z(), 16 - to.y(), to.z(), from.y());
                case EAST -> new CuboidFace.UVs(16 - to.z(), 16 - to.y(), 16 - from.z(), from.y());
            };
        }

        /** 贴图引用支持 {@code #name} 形式的多级间接引用。 */
        private static String resolveTexture(String reference, Map<String, String> textures) {
            String current = reference;
            for (int depth = 0; depth < 8 && current.startsWith("#"); depth++) {
                String resolved = textures.get(current.substring(1));
                if (resolved == null) {
                    throw new JsonParseException("Missing Supervisor texture reference: " + current);
                }
                current = resolved;
            }
            return current.contains(":") ? current : UselessMod.MODID + ":" + current;
        }

        private static Vector3f readVector(JsonObject object, String key) {
            JsonArray values = GsonHelper.getAsJsonArray(object, key);
            if (values.size() != 3) {
                throw new JsonParseException("Supervisor " + key + " must contain three values");
            }
            return new Vector3f(
                    GsonHelper.convertToFloat(values.get(0), key + "[0]"),
                    GsonHelper.convertToFloat(values.get(1), key + "[1]"),
                    GsonHelper.convertToFloat(values.get(2), key + "[2]")
            );
        }

        private static CuboidRotation readRotation(JsonObject rotation) {
            if (rotation == null) {
                return null;
            }
            Vector3f origin = readVector(rotation, "origin").mul(1.0F / 16.0F);
            Matrix4f transform = new Matrix4f().translate(origin.x(), origin.y(), origin.z());
            if (rotation.has("axis")) {
                Direction.Axis axis = Direction.Axis.byName(GsonHelper.getAsString(rotation, "axis"));
                if (axis == null) {
                    throw new JsonParseException("Invalid Supervisor rotation axis");
                }
                float angle = (float) Math.toRadians(GsonHelper.getAsFloat(rotation, "angle"));
                switch (axis) {
                    case X -> transform.rotateX(angle);
                    case Y -> transform.rotateY(angle);
                    case Z -> transform.rotateZ(angle);
                }
            } else {
                float x = (float) Math.toRadians(getOptionalFloat(rotation, "x"));
                float y = (float) Math.toRadians(getOptionalFloat(rotation, "y"));
                float z = (float) Math.toRadians(getOptionalFloat(rotation, "z"));
                transform.rotateZYX(z, y, x);
            }
            Matrix4f matrix = transform.translate(-origin.x(), -origin.y(), -origin.z());
            return new CuboidRotation(origin, () -> matrix, true, matrix);
        }

        private static float getOptionalFloat(JsonObject object, String key) {
            return object.has(key) ? GsonHelper.getAsFloat(object, key) : 0.0F;
        }
    }
}
