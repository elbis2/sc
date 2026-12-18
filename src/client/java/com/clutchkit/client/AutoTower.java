package com.clutchkit.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Otomatik kule: elinde blok varken ziplarsan, ziplamanin yukselme aninda
 * ayagin altina (veya duvara yaslanarak) blogu kendisi koyar.
 * Sadece YUKARI zipliyorken calisir; kenardan yurumekle kopru yapmaz.
 */
public final class AutoTower {
	private static int cooldown = 0;

	private AutoTower() {
	}

	static void tick(Minecraft mc) {
		if (cooldown > 0) {
			cooldown--;
		}

		if (!Settings.autoTower || cooldown > 0) {
			return;
		}

		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		MultiPlayerGameMode gameMode = mc.gameMode;

		if (player == null || level == null || gameMode == null || mc.screen != null) {
			return;
		}

		if (player.onGround() || player.isSpectator() || player.getDeltaMovement().y <= 0.0) {
			return;
		}

		if (!(player.getMainHandItem().getItem() instanceof BlockItem)) {
			return;
		}

		BlockPos spot = BlockPos.containing(player.getX(), player.getBoundingBox().minY, player.getZ()).below();

		if (!BlockUtil.replaceable(level, spot)) {
			return;
		}

		BlockHitResult hit = BlockUtil.supportClick(level, spot);

		if (hit == null) {
			return;
		}

		InteractionResult result = gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);

		if (result.consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
			cooldown = 2;
		}
	}
}
