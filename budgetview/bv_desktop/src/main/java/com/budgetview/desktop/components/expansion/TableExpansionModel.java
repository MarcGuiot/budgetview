package com.budgetview.desktop.components.expansion;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import java.util.function.Predicate;
import org.globsframework.gui.SelectionService;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.utils.DefaultChangeSetListener;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.directory.Directory;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public abstract class TableExpansionModel implements Predicate<Glob>, ChangeSetListener {
  private Map<Key, NodeState> nodeStatesMap = new HashMap<Key, NodeState>();
  private GlobRepository repository;
  private Directory directory;
  private ExpandableTable table;
  private GlobType type;
  private Predicate<Glob> baseMatcher = GlobMatchers.ALL;

  public TableExpansionModel(GlobType type, GlobRepository repository, Directory directory, ExpandableTable table) {
    this.repository = repository;
    this.directory = directory;
    this.table = table;
    repository.addChangeListener(this);
    this.type = type;
    updateNodeStates();
  }

  public void setBaseMatcher(Predicate<Glob> baseMatcher) {
    this.baseMatcher = baseMatcher;
  }

  public void completeInit() {
    repository.addChangeListener(new DefaultChangeSetListener() {
      public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        if (changeSet.containsCreationsOrDeletions(type)) {
          table.setFilter(TableExpansionModel.this);
        }
      }
    });
  }

  private Predicate<Glob> getMasterMatcher() {
    return new Predicate<Glob>() {
      public boolean test(Glob wrapper) {
        return isParent(wrapper);
      }
    };
  }

  protected abstract boolean hasChildren(Key key, Predicate<Glob> baseMatcher, GlobRepository repository);

  public abstract boolean isRoot(Glob glob);

  public abstract boolean isParent(Glob glob);

  protected abstract Key getParentKey(Glob glob);

  protected abstract boolean isExpansionAuthorized(Glob glob);

  private void updateNodeStates() {
    nodeStatesMap.clear();
    for (Glob master : repository.getAll(type, getMasterMatcher())) {
      Key key = master.getKey();
      setState(key,
               isExpansionAuthorized(master) && hasChildren(key, baseMatcher, repository),
               true);
    }
  }

  public void toggleExpansion(Glob glob, boolean selectIfNeeded) {
    if (!isExpandable(glob)) {
      return;
    }
    Key key = glob.getKey();

    if (selectIfNeeded) {
      SelectionService selectionService = directory.get(SelectionService.class);
      GlobList selection = selectionService.getSelection(glob.getType());
      if (!selection.contains(glob)) {
        selectionService.select(glob);
      }
    }

    NodeState state = getState(key);
    state.expanded = !state.expanded;
    table.setFilter(this);
  }

  public void expandAll() {
    setExpanded(true);
  }

  public void collapseAll() {
    setExpanded(false);
  }

  private void setExpanded(boolean expanded) {
    for (NodeState state : nodeStatesMap.values()) {
      state.expanded = expanded;
    }
    table.setFilter(this);
  }

  public boolean isExpanded(Glob glob) {
    if (!isParent(glob)) {
      return false;
    }
    return getState(glob.getKey()).expanded;
  }

  public boolean isExpandable(Glob glob) {
    return getState(glob.getKey()).expandable;
  }

  public boolean test(Glob glob) {
    if (!baseMatcher.test(glob)) {
      return false;
    }
    if (isRoot(glob)) {
      return true;
    }
    Key parentKey = getParentKey(glob);
    Glob parent = repository.get(parentKey);
    return test(parent) && getState(parentKey).expanded;
  }

  public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
    if (!changeSet.containsCreationsOrDeletions(type)) {
      return;
    }
    updateNodeStates();
    Set<Key> createdList = changeSet.getCreated(type);
    for (Key key : createdList) {
      Glob created = repository.get(key);
      Key master = getParentKey(created);
      if (master != null) {
        setState(master, isExpansionAuthorized(created), true);
      }
    }
    Set<Key> deletedList = changeSet.getDeleted(type);
    for (Key key : deletedList) {
      nodeStatesMap.remove(key);
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(type)) {
      updateNodeStates();
    }
  }

  private void setState(Key key, boolean expandable, boolean expanded) {
    getState(key).set(expandable, expanded);
  }

  private NodeState getState(Key key) {
    NodeState nodeState = nodeStatesMap.get(key);
    if (nodeState == null) {
      nodeState = new NodeState();
      nodeStatesMap.put(key, nodeState);
    }
    return nodeState;
  }

  private static class NodeState {
    boolean expandable;
    boolean expanded;

    public void set(boolean expandable, boolean expanded) {
      this.expandable = expandable;
      this.expanded = expanded;
    }
  }
}
