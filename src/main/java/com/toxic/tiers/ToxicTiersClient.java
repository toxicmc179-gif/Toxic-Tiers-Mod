package com.toxic.tiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ToxicTiersClient implements ClientModInitializer {
	static final String API = "https://toxic-tiers.toxicmc179.workers.dev";
	static final long TTL = 5 * 60_000L;
	static final List<String> ORDER = List.of("HT1", "LT1", "HT2", "LT2", "HT3", "LT3", "HT4", "LT4", "HT5", "LT5");
	static final HttpClient HTTP = HttpClient.newHttpClient();
	record Entry(Map<String, String> tiers, long at) {}
	static final Map<String, Entry> CACHE = new ConcurrentHashMap<>();
	static final Set<String> PENDING = ConcurrentHashMap.newKeySet();
	static volatile String mode = "auto";
	static volatile boolean on = true;

	@Override
	public void onInitializeClient() {
		load();
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
			dispatcher.register(ClientCommandManager.literal("tiermode")
				.then(ClientCommandManager.argument("mode", StringArgumentType.word()).executes(ctx -> {
					mode = StringArgumentType.getString(ctx, "mode").toLowerCase();
					on = true;
					save();
					ctx.getSource().sendFeedback(Text.literal("Toxic Tiers: showing " + mode));
					return 1;
				})));
			dispatcher.register(ClientCommandManager.literal("tieroff").executes(ctx -> {
				on = !on;
				save();
				ctx.getSource().sendFeedback(Text.literal("Toxic Tiers: " + (on ? "ON" : "OFF")));
				return 1;
			}));
		});
	}

	static String icon(String m) {
		return switch (m) {
			case "sword" -> "\u2694"; case "crystal" -> "\u25C6"; case "axe" -> "\u26CF";
			case "uhc" -> "\u2764"; case "pot" -> "\u2697"; case "smp" -> "\u2618";
			case "nethpot" -> "\u2668"; case "mace" -> "\u2692"; default -> "\u2726";
		};
	}

	static Formatting iconColor(String m) {
		return switch (m) {
			case "sword" -> Formatting.AQUA; case "crystal" -> Formatting.LIGHT_PURPLE; case "axe" -> Formatting.GOLD;
			case "uhc" -> Formatting.RED; case "pot" -> Formatting.DARK_PURPLE; case "smp" -> Formatting.GREEN;
			case "nethpot" -> Formatting.DARK_RED; case "mace" -> Formatting.GRAY; default -> Formatting.WHITE;
		};
	}

	public static Text tag(String name) {
		if (!on) return null;
		String key = name.toLowerCase();
		Entry e = CACHE.get(key);
		if ((e == null || System.currentTimeMillis() - e.at() > TTL) && PENDING.add(key)) fetch(name, key);
		if (e == null) return null;

		String tier = null;
		String label = mode;
		if (mode.equals("auto")) {
			int best = 99;
			for (Map.Entry<String, String> en : e.tiers().entrySet()) {
				int i = ORDER.indexOf(en.getValue());
				if (i >= 0 && i < best) { best = i; tier = en.getValue(); label = en.getKey(); }
			}
		} else {
			tier = e.tiers().get(mode);
		}
		if (tier == null) return null;

		Formatting color = switch (tier.charAt(tier.length() - 1)) {
			case '1' -> Formatting.GOLD; case '2' -> Formatting.RED; case '3' -> Formatting.GREEN;
			case '4' -> Formatting.AQUA; default -> Formatting.GRAY;
		};
		return Text.literal(" ")
			.append(Text.literal(tier).formatted(color))
			.append(Text.literal(" " + icon(label)).formatted(iconColor(label)));
	}

	static void fetch(String name, String key) {
		HttpRequest req = HttpRequest.newBuilder(URI.create(API + "/api/player/" + name)).GET().build();
		HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> {
			Map<String, String> m = new ConcurrentHashMap<>();
			try {
				for (JsonElement el : JsonParser.parseString(r.body()).getAsJsonObject().getAsJsonArray("tiers")) {
					var o = el.getAsJsonObject();
					m.put(o.get("gamemode").getAsString(), o.get("tier").getAsString());
				}
			} catch (Exception ignored) {}
			CACHE.put(key, new Entry(m, System.currentTimeMillis()));
		}).whenComplete((v, t) -> PENDING.remove(key));
	}

	static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("toxictiers-v2.txt"); }
	static void save() { try { Files.writeString(file(), mode + "\n" + on); } catch (Exception ignored) {} }
	static void load() {
		try {
			String[] l = Files.readString(file()).split("\n");
			mode = l[0].trim(); on = Boolean.parseBoolean(l[1].trim());
		} catch (Exception ignored) {}
	}
}
