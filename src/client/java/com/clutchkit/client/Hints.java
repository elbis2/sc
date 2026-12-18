package com.clutchkit.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;

/**
 * Blok koyma ipuclari:
 * - YESIL kutu: elindeki blok tam burasi koyulacak (kirmizi: kendi icine koyamazsin)
 * - SARI kutu: havadayken ayaginin altina koyulacak kule / kurtarma noktasi
 * - CAM GOBEGI ince zemin: baktigin duvarin tepesinde duracagin yer
 */
public final class Hints {
	private static final int GREEN = ARGB.colorFromFloat(0.35f, 0.1f, 1.0f, 0.2f);
	private static final int RED = ARGB.colorFromFloat(0.35f, 1.0f, 0.15f, 0.15f);
	private static final int YELLOW = ARGB.colorFromFloat(0.40f, 1.0f, 0.85f, 0.1f);
	private static final int CYAN = ARGB.colorFromFloat(0.55f, 0.1f, 0.9f, 1.0f);

	/** Duvarin tepesinde duracagin blok konumu (yoksa null). */
	static BlockPos wallTop = null;
	/** Duvarin tepesine cikmak icin gereken blok sayisi. */
	static int wallRise = 0;

	private record Hint(AABB box, int color) {
	}

	private Hints() {
	}

	/** Her oyun tikinde duvar tepesini hesaplar. */
	static void tick(Minecraft mc) {
		wallTop = null;
		wallRise = 0;

		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;

		if (!Settings.hints || player == null || level == null) {
			return;
		}

		BlockPos feet = player.blockPosition();
		Direction facing = player.getDirection();
		BlockPos wallFoot = feet.relative(facing);

		// Onumuzde duvar yoksa isimiz yok.
		if (!BlockUtil.solid(level, wallFoot) && !BlockUtil.solid(level, wallFoot.above())) {
			return;
		}

		for (int dy = 0; dy <= 24; dy++) {
			BlockPos stand = wallFoot.above(dy);

			if (BlockUtil.solid(level, stand.below()) && !BlockUtil.solid(level, stand) && !BlockUtil.solid(level, stand.above())) {
				int rise = stand.getY() - feet.getY();

				if (rise >= 1) {
					wallTop = stand;
					wallRise = rise;
				}

				return;
			}
		}
	}

	/** Dunyaya kutulari cizer. */
	static void render(WorldRenderContext context) {
		if (!Settings.hints) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;

		if (player == null || level == null || mc.options.hideGui) {
			return;
		}

		List<Hint> hints = new ArrayList<>();
		boolean holdingBlock = player.getMainHandItem().getItem() instanceof BlockItem;

		if (holdingBlock) {
			// 1) Bakilan yuzeye koyulacak blogun tam yeri.
			if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
				BlockPos target = hit.getBlockPos().relative(hit.getDirection());

				if (BlockUtil.replaceable(level, target)) {
					boolean insideSelf = player.getBoundingBox().intersects(new AABB(target));
					hints.add(new Hint(new AABB(target).inflate(0.003), insideSelf ? RED : GREEN));
				}
			}

			// 2) Havadayken ayagin altina koyulacak nokta (kule / kurtarma).
			if (!player.onGround()) {
				BlockPos spot = BlockPos.containing(player.getX(), player.getBoundingBox().minY, player.getZ()).below();

				if (BlockUtil.replaceable(level, spot) && BlockUtil.supportClick(level, spot) != null) {
					hints.add(new Hint(new AABB(spot).inflate(0.003), YELLOW));
				}
			}
		}

		// 3) Duvarin tepesi.
		BlockPos top = wallTop;

		if (top != null) {
			hints.add(new Hint(new AABB(top.getX(), top.getY() + 0.003, top.getZ(), top.getX() + 1.0, top.getY() + 0.07, top.getZ() + 1.0), CYAN));
		}

		if (hints.isEmpty()) {
			return;
		}

		Vec3 camera = context.worldState().cameraRenderState.pos;
		PoseStack matrices = context.matrices();

		matrices.pushPose();
		matrices.translate(-camera.x, -camera.y, -camera.z);

		VertexConsumer consumer = context.consumers().getBuffer(RenderTypes.debugFilledBox());

		for (Hint hint : hints) {
			drawFilledBox(matrices, consumer, hint.box(), hint.color());
		}

		matrices.popPose();
	}

	// Fabric API'nin kendi test kodundaki kutu cizimi.
	private static void drawFilledBox(PoseStack matrices, VertexConsumer vertexConsumers, AABB box, int color) {
		Matrix4f matrix4f = matrices.last().pose();

		// Front
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		// Back
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		// Left
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		// Right
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		// Top
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		// Bottom
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
	}
}
