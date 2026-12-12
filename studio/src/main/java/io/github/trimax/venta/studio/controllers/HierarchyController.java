package io.github.trimax.venta.studio.controllers;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import com.google.common.eventbus.Subscribe;

import io.github.trimax.venta.container.annotations.Component;
import io.github.trimax.venta.container.utils.EventUtil;
import io.github.trimax.venta.studio.model.event.OutlineSelectedEvent;
import io.github.trimax.venta.studio.model.event.OutlineSelectionRequestEvent;
import io.github.trimax.venta.studio.model.event.SceneChangedEvent;
import io.github.trimax.venta.studio.model.event.SceneOpenedEvent;
import io.github.trimax.venta.studio.model.event.StatusEvent;
import io.github.trimax.venta.studio.model.outline.OutlineItem;
import io.github.trimax.venta.studio.model.outline.OutlineKind;
import io.github.trimax.venta.studio.model.outline.OutlineNode;
import javafx.fxml.FXML;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.TransferMode;
import io.github.trimax.venta.studio.services.PlacementService;
import io.github.trimax.venta.studio.services.SceneEditService;
import io.github.trimax.venta.studio.services.SelectionService;
import io.github.trimax.venta.studio.utils.GroupTreeUtil;
import io.github.trimax.venta.studio.utils.OutlineIconUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * The tree of the scene that is open: its settings, and its things by their kinds. What is chosen here is what the inspector shows.
 */
