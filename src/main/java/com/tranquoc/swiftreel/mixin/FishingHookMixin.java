package com.tranquoc.swiftreel.mixin;

import com.tranquoc.swiftreel.Recast;
import com.tranquoc.swiftreel.SwiftReelConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Rút ngắn hai đoạn chờ của game (chờ cá tới, cá bơi tới phao); cá cắn rồi thì sau reelDelayTicks tự giật cần đúng như
// người chơi bấm chuột phải (FishingRodItem.use: retrieve + mòn cần + tiếng), nên mọi thứ còn lại vẫn là của game.
@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
	@Shadow private int nibble;
	@Shadow private int timeUntilLured;
	@Shadow private int timeUntilHooked;

	@Unique private int swiftreel$reelIn = -1;

	private boolean swiftreel$active(Player owner) {
		SwiftReelConfig config = SwiftReelConfig.get();
		return owner instanceof ServerPlayer && config.enabled && (config.inCreative || !owner.isCreative());
	}

	@Inject(method = "catchingFish", at = @At("HEAD"))
	private void swiftreel$shortenWait(BlockPos pos, CallbackInfo ci) {
		if (!swiftreel$active(((FishingHook) (Object) this).getPlayerOwner())) {
			return;
		}
		SwiftReelConfig config = SwiftReelConfig.get();
		if (nibble <= 0 && timeUntilHooked <= 0 && timeUntilLured > Math.max(1, config.maxLureTicks)) {
			timeUntilLured = Math.max(1, config.maxLureTicks);
		}
		if (timeUntilHooked > Math.max(1, config.maxApproachTicks)) {
			timeUntilHooked = Math.max(1, config.maxApproachTicks);
		}
	}

	@Inject(method = "catchingFish", at = @At("TAIL"))
	private void swiftreel$onBite(BlockPos pos, CallbackInfo ci) {
		if (nibble > 0 && swiftreel$reelIn < 0 && SwiftReelConfig.get().autoReel
				&& swiftreel$active(((FishingHook) (Object) this).getPlayerOwner())) {
			swiftreel$reelIn = Math.max(0, SwiftReelConfig.get().reelDelayTicks);
		}
	}

	// Giật cần ở cuối tick của phao (không giữa lúc game đang xử lý phao).
	@Inject(method = "tick", at = @At("TAIL"))
	private void swiftreel$reel(CallbackInfo ci) {
		FishingHook hook = (FishingHook) (Object) this;
		if (swiftreel$reelIn < 0 || hook.level().isClientSide() || hook.isRemoved()) {
			return;
		}
		if (swiftreel$reelIn-- > 0) {
			return;
		}
		swiftreel$reelIn = -1;
		Player owner = hook.getPlayerOwner();
		if (owner == null || owner.fishing != hook || nibble <= 0) {
			return;
		}
		InteractionHand hand = owner.getMainHandItem().getItem() instanceof FishingRodItem ? InteractionHand.MAIN_HAND
				: owner.getOffhandItem().getItem() instanceof FishingRodItem ? InteractionHand.OFF_HAND : null;
		if (hand == null) {
			return;
		}
		ItemStack rod = owner.getItemInHand(hand);
		int damage = hook.retrieve(rod);
		rod.hurtAndBreak(damage, owner, hand.asEquipmentSlot());
		owner.level().playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE,
				SoundSource.NEUTRAL, 1.0F, 0.4F / (owner.level().getRandom().nextFloat() * 0.4F + 0.8F));
		rod.causeUseVibration(owner, GameEvent.ITEM_INTERACT_FINISH);
		owner.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
		if (owner instanceof ServerPlayer player) {
			Recast.after(player, hand); // hẹn quăng lại
		}
	}
}
