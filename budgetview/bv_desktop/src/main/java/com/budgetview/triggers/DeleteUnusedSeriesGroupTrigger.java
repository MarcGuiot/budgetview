package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class DeleteUnusedSeriesGroupTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Series.TYPE, new DefaultFieldValuesChangeSetVisitor() {
      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
        if (values.contains(Series.GROUP)) {
          deleteGroupIfNeeded(values.getPrevious(Series.GROUP), repository);
        }
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        deleteGroupIfNeeded(previousValues.get(Series.GROUP), repository);
      }
    });
  }

  public static void deleteGroupIfNeeded(Integer previousGroupId, GlobRepository repository) {
    if ((previousGroupId != null) &&
        repository.contains(KeyBuilder.create(SeriesGroup.TYPE, previousGroupId)) &&
        !repository.contains(Series.TYPE, fieldEquals(Series.GROUP, previousGroupId))) {
      repository.delete(KeyBuilder.create(SeriesGroup.TYPE, previousGroupId));
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(Series.TYPE) || changedTypes.contains(SeriesGroup.TYPE)) {
      for (Glob group : repository.getAll(SeriesGroup.TYPE)) {
        deleteGroupIfNeeded(group.get(SeriesGroup.ID), repository);
      }
    }
  }
}
