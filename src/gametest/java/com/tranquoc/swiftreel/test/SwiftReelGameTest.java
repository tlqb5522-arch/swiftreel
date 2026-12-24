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
}
