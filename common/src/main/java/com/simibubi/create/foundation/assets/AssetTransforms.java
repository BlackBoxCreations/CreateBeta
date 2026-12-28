package com.simibubi.create.foundation.assets;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;

final class AssetTransforms {
	static final int VERSION = 1;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private AssetTransforms() {
	}

	static byte[] apply(String transform, byte[] source, Map<String, String> langAdditions, @Nullable JsonArray edits) throws IOException {
		return switch (transform) {
			case "lang-additions" -> addLang(source, langAdditions);
			case "patch" -> patch(source, edits);
			case "cod-hat-offset" -> codHatOffset(source);
			case "ponder-upgrade" -> upgradePonder(source);
			default -> throw new IOException("Unknown asset transform " + transform);
		};
	}

	private static byte[] patch(byte[] source, @Nullable JsonArray edits) throws IOException {
		if (edits == null) {
			throw new IOException("No edits for a patched file");
		}
		List<String> lines = new ArrayList<>(List.of(new String(source, StandardCharsets.UTF_8).split("\n", -1)));
		try {
			for (int i = edits.size() - 1; i >= 0; i--) {
				JsonArray edit = edits.get(i).getAsJsonArray();
				int start = edit.get(0).getAsInt();
				List<String> added = new ArrayList<>();
				edit.get(2).getAsJsonArray().forEach(line -> added.add(line.getAsString()));
				List<String> replaced = lines.subList(start, start + edit.get(1).getAsInt());
				replaced.clear();
				replaced.addAll(added);
			}
		} catch (RuntimeException e) {
			throw new IOException("Bad edits for a patched file", e);
		}
		return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
	}

	private static byte[] addLang(byte[] source, Map<String, String> additions) throws IOException {
		JsonObject lang = object(source);
		additions.forEach(lang::addProperty);
		return GSON.toJson(lang).getBytes(StandardCharsets.UTF_8);
	}

	private static byte[] codHatOffset(byte[] source) throws IOException {
		JsonObject hat = object(source);
		JsonArray offset = hat.getAsJsonArray("offset");
		if (offset == null || offset.size() != 3) {
			throw new IOException("Unexpected cod train hat offset");
		}
		offset.set(1, new JsonPrimitive(1.3));
		offset.set(2, new JsonPrimitive(-1.8));
		return GSON.toJson(hat).getBytes(StandardCharsets.UTF_8);
	}

	private static byte[] upgradePonder(byte[] source) throws IOException {
		CompoundTag scene = NbtIo.readCompressed(new ByteArrayInputStream(source), NbtAccounter.uncompressedQuota());
		ListTag blocks = scene.getListOrEmpty("blocks");
		for (int i = 0; i < blocks.size(); i++) {
			blocks.getCompound(i).flatMap(block -> block.getCompound("nbt")).ifPresent(AssetTransforms::upgradeBlockEntity);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream(source.length * 2);
		NbtIo.writeCompressed(scene, out);
		return out.toByteArray();
	}

	private static void upgradeBlockEntity(CompoundTag blockEntity) {
		blockEntity.getCompound("Material").ifPresent(material -> {
			if (!material.contains("id")) {
				material.getString("Name").ifPresent(name -> {
					material.remove("Name");
					material.putString("id", name);
				});
			}
		});
		for (String side : new String[] {"front_text", "back_text"}) {
			blockEntity.getCompound(side).flatMap(text -> text.getList("messages")).ifPresent(messages -> {
				for (int i = 0; i < messages.size(); i++) {
					int line = i;
					messages.getString(line).ifPresent(message -> messages.set(line, StringTag.valueOf(plainText(message))));
				}
			});
		}
	}

	private static String plainText(String component) {
		try {
			JsonElement parsed = JsonParser.parseString(component);
			if (parsed.isJsonPrimitive() && parsed.getAsJsonPrimitive().isString()) {
				return parsed.getAsString();
			}
			if (parsed.isJsonObject() && parsed.getAsJsonObject().size() == 1 && parsed.getAsJsonObject().has("text")) {
				return parsed.getAsJsonObject().get("text").getAsString();
			}
		} catch (JsonParseException | IllegalStateException ignored) {
		}
		return component;
	}

	private static JsonObject object(byte[] source) throws IOException {
		try {
			return JsonParser.parseString(new String(source, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (JsonParseException | IllegalStateException e) {
			throw new IOException("Not a JSON object", e);
		}
	}
}
