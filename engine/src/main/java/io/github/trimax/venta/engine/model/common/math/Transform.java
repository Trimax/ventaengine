package io.github.trimax.venta.engine.model.common.math;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * The place, the angles and the size of a thing. They are local: they are measured from the transform of the group that the thing is
 * in (see {@link #setParent(Transform)}), or from the world when it is in none. {@link #getMatrix()} is the matrix of the world, the
 * parts of the transform of the groups it is in are in it.
 */
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public final class Transform {
    /** The matrix of the thing in the group it is in: the place, the angles and the size */
    private final Matrix4f local = new Matrix4f();

    /** The matrix of the thing in the world: the matrix of the parent and then the local one; the local one when there is no parent */
    private final Matrix4f matrix = new Matrix4f();

    /** The transform of the group that this one is in, null for a transform that is in the world */
    private Transform parent;

    /** How many times this transform was changed, and what the changes of the transforms above it added up to when the matrix was made */
    private long version;
    private long madeFor = -1;

    @Getter
    @ToString.Include
    private final Vector3f position = new Vector3f(0, 0, 0);

    @Getter
    @ToString.Include
    private final Vector3f rotation = new Vector3f(0, 0, 0);

    @Getter
    @ToString.Include
    private final Vector3f scale = new Vector3f(1, 1, 1);

    private boolean dirty = true;

    public Transform(@NonNull final Transform transform) {
        setPosition(transform.getPosition());
        setRotation(transform.getRotation());
        setScale(transform.getScale());
    }

    public void setPosition(@NonNull final Vector3fc position) {
        this.position.set(position);
        touch();
    }

    public void setRotation(@NonNull final Vector3fc rotation) {
        this.rotation.set(rotation);
        touch();
    }

    public void setScale(@NonNull final Vector3fc scale) {
        this.scale.set(scale);
        touch();
    }

    public void move(@NonNull final Vector3fc offset) {
        this.position.add(offset, this.position);
        touch();
    }

    public void rotate(@NonNull final Vector3fc angles) {
        this.rotation.add(angles, this.rotation);
        touch();
    }

    public void scale(@NonNull final Vector3fc factor) {
        this.scale.mul(factor, this.scale);
        touch();
    }

    public void scale(final float factor) {
        this.scale.mul(factor, this.scale);
        touch();
    }

    /**
     * The transform of the group that this one is in; null for none.
     *
     * @throws IllegalArgumentException when the transform is above the group already (a group can't be in itself)
     */
    public void setParent(final Transform parent) {
        for (var above = parent; above != null; above = above.parent)
            if (above == this)
                throw new IllegalArgumentException("A transform can't be in itself or in what is in it");

        this.parent = parent;
        touch();
    }

    public Transform getParent() {
        return parent;
    }

    /** The matrix of the place, the angles and the size in the group the thing is in (the world when it is in none) */
    public Matrix4f getLocalMatrix() {
        if (dirty) {
            local.identity()
                    .translate(position)
                    .rotateXYZ(rotation.x, rotation.y, rotation.z)
                    .scale(scale);
            dirty = false;
        }

        return local;
    }

    /**
     * The matrix of the thing in the world. It is made again when this transform or one of the groups above it was changed, so it is
     * cheap to ask for it often.
     */
    public Matrix4f getMatrix() {
        final var local = getLocalMatrix();
        if (parent == null)
            return local;

        final var changes = changes();
        if (changes != madeFor) {
            parent.getMatrix().mul(local, matrix);
            madeFor = changes;
        }

        return matrix;
    }

    /** What the changes of this transform and of the ones above it add up to: it is another number after every change of any of them */
    private long changes() {
        var sum = 0L;
        for (var transform = this; transform != null; transform = transform.parent)
            sum += transform.version;

        return sum;
    }

    private void touch() {
        dirty = true;
        version++;
    }
}
