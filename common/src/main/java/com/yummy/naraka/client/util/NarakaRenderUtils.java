package com.yummy.naraka.client.util;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.yummy.naraka.client.NarakaShaders;
import com.yummy.naraka.util.Color;
import com.yummy.naraka.util.NarakaUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

public class NarakaRenderUtils {
    public static final int MAX_TAIL_ALPHA = 0xff;
    public static final float SIN_45 = (float) Math.sin(Math.PI / 4);

    private static final List<Vector3f> VERTICAL = List.of(
            new Vector3f(0.5f, 0, 0.5f),
            new Vector3f(0.5f, 0, -0.5f),
            new Vector3f(-0.5f, 0, -0.5f),
            new Vector3f(-0.5f, 0, 0.5f)
    );

    private static final List<Vector3f> HORIZONTAL_X = List.of(
            new Vector3f(0, 0, -0.5f),
            new Vector3f(0, 1, -0.5f),
            new Vector3f(0, 1, 0.5f),
            new Vector3f(0, 0, 0.5f)
    );

    private static final List<Vector3f> HORIZONTAL_Z = List.of(
            new Vector3f(-0.5f, 0, 0),
            new Vector3f(-0.5f, 1, 0),
            new Vector3f(0.5f, 1, 0),
            new Vector3f(0.5f, 0, 0)
    );

    private static final Map<Direction.Axis, List<Vector3f>> VERTEX_MAPPINGS = Map.of(
            Direction.Axis.Y, VERTICAL,
            Direction.Axis.X, HORIZONTAL_X,
            Direction.Axis.Z, HORIZONTAL_Z
    );

    public static final List<Vector2f> DEFAULT_UVS = createUVList(0, 0, 1, 1);

    public static List<Vector2f> createUVList(float u, float v, float width, float height) {
        return List.of(
                new Vector2f(u, v + height),
                new Vector2f(u, v),
                new Vector2f(u + width, v),
                new Vector2f(u + width, v + height)
        );
    }