@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class HierarchyController {
    /** What a dragged item of the tree says: it is a thing of the scene, by its kind and its place in the file */
    private static final String DRAG_PREFIX = "outline:";

    private final SelectionService selection;
    private final PlacementService placement;
    private final SceneEditService edits;

    /** The groups that the user folded, by their names: the tree is made again at every change, and they stay folded */
    private final Set<String> folded = new HashSet<>();

    @FXML private TextField filter;
    @FXML private TreeView<OutlineItem> tree;

    private OutlineNode outline;

    /** Whether the tree is made again: what it chooses then is not a choice of the user */
    private boolean rebuilding;

    @FXML
    public void initialize() {
        tree.setCellFactory(view -> new TreeCell<>() {
            @Override
            protected void updateItem(final OutlineItem item, final boolean empty) {
                super.updateItem(item, empty);

                setText(empty || item == null ? null : item.detail().isEmpty() ? item.name() : item.name() + "  ·  " + item.detail());
                setGraphic(empty || item == null ? null : OutlineIconUtil.of(item.kind()));
                getStyleClass().removeAll("category", "setting");
                if (!empty && item != null && item.kind() == OutlineKind.Category)
                    getStyleClass().add("category");
            }

            {
                // A thing is dragged to a group, to the scene itself (a category, the scene) or to a thing that is in a group
                setOnDragDetected(event -> {
                    final var item = getItem();
                    if (item == null || !item.isThing() || !GroupTreeUtil.KINDS.contains(item.kind()))
                        return;

                    final var content = new ClipboardContent();
                    content.putString(DRAG_PREFIX + item.kind() + ":" + item.index());

                    final var board = startDragAndDrop(TransferMode.MOVE);
                    board.setContent(content);
                    event.consume();
                });
                setOnDragOver(event -> {
                    if (dropGroup(event.getDragboard(), getItem()) != NOT_A_TARGET) {
                        event.acceptTransferModes(TransferMode.MOVE);
                        if (!getStyleClass().contains("drop-target"))
                            getStyleClass().add("drop-target");
                        event.consume();
                    }
                });
                setOnDragExited(event -> getStyleClass().remove("drop-target"));
                setOnDragDropped(event -> {
                    getStyleClass().remove("drop-target");

                    final var group = dropGroup(event.getDragboard(), getItem());
                    if (group == NOT_A_TARGET)
                        return;

                    final var source = dragged(event.getDragboard());
                    event.setDropCompleted(edits.setParent(source.kind(), source.index(), group));
                    event.consume();
                });
            }
        });
        tree.setContextMenu(createContextMenu());

        tree.getSelectionModel().selectedItemProperty().addListener((observable, was, is) -> {
            if (rebuilding)
                return;

            final var item = is == null ? null : is.getValue();
            EventUtil.post(new OutlineSelectedEvent(item));

            if (item != null && item.kind() != OutlineKind.Category)
                EventUtil.post(new StatusEvent("%s `%s` selected", item.kind(), item.name()));
        });

        filter.textProperty().addListener((observable, was, is) -> rebuild());
        tree.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles() && !event.getDragboard().getFiles().isEmpty() && placement.isPlaceable(event.getDragboard().getFiles().getFirst().toPath()))
                event.acceptTransferModes(TransferMode.COPY);

            event.consume();
        });
        tree.setOnDragDropped(event -> {
            final var accepted = event.getDragboard().hasFiles() && !event.getDragboard().getFiles().isEmpty()
                    && placement.place(event.getDragboard().getFiles().getFirst().toPath(), null, null);

            event.setDropCompleted(accepted);
            event.consume();
        });
        tree.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2)
                selection.focusSelection();
        });
    }

    /** The place that a drop on an item of the tree is not accepted at */
    private static final int NOT_A_TARGET = Integer.MIN_VALUE;

    /** What a drag carries, null when it is not a thing of the tree */
    private GroupTreeUtil.Member dragged(final Dragboard board) {
        if (!board.hasString() || !board.getString().startsWith(DRAG_PREFIX))
            return null;

        final var parts = board.getString().substring(DRAG_PREFIX.length()).split(":");
        try {
            return new GroupTreeUtil.Member(OutlineKind.valueOf(parts[0]), Integer.parseInt(parts[1]));
        } catch (final IllegalArgumentException | ArrayIndexOutOfBoundsException exception) {
            return null;
        }
    }

    /**
     * The group that a thing that is dropped on an item goes to: the group itself, the scene itself (-1) for the scene and the categories,
     * the group of the thing for a thing. {@link #NOT_A_TARGET} when it can't go there: the item is not a place for it, or the thing is
     * there already, or a group would be put in itself.
     */
    private int dropGroup(final Dragboard board, final OutlineItem target) {
        final var source = dragged(board);
        final var document = edits.getDocument();
        if (source == null || target == null || document == null || source.index() >= document.count(source.kind()))
            return NOT_A_TARGET;

        final var group = switch (target.kind()) {
            case Group -> target.index();
            case Scene, Category -> -1;
            case Setting -> NOT_A_TARGET;
            default -> target.isThing() ? GroupTreeUtil.groupOf(document, target.kind(), target.index()) : NOT_A_TARGET;
        };

        if (group == NOT_A_TARGET || !GroupTreeUtil.canPut(document, source.kind(), source.index(), group))
            return NOT_A_TARGET;

        return GroupTreeUtil.groupOf(document, source.kind(), source.index()) == group ? NOT_A_TARGET : group;
    }

    private ContextMenu createContextMenu() {
        final var group = new MenuItem("Group");
        group.setOnAction(event -> chosenThing().ifPresent(item -> edits.groupSelection(item.kind(), item.index())));

        final var ungroup = new MenuItem("Ungroup");
        ungroup.setOnAction(event -> chosenThing().filter(item -> item.kind() == OutlineKind.Group).ifPresent(item -> edits.ungroup(item.index())));

        final var create = new MenuItem("Create Group");
        create.setOnAction(event -> edits.createGroup(new org.joml.Vector3f(0.f)));

        final var duplicate = new MenuItem("Duplicate");
        duplicate.setOnAction(event -> chosenThing().ifPresent(item -> edits.duplicate(item.kind(), item.index())));

        final var delete = new MenuItem("Delete");
        delete.setOnAction(event -> chosenThing().ifPresent(item -> edits.delete(item.kind(), item.index())));

        final var menu = new ContextMenu(create, group, ungroup, new SeparatorMenuItem(), duplicate, delete);
        menu.setOnShowing(event -> {
            final var item = chosenThing();
            group.setDisable(item.isEmpty());
            ungroup.setDisable(item.filter(chosen -> chosen.kind() == OutlineKind.Group).isEmpty());
            duplicate.setDisable(item.isEmpty());
            delete.setDisable(item.isEmpty());
        });

        return menu;
    }

    /** The thing of the scene that is chosen in the tree, empty when what is chosen is not one */
    private java.util.Optional<OutlineItem> chosenThing() {
        final var chosen = tree.getSelectionModel().getSelectedItem();
        return chosen == null ? java.util.Optional.empty() : java.util.Optional.of(chosen.getValue()).filter(item -> item.isThing() && GroupTreeUtil.KINDS.contains(item.kind()));
    }

    /** The viewport chose a thing: its item is chosen here too, and shown */
    @Subscribe
    public void onSelectionRequested(final OutlineSelectionRequestEvent event) {
        final var found = event.item() == null || tree.getRoot() == null ? null : find(tree.getRoot(), event.item());
        if (found == null) {
            tree.getSelectionModel().clearSelection();
            return;
        }

        tree.getSelectionModel().select(found);
        tree.scrollTo(tree.getRow(found));
    }

    /** The scene was changed: the tree shows it, and the thing that was chosen is chosen again (by its place in the file: its name may be new) */
    @Subscribe
    public void onSceneChanged(final SceneChangedEvent event) {
        final var chosen = tree.getSelectionModel().getSelectedItem() == null ? null : tree.getSelectionModel().getSelectedItem().getValue();
        outline = event.outline();

        rebuilding = true;
        try {
            rebuild();

            final var found = chosen == null ? null : findAgain(tree.getRoot(), chosen);
            if (found != null)
                tree.getSelectionModel().select(found);
        } finally {
            rebuilding = false;
        }
    }

    private TreeItem<OutlineItem> findAgain(final TreeItem<OutlineItem> node, final OutlineItem chosen) {
        if (node == null)
            return null;

        final var value = node.getValue();
        if (value.kind() == chosen.kind() && (chosen.isThing() ? value.index() == chosen.index() : value.name().equals(chosen.name())))
            return node;

        for (final var child : node.getChildren()) {
            final var found = findAgain(child, chosen);
            if (found != null)
                return found;
        }

        return null;
    }

    @Subscribe
    public void onSceneOpened(final SceneOpenedEvent event) {
        outline = event.outline();
        filter.clear();
        rebuild();
    }

    private TreeItem<OutlineItem> find(final TreeItem<OutlineItem> node, final OutlineItem item) {
        if (node.getValue() == item)
            return node;

        for (final var child : node.getChildren()) {
            final var found = find(child, item);
            if (found != null)
                return found;
        }

        return null;
    }

    private void rebuild() {
        if (outline == null)
            return;

        final var item = convert(outline, filter.getText() == null ? "" : filter.getText().trim().toLowerCase(Locale.ROOT));
        tree.setRoot(item);
        tree.getSelectionModel().clearSelection();
    }

    /** The tree item of a node, null when nothing of it matches the filter: a category stays while one of its things does */
    private TreeItem<OutlineItem> convert(final OutlineNode node, final String text) {
        final var matches = text.isEmpty()
                || node.item().name().toLowerCase(Locale.ROOT).contains(text)
                || node.item().detail().toLowerCase(Locale.ROOT).contains(text);

        final var item = new TreeItem<>(node.item());
        for (final var child : node.children()) {
            final var converted = convert(child, matches && node.item().kind() == OutlineKind.Category ? "" : text);
            if (converted != null)
                item.getChildren().add(converted);
        }

        if (!matches && item.getChildren().isEmpty())
            return null;

        // A group that was folded stays folded when the tree is made again
        final var key = node.item().kind() == OutlineKind.Group ? node.item().name() : null;
        item.setExpanded(key == null || !folded.contains(key) || !text.isEmpty());
        if (key != null)
            item.expandedProperty().addListener((observable, was, is) -> {
                if (is)
                    folded.remove(key);
                else
                    folded.add(key);
            });

        return item;
    }
}
