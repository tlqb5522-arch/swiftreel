package com.tranquoc.swiftreel.test;

import com.tranquoc.swiftreel.SwiftReel;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class SwiftReelGameTest {
	@GameTest
	public void anyMobCatchesFishFromTheFishTable(GameTestHelper helper) {
		helper.setBlock(1, 1, 1, Blocks.WATER);
		Cow fisher = helper.spawn(EntityTypes.COW, new BlockPos(2, 2, 1));
		BlockPos water = helper.absolutePos(new BlockPos(1, 1, 1));
		for (int i = 0; i < 20; i++) {
			List<ItemStack> fish = SwiftReel.catchFor(helper.getLevel(), fisher, water, new ItemStack(Items.FISHING_ROD), true);
			helper.assertTrue(!fish.isEmpty(), "A catch every time");
			helper.assertTrue(fish.stream().allMatch(s -> s.is(ItemTags.FISHES)), "Only fish: " + fish);
		}
		helper.succeed();
	}

	@GameTest
	public void companionWaitIsCapped(GameTestHelper helper) {
		Cow fisher = helper.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
		for (int i = 0; i < 20; i++) {
			int wait = SwiftReel.waitTicks(helper.getLevel(), fisher, new ItemStack(Items.FISHING_ROD));
			helper.assertTrue(wait >= 1 && wait <= 100, "Wait " + wait);
		}
		helper.succeed();
	}

	// Quăng một lần: cá cắn, tự giật, tự quăng lại nhiều lần. Đổi vật phẩm trên tay thì thôi.
	@GameTest(maxTicks = 700)
	public void rodCastsAgainUntilPutAway(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos base = helper.absolutePos(new BlockPos(0, 40, 0));
		for (BlockPos p : BlockPos.betweenClosed(base, base.offset(12, 0, 8))) {
			level.setBlockAndUpdate(p.below(), Blocks.STONE.defaultBlockState());
			boolean edge = p.getX() - base.getX() < 2 || p.getX() - base.getX() == 12 || p.getZ() == base.getZ() || p.getZ() - base.getZ() == 8;
			level.setBlockAndUpdate(p, edge ? Blocks.STONE.defaultBlockState() : Blocks.WATER.defaultBlockState());
		}
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		player.setPos(base.getX() + 1.0, base.getY() + 1.0, base.getZ() + 4.5);
		player.setYRot(-90.0F);
		player.setXRot(20.0F);
		player.setYHeadRot(-90.0F);
		var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
		ItemStack rod = new ItemStack(Items.FISHING_ROD);
		player.setItemInHand(hand, rod);
		int[] casts = {0, 0};
		var seen = new java.util.HashSet<Integer>();
		helper.onEachTick(() -> {
			if (player.fishing != null && seen.add(player.fishing.getId())) {
				casts[0]++;
			}
		});
		rod.use(level, player, hand);
		helper.runAfterDelay(400, () -> {
			helper.assertTrue(casts[0] >= 3, "Casts again by itself: " + casts[0]);
			player.setItemInHand(hand, new ItemStack(Items.STICK));
			casts[1] = casts[0];
		});
		helper.runAfterDelay(560, () -> {
			helper.assertTrue(casts[0] == casts[1] && player.fishing == null, "Stops once the rod is put away: " + casts[0]);
			level.getServer().getPlayerList().remove(player);
			helper.succeed();
		});
	}
}
