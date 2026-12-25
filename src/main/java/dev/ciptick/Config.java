package dev.ciptick;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ciptick.json");

	public boolean syncClient = true;
	public boolean normalPlayer = false;
	public boolean showMessage = true;
	public int step = 1;
	public int toggleRate = 40;
	public boolean smoothPiston = true;
	public float pistonTicks = 2f;
	public boolean shiftPitch = true;
	public int sprintTicks = 200;
	public int replayRadius = 8;
	public int replayTicks = 600;
	public int replayDelay = 10;
	public boolean hud = true;
	public int hudX = 1;
	public int hudY = 1;
	public int hudColor = 0x55FF55;
	public int hudFrozenColor = 0x55FFFF;
	public boolean dithering = true;
	public int ditherDistance = 4;
	public int ditherPixelSize = 1;
	public int ditherVisibility = 50;

	public static Config INSTANCE = load();

	private static Config load() {
		try {
			if (Files.exists(FILE)) {
				Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
				if (c != null) {
					c.step = Math.clamp(c.step, 1, 20);
					c.toggleRate = Math.clamp(c.toggleRate, 1, 200);
					c.ditherDistance = Math.clamp(c.ditherDistance, 1, 32);
					c.ditherPixelSize = Math.clamp(c.ditherPixelSize, 1, 8);
					c.ditherVisibility = Math.clamp(c.ditherVisibility, 0, 100);
					c.sprintTicks = Math.clamp(c.sprintTicks, 20, 6000);
					c.replayRadius = Math.clamp(c.replayRadius, 4, 16);
					c.replayTicks = Math.clamp(c.replayTicks, 100, 2000);
					c.replayDelay = Math.clamp(c.replayDelay, 1, 40);
					c.hudX = Math.clamp(c.hudX, 0, 100);
					c.hudY = Math.clamp(c.hudY, 0, 100);
					c.pistonTicks = Math.clamp(c.pistonTicks, 2f, 3f);
					return c;
				}
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[Ciptick] config rusak, pakai default: " + e);
		}
		return new Config();
	}

	public static void save() {
		try {
			Files.writeString(FILE, new Gson().toJson(INSTANCE));
		} catch (IOException e) {
			System.err.println("[Ciptick] gagal simpan config: " + e);
		}
	}
}