    public static void vertices(PoseStack.Pose pose, VertexConsumer vertexConsumer, List<Vector3f> vertices, List<Vector2f> uvs, int packedLight, int packedOverlay, int color, Direction direction, boolean reverse) {
        Vec3i normal = direction.getNormal();
        NarakaUtils.iterate(vertices, uvs, (vertex, uv) -> {
            vertexConsumer.vertex(pose.pose(), vertex.x, vertex.y, vertex.z)
                    .color(color)
                    .uv(uv.x, uv.y)
                    .overlayCoords(packedOverlay)
                    .uv2(packedLight)
                    .normal(pose.normal(), normal.getX(), normal.getY(), normal.getZ())
                    .endVertex();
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

    public static void renderFlatImage(PoseStack.Pose pose, VertexConsumer vertexConsumer, List<Vector3f> vertices, float u, float v, float width, float height, int packedLight, int packedOverlay, int color) {
        List<Vector2f> uvs = createUVList(u, v, width, height);
        vertices(pose, vertexConsumer, vertices, uvs, packedLight, packedOverlay, color, Direction.UP, false);
        vertices(pose, vertexConsumer, vertices, uvs, packedLight, packedOverlay, color, Direction.UP, true);
    }

    public static Vector3f vector3f(Vec3 vec3) {
        return new Vector3f((float) vec3.x, (float) vec3.y, (float) vec3.z);
    }

    public static void renderTailPart(PoseStack.Pose pose, VertexConsumer vertexConsumer, Vector3f from, Vector3f to, float tailWidth, float index, float size, int color) {
        NarakaRenderUtils.renderFlatImage(pose, vertexConsumer,
                createVertices(from, to, tailWidth, NarakaRenderUtils::modifyY), index, index, size, size,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color
        );
    }

    public static List<Vector3f> createVertices(Vector3f from, Vector3f to, float interval, BiFunction<Vector3f, Float, Vector3f> modifier) {
        return List.of(
                modifier.apply(from, interval),
                modifier.apply(from, -interval),
                modifier.apply(to, -interval),
                modifier.apply(to, interval)
        );
    }

    public static Vector3f modifyX(Vector3f vector, float interval) {
        return vector.add(interval, 0, 0, new Vector3f());
    }

    public static Vector3f modifyY(Vector3f vector, float interval) {
        return vector.add(0, interval, 0, new Vector3f());
    }

    public static Vector3f modifyZ(Vector3f vector, float interval) {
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

    public static <T> void submitModelWithFoilRenderTypes(EntityModel<? super T> model, PoseStack poseStack, RenderType renderType, MultiBufferSource bufferSource, int packedLight, boolean hasFoil) {
        VertexConsumer vertexConsumer = ItemRenderer.getFoilBuffer(bufferSource, renderType, false, hasFoil);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }

    public static void applyYZSpin(PoseStack poseStack, float rotation) {
        poseStack.mulPose(new Quaternionf().setAngleAxis(Mth.PI / 3, SIN_45, 0, SIN_45));
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.mulPose(Axis.ZP.rotationDegrees(rotation * 2));
    }

    public static void renderRhombus(PoseStack.Pose pose, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float width, float height, int alpha, int color) {
        vertexConsumer.vertex(pose.pose(), 0, height, 0)
                .color(Color.combine(alpha, color))
                .uv(0, 1)
                .overlayCoords(packedOverlay)
                .uv2(packedLight)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
        vertexConsumer.vertex(pose.pose(), -width, 0, 0)
                .color(Color.combine(alpha, color))
                .uv(0, 0)
                .overlayCoords(packedOverlay)
                .uv2(packedLight)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
        vertexConsumer.vertex(pose.pose(), 0, -height, 0)
                .color(Color.combine(alpha, color))
                .uv(1, 0)
                .overlayCoords(packedOverlay)
                .uv2(packedLight)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
        vertexConsumer.vertex(pose.pose(), width, 0, 0)
                .color(Color.combine(alpha, color))
                .uv(1, 1)
                .overlayCoords(packedOverlay)
                .uv2(packedLight)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
    }

    public static void renderRhombus(PoseStack.Pose pose, VertexConsumer vertexConsumer, float width, float height, int alpha, int color) {
        vertexConsumer.vertex(pose.pose(), 0, height, 0)
                .normal(pose.normal(), 0, 1, 0)
                .color(Color.combine(alpha, color))
                .endVertex();
        vertexConsumer.vertex(pose.pose(), -width, 0, 0)
                .normal(pose.normal(), 0, 1, 0)
                .color(Color.combine(alpha, color))
                .endVertex();
        vertexConsumer.vertex(pose.pose(), 0, -height, 0)
                .normal(pose.normal(), 0, 1, 0)
                .color(Color.combine(alpha, color))
                .endVertex();
        vertexConsumer.vertex(pose.pose(), width, 0, 0)
                .normal(pose.normal(), 0, 1, 0)
                .color(Color.combine(alpha, color))
                .endVertex();
    }

    public static void drawFullScreenBuffer(RenderTarget renderTarget) {
        int width = renderTarget.width;
        int height = renderTarget.height;
        float u = renderTarget.viewWidth / (float) renderTarget.width;
        float v = renderTarget.viewHeight / (float) renderTarget.height;

        BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLIT_SCREEN);
        bufferBuilder.vertex(0.0F, height, 0.0F).uv(0, 0).color(-1).endVertex();
        bufferBuilder.vertex(width, height, 0.0F).uv(u, 0).color(-1).endVertex();
        bufferBuilder.vertex(width, 0.0F, 0.0F).uv(u, v).color(-1).endVertex();
        bufferBuilder.vertex(0.0F, 0.0F, 0.0F).uv(0, v).color(-1).endVertex();
        BufferUploader.draw(bufferBuilder.end());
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
        vertexConsumer.vertex(pose.pose(), position.x(), position.y(), position.z()).color(color).endVertex();
    }

    public static void copyDepth(RenderTarget sourceTarget, RenderTarget destinationTarget) {
        destinationTarget.bindWrite(true);

        RenderSystem.colorMask(false, false, false, false);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();

        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.copyDepth());
        shaderInstance.setSampler("DepthSampler", sourceTarget.getDepthTextureId());
        Matrix4f matrix4f = new Matrix4f().setOrtho(0.0F, destinationTarget.width, destinationTarget.height, 0.0F, 1000.0F, 3000.0F);
        RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
        if (shaderInstance.MODEL_VIEW_MATRIX != null) {
            shaderInstance.MODEL_VIEW_MATRIX.set(new Matrix4f().translation(0.0F, 0.0F, -2000.0F));
        }

        if (shaderInstance.PROJECTION_MATRIX != null) {
            shaderInstance.PROJECTION_MATRIX.set(matrix4f);
        }
        shaderInstance.apply();
        drawFullScreenBuffer(destinationTarget);
        shaderInstance.clear();

        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.enableCull();
    }

    public static void clearDepthFromTexture(RenderTarget renderTarget, int textureId) {
        renderTarget.bindWrite(false);

        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.clearHandMask());

        Matrix4f matrix4f = (new Matrix4f()).setOrtho(0.0F, renderTarget.width, renderTarget.height, 0.0F, 1000.0F, 3000.0F);
        RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
        if (shaderInstance.MODEL_VIEW_MATRIX != null) {
            shaderInstance.MODEL_VIEW_MATRIX.set((new Matrix4f()).translation(0.0F, 0.0F, -2000.0F));
        }

        if (shaderInstance.PROJECTION_MATRIX != null) {
            shaderInstance.PROJECTION_MATRIX.set(matrix4f);
        }

        shaderInstance.setSampler("DiffuseSampler", textureId);
        shaderInstance.apply();
        NarakaRenderUtils.drawFullScreenBuffer(renderTarget);
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
    }
}
