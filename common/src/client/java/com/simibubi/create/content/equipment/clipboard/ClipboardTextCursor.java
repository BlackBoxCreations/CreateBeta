package com.simibubi.create.content.equipment.clipboard;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.util.Util;

/**
 * Cursor and selection over the clipboard entry being edited. The text itself lives in the screen, this only reads
 * and writes it through the given functions.
 */
public class ClipboardTextCursor {
	private final Supplier<String> getText;
	private final Consumer<String> setText;
	private final Supplier<String> getClipboard;
	private final Consumer<String> setClipboard;
	private final Predicate<String> validator;
	private int cursorPos;
	private int selectionPos;

	public ClipboardTextCursor(
		Supplier<String> getText,
		Consumer<String> setText,
		Supplier<String> getClipboard,
		Consumer<String> setClipboard,
		Predicate<String> validator
	) {
		this.getText = getText;
		this.setText = setText;
		this.getClipboard = getClipboard;
		this.setClipboard = setClipboard;
		this.validator = validator;
		setCursorToEnd();
	}

	public static String getClipboardContents(Minecraft minecraft) {
		return ChatFormatting.stripFormatting(minecraft.keyboardHandler.getClipboard().replaceAll("\\r", ""));
	}

	public static void setClipboardContents(Minecraft minecraft, String text) {
		minecraft.keyboardHandler.setClipboard(text);
	}

	public void insertText(String text) {
		String current = deleteSelection(getText.get());
		cursorPos = Math.clamp(cursorPos, 0, current.length());
		String updated = new StringBuilder(current).insert(cursorPos, text).toString();
		if (validator.test(updated)) {
			setText.accept(updated);
			selectionPos = cursorPos = Math.min(updated.length(), cursorPos + text.length());
		}
	}

	public void moveByChars(int count, boolean selecting) {
		cursorPos = Util.offsetByCodepoints(getText.get(), cursorPos, count);
		keepSelection(selecting);
	}

	public void moveByWords(int count) {
		moveByWords(count, false);
	}

	public void moveByWords(int count, boolean selecting) {
		cursorPos = StringSplitter.getWordPosition(getText.get(), count, cursorPos, true);
		keepSelection(selecting);
	}

	public void removeCharsFromCursor(int count) {
		String current = getText.get();
		if (current.isEmpty()) {
			return;
		}
		if (selectionPos != cursorPos) {
			setText.accept(deleteSelection(current));
			return;
		}
		int other = Util.offsetByCodepoints(current, cursorPos, count);
		int start = Math.min(other, cursorPos);
		int end = Math.max(other, cursorPos);
		if (count < 0) {
			selectionPos = cursorPos = start;
		}
		setText.accept(new StringBuilder(current).delete(start, end).toString());
	}

	public void cut() {
		String current = getText.get();
		setClipboard.accept(getSelected(current));
		setText.accept(deleteSelection(current));
	}

	public void copy() {
		setClipboard.accept(getSelected(getText.get()));
	}

	public void paste() {
		insertText(getClipboard.get());
		selectionPos = cursorPos;
	}

	public void selectAll() {
		selectionPos = 0;
		cursorPos = getText.get().length();
	}

	public void setCursorToEnd() {
		cursorPos = getText.get().length();
		selectionPos = cursorPos;
	}

	public int getCursorPos() {
		return cursorPos;
	}

	public void setCursorPos(int pos, boolean selecting) {
		cursorPos = Math.clamp(pos, 0, getText.get().length());
		keepSelection(selecting);
	}

	public int getSelectionPos() {
		return selectionPos;
	}

	public void setSelectionRange(int start, int end) {
		int length = getText.get().length();
		cursorPos = Math.clamp(start, 0, length);
		selectionPos = Math.clamp(end, 0, length);
	}

	public boolean isSelecting() {
		return cursorPos != selectionPos;
	}

	private void keepSelection(boolean selecting) {
		if (!selecting) {
			selectionPos = cursorPos;
		}
	}

	private String getSelected(String text) {
		return text.substring(Math.min(cursorPos, selectionPos), Math.max(cursorPos, selectionPos));
	}

	private String deleteSelection(String text) {
		if (selectionPos == cursorPos) {
			return text;
		}
		int start = Math.min(cursorPos, selectionPos);
		String updated = text.substring(0, start) + text.substring(Math.max(cursorPos, selectionPos));
		selectionPos = cursorPos = start;
		return updated;
	}
}
