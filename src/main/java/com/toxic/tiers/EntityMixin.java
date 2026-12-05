package com.toxic.tiers.mixin;

import com.toxic.tiers.ToxicTiersClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
	private void toxictiers$addTier(CallbackInfoReturnable<Text> cir) {
		if ((Object) this instanceof PlayerEntity player) {
			Text tag = ToxicTiersClient.tag(player.getName().getString());
			if (tag != null) cir.setReturnValue(Text.empty().append(cir.getReturnValue()).append(tag));
		}
	}
}
