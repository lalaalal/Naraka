package com.yummy.naraka.client.renderer.entity.state;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.world.entity.ScarfWavingData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ScarfMesh {
    private final WavingScarfRenderState.ModelData modelData;
    private final List<ScarfQuad> quads;

    public static List<ScarfMesh> fromModelData(List<WavingScarfRenderState.ModelData> modelDataList, ScarfWavingData scarfWavingData, float partialTick) {
        return modelDataList.stream()
                .map(modelData -> new ScarfMesh(modelData, scarfWavingData, partialTick))
                .toList();
    }

    private static Vector3f[][] createGrid(WavingScarfRenderState.ModelData modelData, ScarfWavingData wavingData, float partialTick) {
        WavingScarfTexture textureInfo = modelData.textureInfo();
        WavingScarfPose scarfPose = modelData.pose();

        int verticalSize = wavingData.getVerticalSize();
        int horizontalSize = wavingData.getHorizontalSize();

        float partWidth = textureInfo.widthInRatio() / horizontalSize;
        float partHeight = textureInfo.heightInRatio() / verticalSize;

        float baseY = wavingData.getVerticalPosition(scarfPose.waveOffset() - 1, partialTick)
                + wavingData.getHorizontalPosition(-1, partialTick);

        Matrix4f rootMatrix = new Matrix4f().identity()
                .rotate(Axis.XN.rotationDegrees(wavingData.getScarfRotationDegree(partialTick)));

        Vector3f[][] grid = new Vector3f[verticalSize + 1][horizontalSize + 1];

        float cumulativeShift = 0f;
        for (int row = 0; row <= verticalSize; row++) {
            int waveRowIndex = row - 1 + scarfPose.waveOffset();
            float rowShift = (row == 0) ? 0f : wavingData.getVerticalShift(row - 1, partialTick);
            cumulativeShift += rowShift;

            float z = partHeight * row;

            for (int col = 0; col <= horizontalSize; col++) {
                float x = cumulativeShift + partWidth * col;
                float waveY = wavingData.getVerticalPosition(waveRowIndex, partialTick)
                        + wavingData.getHorizontalPosition(col - 1, partialTick);
                float y = -baseY + waveY;

                Vector3f pos = new Vector3f(x, y, z);
                rootMatrix.transformPosition(pos);
                grid[row][col] = pos;
            }
        }
        return grid;
    }

    private static List<ScarfQuad> createQuads(WavingScarfRenderState.ModelData modelData, ScarfWavingData wavingData, Vector3f[][] grid) {
        WavingScarfTexture textureInfo = modelData.textureInfo();

        int verticalSize = wavingData.getVerticalSize();
        int horizontalSize = wavingData.getHorizontalSize();

        float partWidth = textureInfo.widthInRatio() / horizontalSize;
        float partHeight = textureInfo.heightInRatio() / verticalSize;

        float u = textureInfo.u();
        float v = textureInfo.v();

        List<ScarfQuad> quads = new ArrayList<>(verticalSize * horizontalSize);

        for (int vertical = 0; vertical < verticalSize; vertical++) {
            float currentV = v + partHeight * vertical;

            for (int horizontal = 0; horizontal < horizontalSize; horizontal++) {
                float currentU = u + partWidth * horizontal;

                List<Vector3fc> vertices = List.of(
                        grid[vertical + 1][horizontal],
                        grid[vertical][horizontal],
                        grid[vertical][horizontal + 1],
                        grid[vertical + 1][horizontal + 1]
                );

                List<Vector2fc> uvs = NarakaRenderUtils.createUVList(currentU, currentV, partWidth, partHeight);
                quads.add(new ScarfQuad(vertices, uvs));
            }
        }

        return quads;
    }

    public ScarfMesh(WavingScarfRenderState.ModelData modelData, ScarfWavingData wavingData, float partialTick) {
        Vector3f[][] grid = createGrid(modelData, wavingData, partialTick);
        this.modelData = modelData;
        this.quads = createQuads(modelData, wavingData, grid);
    }

    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            Function<WavingScarfTexture, RenderType> outsideRenderTypeSelector,
            Function<WavingScarfTexture, RenderType> insideRenderTypeSelector,
            int packedLight,
            int color
    ) {
        poseStack.pushPose();
        WavingScarfPose scarfPose = modelData.pose();
        WavingScarfTexture textureInfo = modelData.textureInfo();
        RenderType outsideRenderType = outsideRenderTypeSelector.apply(textureInfo);
        RenderType insideRenderType = insideRenderTypeSelector.apply(textureInfo);
        float scale = scarfPose.scale();
        Vec3 translation = scarfPose.translation();
        poseStack.scale(-scale, -scale, scale);
        poseStack.translate(translation);

        submitNodeCollector.submitCustomGeometry(poseStack, insideRenderType, (pose, vertexConsumer) -> {
            render(pose, vertexConsumer, packedLight, color, false);
        });

        submitNodeCollector.submitCustomGeometry(poseStack, outsideRenderType, (pose, vertexConsumer) -> {
            render(pose, vertexConsumer, OverlayTexture.NO_OVERLAY, color, true);
        });
        poseStack.popPose();
    }

    private void render(PoseStack.Pose pose, VertexConsumer vertexConsumer, int packedLight, int color, boolean reversed) {
        for (ScarfQuad quad : quads) {
            NarakaRenderUtils.vertices(
                    pose, vertexConsumer, quad.vertices(), quad.uvs(),
                    packedLight, OverlayTexture.NO_OVERLAY, color, Direction.UP, reversed
            );
        }
    }

    private record ScarfQuad(List<Vector3fc> vertices, List<Vector2fc> uvs) {

    }
}
