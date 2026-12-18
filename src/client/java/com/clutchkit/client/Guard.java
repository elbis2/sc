package com.clutchkit.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.clutchkit.ClutchKit;

/**
 * Bir ozellik hata verirse oyunu cokertmek yerine hatayi kaydeder.
 * Ayni ozellik 5 kez hata verirse o oyun oturumu icin kendini kapatir.
 */
public final class Guard {
	private static final Map<String, Integer> ERRORS = new HashMap<>();
	private static final Set<String> DISABLED = new HashSet<>();

	private Guard() {
	}

	public static void run(String name, Runnable action) {
		if (DISABLED.contains(name)) {
			return;
		}

		try {
			action.run();
		} catch (Throwable t) {
			int count = ERRORS.merge(name, 1, Integer::sum);
			ClutchKit.LOGGER.error("ClutchKit ozelligi hata verdi: " + name + " (" + count + ")", t);

			if (count >= 5) {
				DISABLED.add(name);
				ClutchKit.LOGGER.error("ClutchKit ozelligi bu oturum icin kapatildi: " + name);
			}
		}
	}
}
