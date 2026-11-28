package net.optifine.config;

import java.util.Arrays;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringEscapeUtils;

import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.optifine.Config;
import net.optifine.util.StrUtils;

public class NbtTagValue {
	private String[] parents = null;
	private String name = null;
	private boolean negative = false;
	private int type = 0;
	private String value = null;
	private int valueFormat = 0;
	private static final int TYPE_TEXT = 0;
	private static final int TYPE_PATTERN = 1;
	private static final int TYPE_IPATTERN = 2;
	private static final int TYPE_REGEX = 3;
	private static final int TYPE_IREGEX = 4;
	private static final String PREFIX_PATTERN = "pattern:";
	private static final String PREFIX_IPATTERN = "ipattern:";
	private static final String PREFIX_REGEX = "regex:";
	private static final String PREFIX_IREGEX = "iregex:";
	private static final int FORMAT_DEFAULT = 0;
	private static final int FORMAT_HEX_COLOR = 1;
	private static final String PREFIX_HEX_COLOR = "#";
	private static final Pattern PATTERN_HEX_COLOR = Pattern.compile("^#[0-9a-f]{6}+$");

	public NbtTagValue(String tag, String value) {
		String[] astring = Config.tokenize(tag, ".");
		this.parents = (String[]) Arrays.copyOfRange(astring, 0, astring.length - 1);
		this.name = astring[astring.length - 1];

		if (value.startsWith("!")) {
			this.negative = true;
			value = value.substring(1);
		}

		if (value.startsWith("pattern:")) {
			this.type = 1;
			value = value.substring("pattern:".length());
		} else if (value.startsWith("ipattern:")) {
			this.type = 2;
			value = value.substring("ipattern:".length()).toLowerCase();
		} else if (value.startsWith("regex:")) {
			this.type = 3;
			value = value.substring("regex:".length());
		} else if (value.startsWith("iregex:")) {
			this.type = 4;
			value = value.substring("iregex:".length()).toLowerCase();
		} else {
			this.type = 0;
		}

		value = StringEscapeUtils.unescapeJava(value);

		if (this.type == 0 && PATTERN_HEX_COLOR.matcher(value).matches()) {
			this.valueFormat = 1;
		}

		this.value = value;
	}

	public boolean matches(CompoundTag nbt) {
		return this.negative ? !this.matchesCompound(nbt) : this.matchesCompound(nbt);
	}

	public boolean matchesCompound(CompoundTag nbt) {
		if (nbt == null) {
			return false;
		} else {
			Tag nbtbase = nbt;

			for (int i = 0; i < this.parents.length; ++i) {
				String s = this.parents[i];
				nbtbase = getChildTag(nbtbase, s);

				if (nbtbase == null) {
					return false;
				}
			}

			if (this.name.equals("*")) {
				return this.matchesAnyChild(nbtbase);
			} else {
				nbtbase = getChildTag(nbtbase, this.name);

				if (nbtbase == null) {
					return false;
				} else if (this.matchesBase(nbtbase)) {
					return true;
				} else {
					return false;
				}
			}
		}
	}

	private boolean matchesAnyChild(Tag tagBase) {
		if (tagBase instanceof CompoundTag) {
			CompoundTag nbttagcompound = (CompoundTag) tagBase;

			for (String s : nbttagcompound.getAllKeys()) {
				Tag nbtbase = nbttagcompound.get(s);

				if (this.matchesBase(nbtbase)) {
					return true;
				}
			}
		}

		if (tagBase instanceof ListTag) {
			ListTag nbttaglist = (ListTag) tagBase;
			int i = nbttaglist.size();

			for (int j = 0; j < i; ++j) {
				Tag nbtbase1 = nbttaglist.get(j);

				if (this.matchesBase(nbtbase1)) {
					return true;
				}
			}
		}

		return false;
	}

	private static Tag getChildTag(Tag tagBase, String tag) {
		if (tagBase instanceof CompoundTag) {
			CompoundTag nbttagcompound = (CompoundTag) tagBase;
			return nbttagcompound.get(tag);
		} else if (tagBase instanceof ListTag) {
			ListTag nbttaglist = (ListTag) tagBase;

			if (tag.equals("count")) {
				return IntTag.valueOf(nbttaglist.size());
			} else {
				int i = Config.parseInt(tag, -1);
				return i >= 0 && i < nbttaglist.size() ? nbttaglist.get(i) : null;
			}
		} else {
			return null;
		}
	}

	public boolean matchesBase(Tag nbtBase) {
		if (nbtBase == null) {
			return false;
		} else {
			String s = getNbtString(nbtBase, this.valueFormat);
			return this.matchesValue(s);
		}
	}

	public boolean matchesValue(String nbtValue) {
		if (nbtValue == null) {
			return false;
		} else {
			switch (this.type) {
			case 0:
				return nbtValue.equals(this.value);

			case 1:
				return this.matchesPattern(nbtValue, this.value);

			case 2:
				return this.matchesPattern(nbtValue.toLowerCase(), this.value);

			case 3:
				return this.matchesRegex(nbtValue, this.value);

			case 4:
				return this.matchesRegex(nbtValue.toLowerCase(), this.value);

			default:
				throw new IllegalArgumentException("Unknown NbtTagValue type: " + this.type);
			}
		}
	}

	private boolean matchesPattern(String str, String pattern) {
		return StrUtils.equalsMask(str, pattern, '*', '?');
	}

	private boolean matchesRegex(String str, String regex) {
		return str.matches(regex);
	}

	private static String getNbtString(Tag nbtBase, int format) {
		if (nbtBase == null) {
			return null;
		} else if (nbtBase instanceof StringTag) {
			StringTag nbttagstring = (StringTag) nbtBase;
			return nbttagstring.getAsString();
		} else if (nbtBase instanceof IntTag) {
			IntTag nbttagint = (IntTag) nbtBase;
			return format == 1 ? "#" + StrUtils.fillLeft(Integer.toHexString(nbttagint.getAsInt()), 6, '0')
					: Integer.toString(nbttagint.getAsInt());
		} else if (nbtBase instanceof ByteTag) {
			ByteTag nbttagbyte = (ByteTag) nbtBase;
			return Byte.toString(nbttagbyte.getAsByte());
		} else if (nbtBase instanceof ShortTag) {
			ShortTag nbttagshort = (ShortTag) nbtBase;
			return Short.toString(nbttagshort.getAsShort());
		} else if (nbtBase instanceof LongTag) {
			LongTag nbttaglong = (LongTag) nbtBase;
			return Long.toString(nbttaglong.getAsLong());
		} else if (nbtBase instanceof FloatTag) {
			FloatTag nbttagfloat = (FloatTag) nbtBase;
			return Float.toString(nbttagfloat.getAsFloat());
		} else if (nbtBase instanceof DoubleTag) {
			DoubleTag nbttagdouble = (DoubleTag) nbtBase;
			return Double.toString(nbttagdouble.getAsDouble());
		} else {
			return nbtBase.toString();
		}
	}

	public String toString() {
		StringBuffer stringbuffer = new StringBuffer();

		for (int i = 0; i < this.parents.length; ++i) {
			String s = this.parents[i];

			if (i > 0) {
				stringbuffer.append(".");
			}

			stringbuffer.append(s);
		}

		if (stringbuffer.length() > 0) {
			stringbuffer.append(".");
		}

		stringbuffer.append(this.name);
		stringbuffer.append(" = ");
		stringbuffer.append(this.value);
		return stringbuffer.toString();
	}
}
