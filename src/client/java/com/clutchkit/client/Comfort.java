package com.clutchkit.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/**
 * Goz yormayan ve FPS'e yardimci ayarlar.
 * Kamera sallanmasi, hasar egilmesi, FOV oynamalari kapatilir; golgeler kapatilir;
 * V-Sync kapatilir, FPS limiti kaldirilir.
 */
public final class Comfort {
	private Comfort() {
	}

	static void apply(Minecraft mc) {
		Options options = mc.options;

		options.bobView().set(false);
		options.screenEffectScale().set(0.0);
		options.fovEffectScale().set(0.0);
		options.damageTiltStrength().set(0.0);
		options.darknessEffectScale().set(0.0);
		options.entityShadows().set(false);
		options.biomeBlendRadius().set(1);
		options.framerateLimit().set(260);
		options.enableVsync().set(false);
	}
}
