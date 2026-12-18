package com.clutchkit.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Otomatik W-tap: her vurustan sonra kosuyu 1 tik keser, sonraki tikte
 * (W basiliysa) tekrar baslatir. Boylece bir sonraki vurus yine kosarak vurulmus sayilir.
 */
public final class WTap {
	private static int stage = 0;

	private WTap() {
	}

	static void onAttack() {
		if (Settings.autoWTap) {
			stage = 1;
		}
	}

	static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;

		if (player == null) {
			stage = 0;
			return;
		}

		if (stage == 1) {
			if (player.isSprinting()) {
				player.setSprinting(false);
			}

			stage = 2;
		} else if (stage == 2) {
			if (Settings.autoWTap && mc.options.keyUp.isDown()) {
				player.setSprinting(true);
			}

			stage = 0;
		}
	}
}
