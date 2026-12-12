package com.yummy.naraka.client.util;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.util.NarakaUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.*;

import java.lang.Math;
import java.util.*;
import java.util.function.BiFunction;

public class NarakaRenderUtils {
    public static final int MAX_TAIL_ALPHA = 0xff;
    public static final float SIN_45 = (float) Math.sin(Math.PI / 4);

    private static final List<Vector3fc> VERTICAL = List.of(
            new Vector3f(0.5f, 0, 0.5f),
            new Vector3f(0.5f, 0, -0.5f),
            new Vector3f(-0.5f, 0, -0.5f),
            new Vector3f(-0.5f, 0, 0.5f)
    );

    private static final List<Vector3fc> HORIZONTAL_X = List.of(
            new Vector3f(0, 0, -0.5f),
            new Vector3f(0, 1, -0.5f),
            new Vector3f(0, 1, 0.5f),
            new Vector3f(0, 0, 0.5f)
    );

    private static final List<Vector3fc> HORIZONTAL_Z = List.of(
            new Vector3f(-0.5f, 0, 0),
            new Vector3f(-0.5f, 1, 0),
            new Vector3f(0.5f, 1, 0),
            new Vector3f(0.5f, 0, 0)
    );

    private static final Map<Direction.Axis, List<Vector3fc>> VERTEX_MAPPINGS = Map.of(
            Direction.Axis.Y, VERTICAL,
            Direction.Axis.X, HORIZONTAL_X,
            Direction.Axis.Z, HORIZONTAL_Z
    );

    public static final List<Vector2fc> DEFAULT_UVS = createUVList(0, 0, 1, 1);

    public static List<Vector2fc> createUVList(float u, float v, float width, float height) {
        return List.of(
                new Vector2f(u, v + height),
                new Vector2f(u, v),
                new Vector2f(u + width, v),
                new Vector2f(u + width, v + height)
        );
    }

    public static void vertices(PoseStack.Pose pose, VertexConsumer vertexConsumer, List<Vector3fc> vertices, List<Vector2fc> uvs, int packedLight, int packedOverlay, int color, Direction direction, boolean reverse) {
        Vec3i normal = direction.getUnitVec3i();
        NarakaUtils.iterate(vertices, uvs, (vertex, uv) -> {
            vertexConsumer.addVertex(pose, vertex.x(), vertex.y(), vertex.z())
                    .setColor(color)
                    .setLight(packedLight)
                    .setOverlay(packedOverlay)
                    .setUv(uv.x(), uv.y())
                    .setNormal(pose, normal.getX(), normal.getY(), normal.getZ());
        }, reverse);
    }

    private static Direction getNormal(Direction.Axis axis) {
        if (axis.isVertical())
            return Direction.UP;
        if (axis == Direction.Axis.X)
            return Direction.SOUTH;
        return Direction.EAST;
    }

    public static void renderFlatImage(PoseStack.Pose pose, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color, Direction.Axis face) {
        vertices(pose, vertexConsumer, VERTEX_MAPPINGS.get(face), DEFAULT_UVS, packedLight, packedOverlay, color, getNormal(face), false);
    }

    public static void renderFlatImage(PoseStack.Pose pose, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color, Direction.Axis face, boolean reverse) {
        vertices(pose, vertexConsumer, VERTEX_MAPPINGS.get(face), DEFAULT_UVS, packedLight, packedOverlay, color, getNormal(face), reverse);
    }

    public static void renderFlatImage(PoseStack.Pose pose, VertexConsumer vertexConsumer, List<Vector3fc> vertices, float u, float v, float width, float height, int packedLight, int packedOverlay, int color) {
        List<Vector2fc> uvs = createUVList(u, v, width, height);
        vertices(pose, vertexConsumer, vertices, uvs, packedLight, packedOverlay, color, Direction.UP, false);
        vertices(pose, vertexConsumer, vertices, uvs, packedLight, packedOverlay, color, Direction.UP, true);
    }

    public static Vector3f vector3f(Vec3 vec3) {
        return new Vector3f((float) vec3.x, (float) vec3.y, (float) vec3.z);
    }

    public static void renderTailPart(PoseStack.Pose pose, VertexConsumer vertexConsumer, Vector3fc from, Vector3fc to, float tailWidth, float index, float size, int color) {
        NarakaRenderUtils.renderFlatImage(pose, vertexConsumer,
                createVertices(from, to, tailWidth, NarakaRenderUtils::modifyY), index, index, size, size,
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color
        );
    }

    public static List<Vector3fc> createVertices(Vector3fc from, Vector3fc to, float interval, BiFunction<Vector3fc, Float, Vector3fc> modifier) {
        return List.of(
                modifier.apply(from, interval),
                modifier.apply(from, -interval),
                modifier.apply(to, -interval),
                modifier.apply(to, interval)
        );
    }

    public static Vector3fc modifyX(Vector3fc vector, float interval) {
        return vector.add(interval, 0, 0, new Vector3f());
    }

