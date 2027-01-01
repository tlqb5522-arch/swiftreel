package com.tranquoc.swiftreel;

import com.tranquoc.swiftreel.mixin.FishingHookAccessor;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Swift Reel: câu cá nhanh. Phao xuống nước là cá tới ngay, cá cắn thì tự giật cần rồi quăng lại. Phần thưởng vẫn do game tính
// (bảng loot câu cá có cá của mod khác, kho báu chỉ ở nước lộ thiên, Luck of the Sea, thống kê, thành tựu, mòn cần
// theo Unbreaking, Mending...). Chạy trên server (máy chơi không bắt buộc cài).
// API cho mod khác (bạn đồng hành không phải người chơi nên không thả phao thật được): catchFor, waitTicks.
public class SwiftReel implements ModInitializer {
	public static final String MOD_ID = "swiftreel";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		SwiftReelConfig.load();
		ServerLifecycleEvents.SERVER_STARTING.register(server -> SwiftReelConfig.load()); // vào lại thế giới là đọc lại cấu hình
		Recast.init();
	}

	// Mẻ cá của một sinh vật bất kỳ câu ở ô nước water bằng cần rod, theo đúng bảng loot câu cá của game
	// (mod khác thêm cá vào bảng thì có). fishOnly: chỉ bảng cá (gameplay/fishing/fish), không có rác và kho báu.
	// Không làm mòn cần: bên gọi tự trừ độ bền.
	public static List<ItemStack> catchFor(ServerLevel level, Entity fisher, BlockPos water, ItemStack rod, boolean fishOnly) {
		int luck = EnchantmentHelper.getFishingLuckBonus(level, rod, fisher);
		int lure = (int) (EnchantmentHelper.getFishingTimeReduction(level, rod, fisher) * 20.0F);
		// Phao tạm, không đưa vào thế giới: chỉ để bảng loot đọc (điều kiện "nước lộ thiên" của kho báu).
		FishingHook hook = new FishingHook(EntityTypes.FISHING_BOBBER, level, luck, lure);
		hook.setPos(water.getX() + 0.5, water.getY() + 0.9, water.getZ() + 0.5);
		FishingHookAccessor access = (FishingHookAccessor) hook;
		access.swiftreel$setOpenWater(access.swiftreel$calculateOpenWater(water));
		float fisherLuck = fisher instanceof LivingEntity living && living.getAttributes().hasAttribute(Attributes.LUCK)
				? (float) living.getAttributeValue(Attributes.LUCK) : 0.0F;
		LootParams params = new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, hook.position())
				.withParameter(LootContextParams.TOOL, rod)
				.withParameter(LootContextParams.THIS_ENTITY, hook)
				.withLuck(luck + fisherLuck)
				.create(LootContextParamSets.FISHING);
		LootTable table = level.getServer().reloadableRegistries()
				.getLootTable(fishOnly ? BuiltInLootTables.FISHING_FISH : BuiltInLootTables.FISHING);
		return table.getRandomItems(params);
	}

	// Thời gian chờ cá cắn (tick) cho bên gọi catchFor: như game gốc (5–30 giây, Lure rút ngắn) rồi cắt theo
	// companionMaxWaitTicks, cộng lúc cá bơi tới.
	public static int waitTicks(ServerLevel level, Entity fisher, ItemStack rod) {
		int lure = (int) (EnchantmentHelper.getFishingTimeReduction(level, rod, fisher) * 20.0F);
		int lured = Math.max(0, 100 + level.getRandom().nextInt(501) - lure);
		int approach = 20 + level.getRandom().nextInt(61);
		return Math.max(1, Math.min(lured + approach, SwiftReelConfig.get().companionMaxWaitTicks));
	}
}
