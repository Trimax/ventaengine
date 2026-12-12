package io.github.trimax.venta.studio.utils;

import java.util.ArrayList;
import java.util.List;

import io.github.trimax.venta.studio.model.document.SceneDocument;
import io.github.trimax.venta.studio.model.outline.OutlineKind;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * The tree that the groups of a scene file make: what is in a group, what is under it at any depth, whether a group can be put in another
 * one. The things name the group they are in, so the tree is read from the names.
 */
@UtilityClass
public final class GroupTreeUtil {
    /** The kinds of the things that can be in a group, in the order they are listed in */
    public static final List<OutlineKind> KINDS = List.of(OutlineKind.Group, OutlineKind.Object, OutlineKind.Light, OutlineKind.Terrain, OutlineKind.Water,
            OutlineKind.Emitter, OutlineKind.Billboard, OutlineKind.Sound);

    /**
     * A thing or a group of the scene file.
     *
     * @param kind  what it is
     * @param index its place among the things of its kind in the file
     */
    public record Member(OutlineKind kind, int index) {
    }

    /** What is directly in the group with the name, or in the scene itself for no name: the groups first, then the things by their kinds */
    public List<Member> childrenOf(@NonNull final SceneDocument document, final String group) {
        final var children = new ArrayList<Member>();

        for (final var kind : KINDS)
            for (int index = 0; index < document.count(kind); index++)
                if (java.util.Objects.equals(EntryUtil.getParent(document.getEntry(kind, index)), group))
                    children.add(new Member(kind, index));

        return children;
    }

    /** Everything that is in the group at any depth (not the group itself): a group comes before what is in it */
    public List<Member> subtree(@NonNull final SceneDocument document, final int group) {
        final var members = new ArrayList<Member>();
        collect(document, EntryUtil.getName(document.getEntry(OutlineKind.Group, group)), members);

        return members;
    }

    /**
     * Whether a thing can be put in a group (or in the scene itself, for no group). A group can't be put in itself or in what is in it.
     *
     * @param group the place of the group among the groups of the file, -1 for the scene itself
     */
    public boolean canPut(@NonNull final SceneDocument document, @NonNull final OutlineKind kind, final int index, final int group) {
        if (group < 0)
            return true;

        if (kind != OutlineKind.Group)
            return true;

        return group != index && subtree(document, index).stream().noneMatch(member -> member.kind() == OutlineKind.Group && member.index() == group);
    }

    /** The group the thing is in, as its place among the groups of the file; -1 when it is in the scene itself or in a group that is not there */
    public int groupOf(@NonNull final SceneDocument document, @NonNull final OutlineKind kind, final int index) {
        return document.indexOfGroup(EntryUtil.getParent(document.getEntry(kind, index)));
    }

    private void collect(final SceneDocument document, final String group, final List<Member> members) {
        for (final var child : childrenOf(document, group)) {
            members.add(child);

            if (child.kind() == OutlineKind.Group)
                collect(document, EntryUtil.getName(document.getEntry(OutlineKind.Group, child.index())), members);
        }
    }
}
