package org.lwjgl.util.tinyfd;

import org.lwjgl.PointerBuffer;

/**
 * Browser stand-in for TinyFileDialogs. Native file dialogs are replaced by
 * browser file pickers elsewhere in the platform, so these calls report "no
 * selection" instead of opening a desktop dialog.
 */
public final class TinyFileDialogs {

	private TinyFileDialogs() {
	}

	public static int tinyfd_messageBox(CharSequence title, CharSequence message, CharSequence dialogType,
			CharSequence iconType, boolean blocking) {
		return 0;
	}

	public static String tinyfd_openFileDialog(CharSequence title, CharSequence defaultPath, PointerBuffer filters,
			CharSequence filterDescription, boolean allowMultiple) {
		return null;
	}

	public static String tinyfd_saveFileDialog(CharSequence title, CharSequence defaultPath, PointerBuffer filters,
			CharSequence filterDescription) {
		return null;
	}
}
