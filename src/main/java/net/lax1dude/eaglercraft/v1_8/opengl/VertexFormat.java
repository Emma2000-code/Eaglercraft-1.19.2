/*
 * Copyright (c) 2022-2023 lax1dude. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.v1_8.opengl;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

public enum VertexFormat {

	BLOCK(true, true, false, true),
	BLOCK_SHADERS(true, true, true, true),
	ITEM(true, true, true, false),
	OLDMODEL_POSITION_TEX_NORMAL(true, false, true, false),
	PARTICLE_POSITION_TEX_COLOR_LMAP(true, true, true, true),
	POSITION(false, false, false, false),
	POSITION_COLOR(false, true, false, false),
	POSITION_TEX(true, false, false, false),
	POSITION_NORMAL(false, false, true, false),
	POSITION_TEX_COLOR(true, true, false, false),
	POSITION_TEX_COLOR_1_19(true, true, false, false, 1),
	POSITION_TEX_NORMAL(true, false, true, false),
	POSITION_TEX_LMAP_COLOR(true, true, false, true),
	POSITION_TEX_COLOR_NORMAL(true, true, true, false),
	POSITION_TEX_COLOR_NORMAL_1_19(true, true, true, false, 1),
	POSITION_TEX_LIGHTMAP_1_19(true, false, false, true, 4),
	POSITION_COLOR_LIGHTMAP_1_19(false, true, false, true, 5),
	POSITION_TEX_LIGHTMAP_COLOR_1_19(true, true, false, true, 3),
	BLOCK_1_19(true, true, true, true, 2),
	PARTICLE_1_19(true, true, false, true, 3),
	NEW_ENTITY_1_19(true, true, true, true, true, 6),
	POSITION_COLOR_NORMAL_1_19(false, true, true, false);

	private static final int ATTRIB_TEXTURE = 1;
	private static final int ATTRIB_COLOR = 2;
	private static final int ATTRIB_NORMAL = 4;
	private static final int ATTRIB_LIGHTMAP = 8;
	private static final int ATTRIB_OVERLAY = 16;

	public static final int COMPONENT_POSITION_SIZE = 3;
	public static final int COMPONENT_POSITION_FORMAT = GL_FLOAT;
	public static final int COMPONENT_POSITION_STRIDE = 12;

	public static final int COMPONENT_TEX_SIZE = 2;
	public static final int COMPONENT_TEX_FORMAT = GL_FLOAT;
	public static final int COMPONENT_TEX_STRIDE = 8;

	public static final int COMPONENT_COLOR_SIZE = 4;
	public static final int COMPONENT_COLOR_FORMAT = GL_UNSIGNED_BYTE;
	public static final int COMPONENT_COLOR_STRIDE = 4;

	public static final int COMPONENT_NORMAL_SIZE = 4;
	public static final int COMPONENT_NORMAL_FORMAT = GL_BYTE;
	public static final int COMPONENT_NORMAL_STRIDE = 4;

	public static final int COMPONENT_LIGHTMAP_SIZE = 2;
	public static final int COMPONENT_LIGHTMAP_FORMAT = GL_SHORT;
	public static final int COMPONENT_LIGHTMAP_STRIDE = 4;

	public static final int COMPONENT_OVERLAY_SIZE = 2;
	public static final int COMPONENT_OVERLAY_FORMAT = GL_UNSIGNED_SHORT;
	public static final int COMPONENT_OVERLAY_STRIDE = 4;

	public final boolean attribPositionEnabled;
	public final int attribPositionIndex;
	public final int attribPositionOffset;
	public final int attribPositionFormat;
	public final boolean attribPositionNormalized;
	public final int attribPositionSize;
	public final int attribPositionStride;

	public final boolean attribTextureEnabled;
	public final int attribTextureIndex;
	public final int attribTextureOffset;
	public final int attribTextureFormat;
	public final boolean attribTextureNormalized;
	public final int attribTextureSize;
	public final int attribTextureStride;

	public final boolean attribColorEnabled;
	public final int attribColorIndex;
	public final int attribColorOffset;
	public final int attribColorFormat;
	public final boolean attribColorNormalized;
	public final int attribColorSize;
	public final int attribColorStride;

	public final boolean attribNormalEnabled;
	public final int attribNormalIndex;
	public final int attribNormalOffset;
	public final int attribNormalFormat;
	public final boolean attribNormalNormalized;
	public final int attribNormalSize;
	public final int attribNormalStride;

	public final boolean attribLightmapEnabled;
	public final int attribLightmapIndex;
	public final int attribLightmapOffset;
	public final int attribLightmapFormat;
	public final boolean attribLightmapNormalized;
	public final int attribLightmapSize;
	public final int attribLightmapStride;

	public final boolean attribOverlayEnabled;
	public final int attribOverlayIndex;
	public final int attribOverlayOffset;
	public final int attribOverlayFormat;
	public final boolean attribOverlayNormalized;
	public final int attribOverlaySize;
	public final int attribOverlayStride;

	public final int attribCount;
	public final int attribStride;
	
	public final int eaglercraftAttribBits;

	private VertexFormat(boolean texture, boolean color, boolean normal, boolean lightmap) {
		this(texture, color, normal, lightmap, false, 0);
	}

	private VertexFormat(boolean texture, boolean color, boolean normal, boolean lightmap,
			int layout) {
		this(texture, color, normal, lightmap, false, layout);
	}

	private VertexFormat(boolean texture, boolean color, boolean normal, boolean lightmap,
			boolean overlay, int layout) {
		int index = 0;
		int bytes = 0;
		int bitfield = 0;

		attribPositionEnabled = true;
		attribPositionIndex = index++;
		attribPositionOffset = bytes;
		attribPositionFormat = COMPONENT_POSITION_FORMAT;
		attribPositionNormalized = false;
		attribPositionSize = COMPONENT_POSITION_SIZE;
		bytes += COMPONENT_POSITION_STRIDE;

		int[] offsets = {-1, -1, -1, -1, -1};
		int[] indices = {-1, -1, -1, -1, -1};
		int[] legacyOrder;
		switch (layout) {
			case 1:
				legacyOrder = new int[] {1, 0, 2, 3};
				break;
			case 2:
				legacyOrder = new int[] {0, 1, 3, 2};
				break;
			case 3:
				legacyOrder = new int[] {1, 3, 0, 2};
				break;
			case 4:
				legacyOrder = new int[] {1, 3, 2, 0};
				break;
			case 5:
				legacyOrder = new int[] {0, 3, 1, 2};
				break;
			case 6:
				legacyOrder = new int[] {0, 1, 4, 3, 2};
				break;
			default:
				legacyOrder = new int[] {0, 1, 2, 3};
		}

		for (int component : legacyOrder) {
			boolean enabled = component == 0 ? color : component == 1 ? texture
					: component == 2 ? normal : component == 3 ? lightmap : overlay;
			if (enabled) {
				offsets[component] = bytes;
				indices[component] = index++;
				bytes += component == 0 ? COMPONENT_COLOR_STRIDE
						: component == 1 ? COMPONENT_TEX_STRIDE
						: component == 2 ? COMPONENT_NORMAL_STRIDE
						: component == 3 ? COMPONENT_LIGHTMAP_STRIDE : COMPONENT_OVERLAY_STRIDE;
				bitfield |= component == 0 ? ATTRIB_COLOR
						: component == 1 ? ATTRIB_TEXTURE
						: component == 2 ? ATTRIB_NORMAL
						: component == 3 ? ATTRIB_LIGHTMAP : ATTRIB_OVERLAY;
			}
		}

		attribColorEnabled = color;
		attribColorIndex = indices[0];
		attribColorOffset = offsets[0];
		attribColorFormat = color ? COMPONENT_COLOR_FORMAT : -1;
		attribColorNormalized = color;
		attribColorSize = color ? COMPONENT_COLOR_SIZE : -1;

		attribTextureEnabled = texture;
		attribTextureIndex = indices[1];
		attribTextureOffset = offsets[1];
		attribTextureFormat = texture ? COMPONENT_TEX_FORMAT : -1;
		attribTextureNormalized = false;
		attribTextureSize = texture ? COMPONENT_TEX_SIZE : -1;

		attribNormalEnabled = normal;
		attribNormalIndex = indices[2];
		attribNormalOffset = offsets[2];
		attribNormalFormat = normal ? COMPONENT_NORMAL_FORMAT : -1;
		attribNormalNormalized = normal;
		attribNormalSize = normal ? COMPONENT_NORMAL_SIZE : -1;

		attribLightmapEnabled = lightmap;
		attribLightmapIndex = indices[3];
		attribLightmapOffset = offsets[3];
		attribLightmapFormat = lightmap ? COMPONENT_LIGHTMAP_FORMAT : -1;
		attribLightmapNormalized = false;
		attribLightmapSize = lightmap ? COMPONENT_LIGHTMAP_SIZE : -1;

		attribOverlayEnabled = overlay;
		attribOverlayIndex = indices[4];
		attribOverlayOffset = offsets[4];
		attribOverlayFormat = overlay ? COMPONENT_OVERLAY_FORMAT : -1;
		attribOverlayNormalized = false;
		attribOverlaySize = overlay ? COMPONENT_OVERLAY_SIZE : -1;

		attribCount = index;
		attribStride = attribPositionStride =  bytes;
		attribColorStride = color ? bytes : -1;
		attribTextureStride = texture ? bytes : -1;
		attribNormalStride = normal ? bytes : -1;
		attribLightmapStride = lightmap ? bytes : -1;
		attribOverlayStride = overlay ? bytes : -1;
		eaglercraftAttribBits = bitfield;
		
	}
	
}
