package org.globsframework.gui;

import org.globsframework.gui.utils.GlobSelectionBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.ReadOnlyGlobRepository;
import org.globsframework.support.GlobExistence;
import org.globsframework.core.utils.Utils;
import org.globsframework.utils.collections.CopyOnWriteMultiMap;
import org.globsframework.core.utils.collections.MultiMap;
import org.globsframework.core.utils.exceptions.InvalidParameter;
import org.globsframework.core.utils.exceptions.InvalidState;

import java.util.*;

public class SelectionService {
  private MultiMap<GlobType, GlobSelectionListener> listenersByType =
    new CopyOnWriteMultiMap<GlobType, GlobSelectionListener>();
  private Map<GlobType, GlobList> currentSelections = new HashMap<GlobType, GlobList>();
  private Set<ReadOnlyGlobRepository> trackedRepositories =
    Collections.newSetFromMap(new WeakHashMap<ReadOnlyGlobRepository, Boolean>());
  private Map<Glob, ReadOnlyGlobRepository> origins = new IdentityHashMap<Glob, ReadOnlyGlobRepository>();

  public void addListener(final GlobSelectionListener listener, GlobType type, GlobType... types) {
    for (GlobType globType : Utils.list(type, types)) {
      if (listenersByType.get(globType).contains(listener)) {
        throw new InvalidParameter(listener + " already registered");
      }
      listenersByType.put(globType, listener);
    }
  }

  public void addListener(final GlobSelectionListener listener, GlobType[] types) {
    for (GlobType globType : types) {
      if (listenersByType.get(globType).contains(listener)) {
        throw new InvalidParameter(listener + " already registered");
      }
      listenersByType.put(globType, listener);
    }
  }

  public void removeListener(GlobSelectionListener listener) {
    listenersByType.removeValue(listener);
  }

  public void select(Glob glob) {
    if (glob == null) {
      throw new InvalidParameter("Glob must be non null. Use clear(GlobType) to clear the selection.");
    }
    select(Collections.singletonList(glob), glob.getType());
  }

  public void select(Collection<Glob> globs, GlobType type) {
    GlobSelection selection = GlobSelectionBuilder.create(globs, type);
    store(type, selection.getAll(type));

    List<GlobSelectionListener> listeners = listenersByType.get(type);
    for (GlobSelectionListener listener : listeners) {
      listener.selectionUpdated(selection);
    }
  }

  public void select(GlobSelection selection) {
    GlobType[] globTypes = selection.getRelevantTypes();
    for (GlobType type : globTypes) {
      store(type, selection.getAll(type));
    }
    Set<GlobSelectionListener> called = new HashSet<GlobSelectionListener>();
    for (GlobType type : globTypes) {
      for (GlobSelectionListener listener : listenersByType.get(type)) {
        if (!called.contains(listener)) {
          listener.selectionUpdated(selection);
          called.add(listener);
        }
      }
    }
  }

  public GlobList getSelection(GlobType globType) {
    GlobList globList = currentSelections.get(globType);
    if (globList == null) {
      return GlobList.EMPTY;
    }
    GlobList list = new GlobList(globList.size());
    for (Glob glob : globList) {
      ReadOnlyGlobRepository origin = origins.get(glob);
      if (origin == null || !Boolean.FALSE.equals(isHeldBy(glob, origin))) {
        list.add(glob);
      }
    }
    return list;
  }

  /**
   * Les Globs sélectionnés depuis ce repository disparaissent de getSelection dès qu'il les supprime, même
   * au milieu d'un changeset. Remplace le filtrage par Glob.exists(), absent du Globs public (un Glob
   * supprimé n'y est pas marqué). Un service peut suivre plusieurs repositories ; un Glob qui ne vient
   * d'aucun repository suivi est toujours rendu. Les vues suivent leur repository d'elles-mêmes ; les
   * repositories suivis ne sont retenus que faiblement (ceux des dialogues fermés partent avec eux).
   */
  public void track(ReadOnlyGlobRepository repository) {
    trackedRepositories.add(repository);
  }

  private void store(GlobType type, GlobList globs) {
    GlobList previous = currentSelections.put(type, globs);
    if (previous != null) {
      for (Glob glob : previous) {
        origins.remove(glob);
      }
    }
    for (Glob glob : globs) {
      for (Iterator<ReadOnlyGlobRepository> iterator = trackedRepositories.iterator(); iterator.hasNext(); ) {
        ReadOnlyGlobRepository repository = iterator.next();
        Boolean held = isHeldBy(glob, repository);
        if (held == null) {
          iterator.remove();
        }
        else if (held) {
          origins.put(glob, repository);
          break;
        }
      }
    }
  }

  /**
   * Null si le repository ne répond plus : un LocalGlobRepository disposé (dialogue fermé) lève InvalidState.
   * Un Glob qui en venait reste alors sélectionné, comme avec l'ancien Glob.exists().
   */
  private static Boolean isHeldBy(Glob glob, ReadOnlyGlobRepository repository) {
    try {
      return GlobExistence.exists(glob, repository);
    }
    catch (InvalidState e) {
      return null;
    }
  }

  public void clear(GlobType type) {
    select(Collections.<Glob>emptyList(), type);
  }

  public void clearAll() {
    for (GlobType type : currentSelections.keySet()) {
      clear(type);
    }
  }

  public void listenTo(SelectionService selectionService, final GlobType type) {
    selectionService.addListener(new GlobSelectionListener() {
      public void selectionUpdated(GlobSelection selection) {
         select(selection.getAll(type), type);
      }
    }, type);
  }
}
