package com.budgetview.desktop.series.view;

import java.util.function.Predicate;
import com.budgetview.desktop.components.expansion.ExpandableTable;
import com.budgetview.desktop.components.expansion.TableExpansionModel;
import org.globsframework.gui.GlobSelection;
import org.globsframework.gui.GlobSelectionListener;
import org.globsframework.gui.SelectionService;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.directory.Directory;

import org.globsframework.core.model.utils.GlobMatchers;

import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class SeriesExpansionModel extends TableExpansionModel {

  public SeriesExpansionModel(final GlobRepository repository, ExpandableTable table, Directory directory) {
    super(SeriesWrapper.TYPE, repository, directory, table);

    directory.get(SelectionService.class).addListener(new GlobSelectionListener() {
      public void selectionUpdated(GlobSelection selection) {
        GlobList wrappers = selection.getAll(SeriesWrapper.TYPE);
        for (Glob wrapper : wrappers) {
          if (SeriesWrapper.isSeries(wrapper)) {
            setExpanded(repository.findLinkTarget(wrapper, SeriesWrapper.PARENT_LINK));
          }
          else if (SeriesWrapper.isGroup(wrapper)) {
            setExpanded(repository.findLinkTarget(wrapper, SeriesWrapper.PARENT_LINK));
          }
          else if (SeriesWrapper.isSubSeries(wrapper)) {
            setExpanded(repository.findLinkTarget(wrapper, SeriesWrapper.PARENT_LINK));
          }
        }
      }
    }, SeriesWrapper.TYPE);
  }

  protected boolean hasChildren(Key key, Predicate<Glob> baseMatcher, GlobRepository repository) {
    return repository.contains(SeriesWrapper.TYPE,
                               GlobMatchers.and(fieldEquals(SeriesWrapper.PARENT, key.get(SeriesWrapper.ID)),
                                   baseMatcher));
  }

  public boolean isRoot(Glob wrapper) {
    return (wrapper.get(SeriesWrapper.PARENT) == null);
  }

  public boolean isParent(Glob wrapper) {
    return ((wrapper.get(SeriesWrapper.PARENT) == null) ||
            SeriesWrapperType.get(wrapper).equals(SeriesWrapperType.SERIES_GROUP) ||
            SeriesWrapperType.get(wrapper).equals(SeriesWrapperType.SERIES));
  }

  protected Key getParentKey(Glob glob) {
    Integer parentId = glob.get(SeriesWrapper.PARENT);
    if (parentId == null) {
      return null;
    }
    return KeyBuilder.create(SeriesWrapper.TYPE, parentId);
  }

  public boolean isExpansionAuthorized(Glob glob) {
    Integer id = glob.get(SeriesWrapper.ID);
    return !(SeriesWrapper.ALL_ID.equals(id)) && !(SeriesWrapper.UNCATEGORIZED_ID.equals(id));
  }

  public void setExpanded(Glob master) {
    if (isExpanded(master)) {
      return;
    }
    toggleExpansion(master, false);
  }
}
