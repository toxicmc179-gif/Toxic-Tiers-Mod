package com.toxic.tiers;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class ConfigScreen extends Screen {
	static final List<String> MODES = List.of("auto", "sword", "crystal", "axe", "uhc", "pot", "smp", "nethpot", "mace");
	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Text.literal("Toxic Tiers"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 100;
		int y = this.height / 2 - 30;
		ButtonWidget toggle = ButtonWidget.builder(Text.literal("Tiers: " + (ToxicTiersClient.on ? "ON" : "OFF")), b -> {
			ToxicTiersClient.on = !ToxicTiersClient.on;
			ToxicTiersClient.save();
			b.setMessage(Text.literal("Tiers: " + (ToxicTiersClient.on ? "ON" : "OFF")));
		}).dimensions(x, y, 200, 20).build();
		ButtonWidget mode = ButtonWidget.builder(Text.literal("Gamemode: " + ToxicTiersClient.mode), b -> {
			int i = (MODES.indexOf(ToxicTiersClient.mode) + 1) % MODES.size();
			ToxicTiersClient.mode = MODES.get(i);
			ToxicTiersClient.save();
			b.setMessage(Text.literal("Gamemode: " + ToxicTiersClient.mode));
		}).dimensions(x, y + 26, 200, 20).build();
		ButtonWidget done = ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(x, y + 62, 200, 20).build();
		addDrawableChild(toggle);
		addDrawableChild(mode);
		addDrawableChild(done);
	}

	@Override
	public void close() {
		if (this.client != null) this.client.setScreen(parent);
	}
}
