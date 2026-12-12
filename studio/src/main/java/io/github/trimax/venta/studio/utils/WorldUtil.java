package io.github.trimax.venta.studio.utils;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * The place, the angles and the size of a thing in a group, and where that puts it in the world. A thing that goes to another group
 * keeps its place in the world, so its numbers are made again from where it is.
 */
@UtilityClass
public final class WorldUtil {
    /** How close two matrices must be to be the same one */
    private static final float EPSILON = 1e-3f;

    /**
     * The numbers of a thing in a group.
     *
     * @param position the place
     * @param angles   the angles (radians), the engine turns by them in the order x, y, z
     * @param scale    the size
     * @param exact    whether the numbers put the thing where it was: a group that is not scaled the same way along every axis, with a thing
     *                 that is turned inside it, shears the thing, and no place, angles and size make that
     */
    public record Local(Vector3f position, Vector3f angles, Vector3f scale, boolean exact) {
    }

    /** The matrix of the place, the angles and the size, made as the engine makes it */
    public Matrix4f compose(@NonNull final Vector3fc position, @NonNull final Vector3fc angles, @NonNull final Vector3fc scale) {
        return new Matrix4f().translate(position).rotateXYZ(angles.x(), angles.y(), angles.z()).scale(scale);
    }

    /** The place, the angles and the size that make a matrix */
    public Local decompose(@NonNull final Matrix4fc matrix) {
        final var position = matrix.getTranslation(new Vector3f());

        final var columns = new Vector3f[]{matrix.getColumn(0, new Vector3f()), matrix.getColumn(1, new Vector3f()), matrix.getColumn(2, new Vector3f())};
        final var scale = new Vector3f(columns[0].length(), columns[1].length(), columns[2].length());

        // A mirror (a negative size) is kept on the first axis
        if (new Matrix3f().setColumn(0, columns[0]).setColumn(1, columns[1]).setColumn(2, columns[2]).determinant() < 0.f)
            scale.x = -scale.x;

        final var rotation = new Matrix3f().setColumn(0, columns[0].div(scale.x)).setColumn(1, columns[1].div(scale.y)).setColumn(2, columns[2].div(scale.z));
        final var angles = rotation.getEulerAnglesXYZ(new Vector3f());

        return new Local(position, angles, scale, compose(position, angles, scale).equals(matrix, EPSILON));
    }

    /**
     * The numbers that a thing needs in a group to be where it is in the world.
     *
     * @param world       the matrix of the thing in the world
     * @param parentWorld the matrix of the group it goes to in the world; null for the scene itself
     */
    public Local inGroup(@NonNull final Matrix4fc world, final Matrix4fc parentWorld) {
        return decompose(parentWorld == null ? world : new Matrix4f(parentWorld).invertAffine().mul(world));
    }

    /** The turn of a matrix without its size: the axes of the thing that has it, as unit vectors (an axis that has no length is an axis of the world) */
    public Matrix3f rotationOf(@NonNull final Matrix4fc matrix) {
        final var rotation = new Matrix3f();
        for (int column = 0; column < 3; column++) {
            final var axis = matrix.getColumn(column, new Vector3f());
            rotation.setColumn(column, axis.length() < 1e-6f ? new Vector3f().setComponent(column, 1.f) : axis.normalize());
        }

        return rotation;
    }

    /**
     * A move in the world as it is in a group: the move of the place of a thing in the group that is the move in the world.
     *
     * @param parentWorld the matrix of the group in the world, null for the scene itself
     */
    public Vector3f moveInGroup(@NonNull final Vector3fc world, final Matrix4fc parentWorld) {
        return parentWorld == null ? new Vector3f(world) : new Matrix3f(parentWorld).invert().transform(new Vector3f(world));
    }

    /**
     * A turn of the world as it is seen from a group: the turn about the same axis by the same angle, written in the axes of the group.
     * A thing in the group that is turned by it in the group is turned by the turn of the world in the world.
     *
     * @param parentWorld the matrix of the group in the world, null for the scene itself
     */
    public Matrix3f turnInGroup(@NonNull final Matrix3f world, final Matrix4fc parentWorld) {
        if (parentWorld == null)
            return new Matrix3f(world);

        final var parent = rotationOf(parentWorld);
        return new Matrix3f(parent).transpose().mul(world).mul(parent);
    }

    /** The direction in a group that points where a direction in the world does (the direction a light shines along) */
    public Vector3f directionInGroup(@NonNull final Vector3fc world, final Matrix4fc parentWorld) {
        if (parentWorld == null)
            return new Vector3f(world);

        return new Matrix4f(parentWorld).invertAffine().transformDirection(new Vector3f(world)).normalize();
    }
}
