package com.simibubi.create.infrastructure.gui;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Pointer;

import net.minecraft.client.Minecraft;

final class JarPicker {
	private static @Nullable SDL_DialogFileCallback callback;
	private static CompletableFuture<List<Path>> choice = CompletableFuture.completedFuture(List.of());

	private JarPicker() {
	}

	static CompletableFuture<List<Path>> pick(String description) {
		if (!choice.isDone()) {
			return choice;
		}
		CompletableFuture<List<Path>> next = new CompletableFuture<>();
		choice = next;
		ByteBuffer name = MemoryUtil.memUTF8(description);
		ByteBuffer pattern = MemoryUtil.memUTF8("jar");
		SDL_DialogFileFilter.Buffer filters = SDL_DialogFileFilter.calloc(1);
		filters.get(0).name(name).pattern(pattern);
		next.whenComplete((files, error) -> {
			filters.free();
			MemoryUtil.memFree(pattern);
			MemoryUtil.memFree(name);
		});
		try {
			if (callback == null) {
				callback = SDL_DialogFileCallback.create((data, files, filter) -> picked(files));
			}
			SDLDialog.SDL_ShowOpenFileDialog(callback, 0L, Minecraft.getInstance().getWindow().handle(), filters, (CharSequence) null, true);
		} catch (RuntimeException | LinkageError e) {
			next.completeExceptionally(e);
		}
		return next;
	}

	private static void picked(long files) {
		if (files == 0L) {
			choice.completeExceptionally(new IllegalStateException(SDLError.SDL_GetError()));
			return;
		}
		List<Path> paths = new ArrayList<>();
		try {
			for (long at = files; MemoryUtil.memGetAddress(at) != 0L; at += Pointer.POINTER_SIZE) {
				paths.add(Path.of(MemoryUtil.memUTF8(MemoryUtil.memGetAddress(at))));
			}
			choice.complete(paths);
		} catch (RuntimeException e) {
			choice.completeExceptionally(e);
		}
	}
}