    public static Vector3fc modifyY(Vector3fc vector, float interval) {
        return vector.add(0, interval, 0, new Vector3f());
    }

    public static Vector3fc modifyZ(Vector3fc vector, float interval) {
        return vector.add(0, 0, interval, new Vector3f());
    }

    public static Player getCurrentPlayer() {
        Player player = Minecraft.getInstance().player;
        if (player == null)
            throw new IllegalStateException("Current player is null");
        return player;
    }

    public static boolean isCurrentPlayer(LivingEntity livingEntity) {
        Player player = Minecraft.getInstance().player;
        if (player == null)
            return false;
        return player.getUUID().equals(livingEntity.getUUID());
    }

    public static void applyYZSpin(PoseStack poseStack, float rotation) {
        poseStack.rotate(new Quaternionf().setAngleAxis(Mth.PI / 3, SIN_45, 0, SIN_45));
        poseStack.rotate(Axis.YP.rotationDegrees(rotation));
        poseStack.rotate(Axis.ZP.rotationDegrees(rotation * 2));
    }

    public static void renderRhombus(PoseStack.Pose pose, VertexConsumer vertexConsumer, float width, float height, int packedLight, int alpha, int color) {
        vertexConsumer.addVertex(pose, 0, height, 0)
                .setUv(0, 1)
                .setLight(packedLight)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
        vertexConsumer.addVertex(pose, -width, 0, 0)
                .setUv(0, 0)
                .setLight(packedLight)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
        vertexConsumer.addVertex(pose, 0, -height, 0)
                .setUv(1, 0)
                .setLight(packedLight)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
        vertexConsumer.addVertex(pose, width, 0, 0)
                .setUv(1, 1)
                .setLight(packedLight)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
    }

    public static void renderRhombus(PoseStack.Pose pose, VertexConsumer vertexConsumer, float width, float height, int alpha, int color) {
        vertexConsumer.addVertex(pose, 0, height, 0)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
        vertexConsumer.addVertex(pose, -width, 0, 0)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
        vertexConsumer.addVertex(pose, 0, -height, 0)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
        vertexConsumer.addVertex(pose, width, 0, 0)
                .setNormal(pose, 0, 1, 0)
                .setColor(ARGB.color(alpha, color));
    }

    public static void executeNarakaPhase(String name, NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget, RenderTarget renderTarget, RenderTypeGroup renderTypeGroup) {
        executeNarakaPhase(name, narakaPreparedFrameExtension, mainTarget, renderTarget, renderTypeGroup, Optional.of(LevelRenderer.ZERO_CLEAR_COLOR));
    }

    public static void executeNarakaPhase(String name, NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget, RenderTarget renderTarget, RenderTypeGroup renderTypeGroup, Optional<Vector4fc> clearColor) {
        Objects.requireNonNull(renderTarget.getColorTextureView());
        Objects.requireNonNull(mainTarget.getDepthTextureView());

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> name, RenderPassLayouts.COLOR_DEPTH, renderTarget.getColorTextureView(), clearColor, mainTarget.getDepthTextureView(), OptionalDouble.empty())
        ) {
            RenderSystem.bindDefaultUniforms(renderPass);
            narakaPreparedFrameExtension.naraka$executePhase(renderPass, renderTypeGroup);
        }
    }

    public static void pillar(VertexConsumer vertexConsumer, PoseStack.Pose pose, float innerSize, float outerSize, float minY, float maxY, int color) {
        plane(vertexConsumer, pose, new Vector3f(-innerSize, minY, outerSize), new Vector3f(innerSize, maxY, outerSize), color);
        plane(vertexConsumer, pose, new Vector3f(-innerSize, maxY, -outerSize), new Vector3f(innerSize, minY, -outerSize), color);
        plane(vertexConsumer, pose, new Vector3f(outerSize, minY, innerSize), new Vector3f(outerSize, maxY, -innerSize), color);
        plane(vertexConsumer, pose, new Vector3f(-outerSize, maxY, innerSize), new Vector3f(-outerSize, minY, -innerSize), color);
    }

    public static void plane(VertexConsumer vertexConsumer, PoseStack.Pose pose, Vector3f min, Vector3f max, int color) {
        vertex(vertexConsumer, pose, new Vector3f(min.x, max.y, min.z), color);
        vertex(vertexConsumer, pose, new Vector3f(min.x, min.y, min.z), color);
        vertex(vertexConsumer, pose, new Vector3f(max.x, min.y, max.z), color);
        vertex(vertexConsumer, pose, new Vector3f(max.x, max.y, max.z), color);
    }

    public static void vertex(VertexConsumer vertexConsumer, PoseStack.Pose pose, Vector3f position, int color) {
        vertexConsumer.addVertex(pose, position)
                .setNormal(0, 1, 0)
                .setColor(color)
                .setUv(0, 0)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setOverlay(OverlayTexture.NO_OVERLAY);
    }
}
