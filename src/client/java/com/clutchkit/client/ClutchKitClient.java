package com.clutchkit.client;

import com.clutchkit.ClutchKit;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

public class ClutchKitClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ClutchKit.id("main"));

	private static KeyMapping hintsKey;
	private static KeyMapping towerKey;
	private static KeyMapping radarKey;
	private static KeyMapping wtapKey;
	private static KeyMapping targetKey;
	private static KeyMapping comfortKey;

	@Override
	public void onInitializeClient() {
		hintsKey = register("hints", InputConstants.KEY_H);
		towerKey = register("tower", InputConstants.KEY_Y);
		radarKey = register("radar", InputConstants.KEY_U);
		wtapKey = register("wtap", InputConstants.KEY_O);
		targetKey = register("target", InputConstants.KEY_I);
		comfortKey = register("comfort", InputConstants.KEY_P);

		// Oyun acilinca rahat gorsel / FPS ayarlarini bir kere uygula.
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> Guard.run("comfort", () -> Comfort.apply(client)));

		// Dunyaya blok ipuclarini ciz.
		WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> Guard.run("hints-render", () -> Hints.render(context)));

		// Ekran panelleri (sohbetin hemen onune).
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, ClutchKit.id("hud"), Hud::render);

		// Her vurusta hedefi ve W-tap'i haber al.
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (player == Minecraft.getInstance().player) {
				Hud.onAttack(entity);
				WTap.onAttack();
			}

			return InteractionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(ClutchKitClient::onTick);
	}

	private static KeyMapping register(String name, int keyCode) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.clutchkit." + name, InputConstants.Type.KEYSYM, keyCode, CATEGORY));
	}

	private static void onTick(Minecraft client) {
		while (hintsKey.consumeClick()) {
			Settings.hints = !Settings.hints;
			say(client, "Blok ipuclari", Settings.hints);
		}

		while (towerKey.consumeClick()) {
			Settings.autoTower = !Settings.autoTower;
			say(client, "Otomatik kule", Settings.autoTower);
		}

		while (radarKey.consumeClick()) {
			Settings.radar = !Settings.radar;
			say(client, "Arka pencere", Settings.radar);
		}

		while (wtapKey.consumeClick()) {
			Settings.autoWTap = !Settings.autoWTap;
			say(client, "Otomatik W-tap", Settings.autoWTap);
		}

		while (targetKey.consumeClick()) {
			Settings.targetPanel = !Settings.targetPanel;
			say(client, "Hedef paneli", Settings.targetPanel);
		}

		while (comfortKey.consumeClick()) {
			Guard.run("comfort", () -> Comfort.apply(client));

			if (client.player != null) {
				client.player.displayClientMessage(Component.literal("Rahat gorsel ve FPS ayari uygulandi"), true);
			}
		}

		if (client.player == null || client.level == null) {
			return;
		}

		Guard.run("hints-tick", () -> Hints.tick(client));
		Guard.run("tower", () -> AutoTower.tick(client));
		Guard.run("wtap", () -> WTap.tick(client));
	}

	private static void say(Minecraft client, String label, boolean enabled) {
		if (client.player != null) {
			client.player.displayClientMessage(Component.literal(label + ": " + (enabled ? "ACIK" : "KAPALI")), true);
		}
	}
}
