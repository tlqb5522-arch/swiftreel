package com.tranquoc.swiftreel.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FishingHook.class)
public interface FishingHookAccessor {
	@Accessor("openWater")
	void swiftreel$setOpenWater(boolean openWater);

	@Invoker("calculateOpenWater")
	boolean swiftreel$calculateOpenWater(BlockPos pos);
}
