package com.tranquoc.swiftreel;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;

// Cần tự giật xong thì tự quăng lại, đúng như người chơi bấm chuột phải. Chỉ quăng khi người chơi còn đứng câu ở đó:
// vẫn cầm cần trên tay, không ngồi xổm, không đi chỗ khác, không quay mặt đi, túi còn chỗ và cần chưa sắp gãy.
// Tự bấm kéo cần lên thì thôi câu, vì chỉ lần tự giật mới hẹn quăng lại.
public final class Recast {
	private static final double MOVED = 1.5;          // đi quá chừng này khối là thôi
	private static final double SAME_LOOK = 0.85;     // cos góc lệch hướng nhìn, khoảng 30 độ
	private static final int LAST_DURABILITY = 2;     // cần còn chừng này độ bền thì để người chơi sửa

	private record Wait(InteractionHand hand, Vec3 pos, Vec3 look, int due) {}

	private static final Map<UUID, Wait> WAITING = new ConcurrentHashMap<>();

	private Recast() {}

	static void init() {
		ServerTickEvents.END_SERVER_TICK.register(Recast::tick);
	}

	// Gọi lúc cần vừa tự giật.
	public static void after(ServerPlayer player, InteractionHand hand) {
		if (SwiftReelConfig.get().autoRecast) {
			WAITING.put(player.getUUID(), new Wait(hand, player.position(), player.getLookAngle(),
					player.level().getServer().getTickCount() + Math.max(1, SwiftReelConfig.get().recastDelayTicks)));
		}
	}

	private static void tick(MinecraftServer server) {
		for (Iterator<Map.Entry<UUID, Wait>> it = WAITING.entrySet().iterator(); it.hasNext();) {
			Map.Entry<UUID, Wait> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			Wait wait = entry.getValue();
			if (player == null || !stillFishing(player, wait)) {
				it.remove();
			} else if (server.getTickCount() >= wait.due()) {
				it.remove();
				player.getItemInHand(wait.hand()).use(player.level(), player, wait.hand());
				player.swing(wait.hand(), SwingAnimation.DEFAULT, true);
			}
		}
	}

	private static boolean stillFishing(ServerPlayer player, Wait wait) {
		ItemStack rod = player.getItemInHand(wait.hand());
		return SwiftReelConfig.get().autoRecast && player.isAlive() && !player.isSpectator() && player.fishing == null
				&& rod.getItem() instanceof FishingRodItem
				&& (!rod.isDamageableItem() || rod.getMaxDamage() - rod.getDamageValue() > LAST_DURABILITY)
				&& !player.isSecondaryUseActive() && !player.isUsingItem() && player.hurtTime == 0
				&& player.position().distanceToSqr(wait.pos()) < MOVED * MOVED
				&& player.getLookAngle().dot(wait.look()) > SAME_LOOK
				&& player.getInventory().getFreeSlot() >= 0;
	}
}
