package com.clutchkit.client;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Ekrandaki kucuk paneller: mini arka pencere, hedef paneli, duvar bilgisi. */
public final class Hud {
	/** Arka pencerenin boyutu (piksel). Daha kucuk istersen buradan azalt. */
	private static final int REAR_W = 48;
	private static final int REAR_H = 18;
	/** Arka pencerenin gorebildigi mesafe (blok). */
	private static final double REAR_RANGE = 16.0;

	private static LivingEntity lastTarget = null;
	private static long lastTargetTime = 0L;

	private Hud() {
	}

	static void onAttack(Entity entity) {
		if (entity instanceof LivingEntity living) {
			lastTarget = living;
			lastTargetTime = System.currentTimeMillis();
		}
	}

	static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;

		if (player == null || mc.level == null || mc.options.hideGui) {
			return;
		}

		if (Settings.radar) {
			Guard.run("rear", () -> drawRear(graphics, mc, player));
		}

		if (Settings.targetPanel) {
			Guard.run("target", () -> drawTarget(graphics, mc, player));
		}

		if (Settings.hints) {
			Guard.run("wallinfo", () -> drawWallInfo(graphics, mc));
		}
	}

	/** Mini arka pencere: arkandaki oyunculari (kirmizi) ve canavarlari (turuncu) gosterir. */
	private static void drawRear(GuiGraphics graphics, Minecraft mc, LocalPlayer player) {
		int screenW = mc.getWindow().getGuiScaledWidth();
		int x0 = (screenW - REAR_W) / 2;
		int y0 = 3;

		double yaw = Math.toRadians(player.getYRot());
		double forwardX = -Math.sin(yaw);
		double forwardZ = Math.cos(yaw);
		double rightX = -Math.cos(yaw);
		double rightZ = -Math.sin(yaw);

		graphics.fill(x0, y0, x0 + REAR_W, y0 + REAR_H, 0x90000000);

		boolean danger = false;
		List<LivingEntity> nearby = mc.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(REAR_RANGE));

		for (LivingEntity entity : nearby) {
			if (entity == player || entity.isSpectator()) {
				continue;
			}

			boolean isPlayer = entity instanceof Player;

			if (!isPlayer && !(entity instanceof Enemy)) {
				continue;
			}

			double dx = entity.getX() - player.getX();
			double dz = entity.getZ() - player.getZ();
			double forward = dx * forwardX + dz * forwardZ;
			double side = dx * rightX + dz * rightZ;

			// Onumuzdekileri gosterme, sadece arka ve yanlar.
			if (forward > 1.0) {
				continue;
			}

			double back = Math.min(-forward, REAR_RANGE);
			int px = x0 + REAR_W / 2 + (int) Math.round(Math.max(-1.0, Math.min(1.0, side / 12.0)) * (REAR_W / 2 - 3));
			int py = y0 + REAR_H - 4 - (int) Math.round(back / REAR_RANGE * (REAR_H - 7));

			graphics.fill(px - 1, py - 1, px + 2, py + 2, isPlayer ? 0xFFFF3030 : 0xFFFFA030);

			if (isPlayer && Math.hypot(dx, dz) < 6.0) {
				danger = true;
			}
		}

		// Kendin: alt ortadaki beyaz nokta.
		graphics.fill(x0 + REAR_W / 2 - 1, y0 + REAR_H - 3, x0 + REAR_W / 2 + 1, y0 + REAR_H - 1, 0xFFFFFFFF);

		int border = danger ? 0xFFFF2020 : 0x80FFFFFF;
		graphics.fill(x0, y0, x0 + REAR_W, y0 + 1, border);
		graphics.fill(x0, y0 + REAR_H - 1, x0 + REAR_W, y0 + REAR_H, border);
		graphics.fill(x0, y0, x0 + 1, y0 + REAR_H, border);
		graphics.fill(x0 + REAR_W - 1, y0, x0 + REAR_W, y0 + REAR_H, border);
	}

	/** Sol ustte kucuk panel: baktigin veya son vurdugun varligin ismi, cani, zirhi. */
	private static void drawTarget(GuiGraphics graphics, Minecraft mc, LocalPlayer player) {
		LivingEntity target = null;

		if (mc.hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living && living != player) {
			target = living;
		} else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastTargetTime < 5000L) {
			target = lastTarget;
		}

		if (target == null) {
			return;
		}

		String name = target.getName().getString();

		if (name.length() > 16) {
			name = name.substring(0, 16);
		}

		float health = target.getHealth();
		float maxHealth = Math.max(1.0f, target.getMaxHealth());
		float absorption = target.getAbsorptionAmount();
		int armor = target.getArmorValue();

		int x = 4;
		int y = 4;
		int w = 92;
		int h = 31;

		graphics.fill(x, y, x + w, y + h, 0x70000000);
		graphics.drawString(mc.font, name, x + 3, y + 3, 0xFFFFFFFF, false);

		float ratio = Math.max(0.0f, Math.min(1.0f, health / maxHealth));
		int red = (int) (255 * (1.0f - ratio));
		int green = (int) (60 + 195 * ratio);
		int barColor = 0xFF000000 | (red << 16) | (green << 8) | 0x30;
		int barWidth = w - 6;

		graphics.fill(x + 3, y + 14, x + 3 + barWidth, y + 18, 0xFF303030);
		graphics.fill(x + 3, y + 14, x + 3 + (int) (barWidth * ratio), y + 18, barColor);

		String info = String.format(Locale.ROOT, "Can %.1f/%.0f", health + absorption, maxHealth) + "  Zirh " + armor;
		graphics.drawString(mc.font, info, x + 3, y + 21, 0xFFCCCCCC, false);
	}

	/** Duvara yaklasinca "Duvar: N blok" yazar. */
	private static void drawWallInfo(GuiGraphics graphics, Minecraft mc) {
		if (Hints.wallRise <= 0) {
			return;
		}

		String text = "Duvar: " + Hints.wallRise + " blok";
		int screenW = mc.getWindow().getGuiScaledWidth();
		int screenH = mc.getWindow().getGuiScaledHeight();
		int x = (screenW - mc.font.width(text)) / 2;
		int y = screenH / 2 + 14;

		graphics.drawString(mc.font, text, x, y, 0xFF55EEFF, true);
	}
}
