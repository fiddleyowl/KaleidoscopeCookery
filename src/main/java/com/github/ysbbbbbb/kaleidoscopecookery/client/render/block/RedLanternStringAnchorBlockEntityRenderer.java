package com.github.ysbbbbbb.kaleidoscopecookery.client.render.block;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.RedLanternStringAnchorBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.client.model.RedLanternModel;
import com.github.ysbbbbbb.kaleidoscopecookery.util.LanternStringCurve;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class RedLanternStringAnchorBlockEntityRenderer implements BlockEntityRenderer<RedLanternStringAnchorBlockEntity, RedLanternStringAnchorBlockEntityRenderer.State> {
    private static final Identifier LANTERN_TEXTURE = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "textures/entity/red_lantern.png");

    private static final float ROPE_HALF_WIDTH = 0.05F;
    private static final float LANTERN_SCALE = 1F;

    private final RedLanternModel lanternModel;

    public RedLanternStringAnchorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.lanternModel = new RedLanternModel(context.bakeLayer(RedLanternModel.LAYER_LOCATION));
    }

    @Override
    public AABB getRenderBoundingBox(RedLanternStringAnchorBlockEntity blockEntity) {
        return blockEntity.getRenderBoundingBox();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RedLanternStringAnchorBlockEntity anchor, State state, float partialTick,
                                   Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(anchor, state, partialTick, cameraPosition, breakProgress);
        Level level = anchor.getLevel();
        if (level == null || anchor.getOutgoing().isEmpty()) {
            return;
        }

        state.offset = anchor.getAttachOffset();
        Vec3 startWorld = anchor.getWorldAttachPoint();
        state.time = level.getGameTime() + partialTick;
        state.rainLevel = level.getRainLevel(partialTick);
        state.thunderLevel = level.getThunderLevel(partialTick);

        for (RedLanternStringAnchorBlockEntity.OutgoingConnection conn : anchor.getOutgoing()) {
            LanternStringCurve curve = conn.getOrComputeCurve(level, startWorld);
            Vec3[] points = curve.getPoints();
            int[] lights = new int[points.length];
            for (int i = 0; i < points.length; i++) {
                lights[i] = LevelRenderer.getLightCoords(level, BlockPos.containing(startWorld.add(points[i])));
            }
            state.connections.add(new Connection(curve, lights));
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(state.offset.x, state.offset.y, state.offset.z);

        for (Connection conn : state.connections) {
            collector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, consumer) ->
                    renderLeashRope(conn.curve.getPoints(), conn.lights, pose.pose(), consumer));
            this.renderLanterns(conn.curve.getLanternPositions(), state.time, state.rainLevel, state.thunderLevel, poseStack, collector);
        }

        poseStack.popPose();
    }

    /**
     * 用原版拴绳 RenderTypes.leash()（TRIANGLE_STRIP）绘制交叉双面悬链绳索。
     * 每条带首尾加退化顶点，保证多条连接共用同一个 buffer 时绝不互相拉丝。
     */
    private static void renderLeashRope(Vec3[] points, int[] lights, Matrix4f matrix, VertexConsumer consumer) {
        if (points.length < 2) {
            return;
        }
        float[] sideXs = new float[points.length];
        float[] sideZs = new float[points.length];

        for (int i = 0; i < points.length; i++) {
            Vec3 pPrev = points[Math.max(0, i - 1)];
            Vec3 pNext = points[Math.min(points.length - 1, i + 1)];
            float dx = (float) (pNext.x - pPrev.x);
            float dz = (float) (pNext.z - pPrev.z);
            float sq = dx * dx + dz * dz;
            if (sq > 1.0E-6F) {
                float invHoriz = Mth.invSqrt(sq);
                sideXs[i] = dz * invHoriz * ROPE_HALF_WIDTH;
                sideZs[i] = -dx * invHoriz * ROPE_HALF_WIDTH;
            } else {
                sideXs[i] = ROPE_HALF_WIDTH;
                sideZs[i] = 0.0F;
            }
        }

        // 条带 1：水平展宽
        emitLeashStrip(consumer, matrix, points, lights, sideXs, null, sideZs);
        // 条带 2：竖直展宽（与条带 1 交叉成十字截面）
        emitLeashStrip(consumer, matrix, points, lights, null, ROPE_HALF_WIDTH, null);
    }

    private static void emitLeashStrip(
            VertexConsumer consumer, Matrix4f matrix,
            Vec3[] points, int[] lights,
            @Nullable float[] oxArr,
            @Nullable Float fixedOy,
            @Nullable float[] ozArr
    ) {
        for (int i = 0; i < points.length; i++) {
            float px = (float) points[i].x;
            float py = (float) points[i].y;
            float pz = (float) points[i].z;
            float ox = oxArr != null ? oxArr[i] : 0.0F;
            float oy = fixedOy != null ? fixedOy : 0.0F;
            float oz = ozArr != null ? ozArr[i] : 0.0F;

            // 原版拴绳风格：黄褐色交错条纹
            float shade = (i & 1) == 0 ? 1.0F : 0.72F;
            float r = 0.62F * shade;
            float g = 0.48F * shade;
            float b = 0.28F * shade;
            int light = lights[i];

            if (i == 0) {
                // 开头退化顶点，断开与上一条 strip 的连接
                consumer.addVertex(matrix, px - ox, py - oy, pz - oz).setColor(r, g, b, 1.0F).setLight(light);
            }
            consumer.addVertex(matrix, px - ox, py - oy, pz - oz).setColor(r, g, b, 1.0F).setLight(light);
            consumer.addVertex(matrix, px + ox, py + oy, pz + oz).setColor(r, g, b, 1.0F).setLight(light);
            if (i == points.length - 1) {
                // 结尾退化顶点，断开与下一条 strip 的连接
                consumer.addVertex(matrix, px + ox, py + oy, pz + oz).setColor(r, g, b, 1.0F).setLight(light);
            }
        }
    }

    private void renderLanterns(List<Vec3> positions, float time, float rainLevel, float thunderLevel,
                                PoseStack poseStack, SubmitNodeCollector collector) {
        if (positions.isEmpty()) {
            return;
        }

        float swayZAmplitude = 2.5F + rainLevel * 5.0F + thunderLevel * 7.5F;
        float gustAmplitude = rainLevel * 1.5F + thunderLevel * 3.0F;
        float swayXAmplitude = 0.8F + rainLevel * 2.2F + thunderLevel * 3.5F;

        for (int i = 0; i < positions.size(); i++) {
            Vec3 pos = positions.get(i);
            float swayZ = Mth.sin(time * 0.06F + i * 1.3F) * swayZAmplitude
                          + Mth.sin(time * 0.13F + i * 2.1F) * gustAmplitude;
            float swayX = Mth.cos(time * 0.05F + i * 1.7F) * swayXAmplitude;

            poseStack.pushPose();
            poseStack.translate(pos.x, pos.y, pos.z);
            poseStack.mulPose(Axis.ZP.rotationDegrees(swayZ));
            poseStack.mulPose(Axis.XP.rotationDegrees(swayX));
            poseStack.scale(LANTERN_SCALE, LANTERN_SCALE, LANTERN_SCALE);
            // Java 实体模型 Y 轴向下，需要旋转 180 度翻正
            // 并将挂环顶部对齐到绳索点
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.translate(0.0, -8.5 / 16.0, 0.0);

            collector.submitModel(this.lanternModel, Unit.INSTANCE, poseStack, LANTERN_TEXTURE,
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0, null);
            poseStack.popPose();
        }
    }

    private record Connection(LanternStringCurve curve, int[] lights) {
    }

    public static final class State extends BlockEntityRenderState {
        private final List<Connection> connections = new ArrayList<>();
        private Vec3 offset = Vec3.ZERO;
        private float time;
        private float rainLevel;
        private float thunderLevel;
    }
}
