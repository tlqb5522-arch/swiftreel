package com.tranquoc.swiftreel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

// config/swiftreel.json — sửa xong vào lại thế giới (hoặc khởi động lại server) là có tác dụng.
public class SwiftReelConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static SwiftReelConfig instance = new SwiftReelConfig();

	// Tắt thì câu cá như game gốc (API cho com vẫn dùng được).
	public boolean enabled = true;
	// Thời gian chờ cá tới tối đa, tính bằng tick (20 tick = 1 giây). Game gốc 5–30 giây, Lure rút ngắn; 0 = cá tới ngay.
	public int maxLureTicks = 0;
	// Thời gian cá bơi tới phao tối đa (vệt bọt nước trên mặt nước). Game gốc 1–4 giây.
	public int maxApproachTicks = 20;
	// Cá cắn câu thì tự giật cần (không cần bấm chuột phải).
	public boolean autoReel = true;
	// Giật cần sau khi cá cắn chừng này tick, để thấy phao chìm. Cá nhả mồi sau 1–2 giây nên đừng để quá 15.
	public int reelDelayTicks = 6;
	// Tự giật xong thì tự quăng lại. Đổi vật phẩm trên tay, ngồi xổm, quay đi hoặc đi chỗ khác là thôi.
	public boolean autoRecast = true;
	// Giật xong chừng này tick thì quăng lại, để cá kịp bay về tay.
	public int recastDelayTicks = 20;
	// Chế độ Sáng tạo cũng câu nhanh.
	public boolean inCreative = true;
	// API cho mod khác (bạn đồng hành Soulfellow): thời gian chờ cá cắn tối đa của com, tính bằng tick.
	public int companionMaxWaitTicks = 100;

	public static SwiftReelConfig get() {
		return instance;
	}

	public static void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("swiftreel.json");
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				SwiftReelConfig read = GSON.fromJson(reader, SwiftReelConfig.class);
				if (read != null) {
					instance = read;
				}
			} catch (IOException | RuntimeException e) {
				SwiftReel.LOGGER.warn("Could not read {}, using defaults", file, e);
			}
		}
		try (Writer writer = Files.newBufferedWriter(file)) {
			GSON.toJson(instance, writer); // ghi lại để có đủ mục mới
		} catch (IOException e) {
			SwiftReel.LOGGER.warn("Could not write {}", file, e);
		}
	}
}
