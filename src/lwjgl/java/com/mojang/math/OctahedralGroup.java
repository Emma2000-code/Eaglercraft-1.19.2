package com.mojang.math;

import java.util.Arrays;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;

/** Signed axis permutations used by block model rotations and mirrors. */
public final class OctahedralGroup {
    public static final OctahedralGroup IDENTITY = new OctahedralGroup(new int[][] {
            { 1, 0, 0 }, { 0, 1, 0 }, { 0, 0, 1 }
    });
    public static final OctahedralGroup ROT_90_Y_NEG = new OctahedralGroup(new int[][] {
            { 0, 0, -1 }, { 0, 1, 0 }, { 1, 0, 0 }
    });
    public static final OctahedralGroup ROT_90_X_NEG = new OctahedralGroup(new int[][] {
            { 1, 0, 0 }, { 0, 0, 1 }, { 0, -1, 0 }
    });
    public static final OctahedralGroup ROT_90_Y_POS = new OctahedralGroup(new int[][] {
            { 0, 0, 1 }, { 0, 1, 0 }, { -1, 0, 0 }
    });
    public static final OctahedralGroup ROT_180_FACE_XZ = new OctahedralGroup(new int[][] {
            { -1, 0, 0 }, { 0, 1, 0 }, { 0, 0, -1 }
    });
    public static final OctahedralGroup INVERT_X = new OctahedralGroup(new int[][] {
            { -1, 0, 0 }, { 0, 1, 0 }, { 0, 0, 1 }
    });
    public static final OctahedralGroup INVERT_Z = new OctahedralGroup(new int[][] {
            { 1, 0, 0 }, { 0, 1, 0 }, { 0, 0, -1 }
    });

    private static final OctahedralGroup[] KNOWN = {
            IDENTITY, ROT_90_Y_NEG, ROT_90_X_NEG, ROT_90_Y_POS,
            ROT_180_FACE_XZ, INVERT_X, INVERT_Z
    };

    private final int[][] matrix;

    private OctahedralGroup(int[][] matrix) {
        this.matrix = matrix;
    }

    public OctahedralGroup compose(OctahedralGroup other) {
        int[][] result = new int[3][3];
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                for (int i = 0; i < 3; ++i) {
                    result[row][column] += this.matrix[row][i] * other.matrix[i][column];
                }
            }
        }
        for (OctahedralGroup group : KNOWN) {
            if (Arrays.deepEquals(result, group.matrix)) {
                return group;
            }
        }
        return new OctahedralGroup(result);
    }

    public FrontAndTop rotate(FrontAndTop orientation) {
        return FrontAndTop.fromFrontAndTop(this.rotate(orientation.front()), this.rotate(orientation.top()));
    }

    private Direction rotate(Direction direction) {
        int x = direction.getNormal().getX();
        int y = direction.getNormal().getY();
        int z = direction.getNormal().getZ();
        int rx = this.matrix[0][0] * x + this.matrix[0][1] * y + this.matrix[0][2] * z;
        int ry = this.matrix[1][0] * x + this.matrix[1][1] * y + this.matrix[1][2] * z;
        int rz = this.matrix[2][0] * x + this.matrix[2][1] * y + this.matrix[2][2] * z;
        for (Direction candidate : Direction.values()) {
            if (candidate.getNormal().getX() == rx && candidate.getNormal().getY() == ry
                    && candidate.getNormal().getZ() == rz) {
                return candidate;
            }
        }
        throw new IllegalStateException("Rotation did not produce a direction");
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof OctahedralGroup && Arrays.deepEquals(this.matrix, ((OctahedralGroup)object).matrix);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(this.matrix);
    }
}
