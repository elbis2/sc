package com.clutchkit.client;

/** Mod ayarlari. Oyun icinde tuslarla acilip kapanir. */
public final class Settings {
	private Settings() {
	}

	/** Blok koyma ipuclari (hayalet kutu, kule noktasi, duvar tepesi). */
	public static boolean hints = true;
	/** Mini arka pencere. */
	public static boolean radar = true;
	/** Sol ustteki hedef paneli. */
	public static boolean targetPanel = true;
	/** Otomatik kule yapma (kucuk hile, varsayilan KAPALI). */
	public static boolean autoTower = false;
	/** Her vurusta otomatik W-tap (kucuk hile, varsayilan KAPALI). */
	public static boolean autoWTap = false;
}
