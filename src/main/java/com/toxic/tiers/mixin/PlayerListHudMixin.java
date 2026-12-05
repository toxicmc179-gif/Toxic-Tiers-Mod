package com.toxic.tiers.mixin;

import com.toxic.tiers.ToxicTiersClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class PlayerListHudMixin {
	@Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true, require = 0)
	private void toxictiers$tab(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
		String s = cir.getReturnValue().getString().trim();
		String name = s.substring(s.lastIndexOf(' ') + 1);
		if (!name.matches("[A-Za-z0-9_]{3,16}")) return;
		Text tag = ToxicTiersClient.tag(name);
		if (tag != null) cir.setReturnValue(Text.empty().append(cir.getReturnValue()).append(tag));
	}
}
