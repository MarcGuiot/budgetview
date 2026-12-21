package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import com.budgetview.desktop.model.ProjectItemStat;
import com.budgetview.desktop.model.SeriesStat;
import com.budgetview.model.ProjectItem;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;

import java.util.Set;

public class SeriesStatToProjectItemStatTrigger implements ChangeSetListener {

  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    if (!changeSet.containsChanges(SeriesStat.TYPE) && !changeSet.containsChanges(ProjectItem.TYPE)) {
      return;
    }

    changeSet.safeAccept(SeriesStat.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
        if (SeriesStat.isSummaryForSeries(key.asFieldValues())) {
          Glob seriesStat = repository.get(key);
          Double delta = seriesStat.get(SeriesStat.ACTUAL_AMOUNT, 0.00);
          updateTargetStat(key.get(SeriesStat.TARGET), delta, repository);
        }
      }

      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
        if (SeriesStat.isSummaryForSeries(key.asFieldValues()) && values.contains(SeriesStat.ACTUAL_AMOUNT)) {
          Double delta = values.get(SeriesStat.ACTUAL_AMOUNT, 0.00) - values.getPrevious(SeriesStat.ACTUAL_AMOUNT, 0.00);
          updateTargetStat(key.get(SeriesStat.TARGET), delta, repository);
        }
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        if (SeriesStat.isSummaryForSeries(key.asFieldValues())) {
          Double delta = -previousValues.get(SeriesStat.ACTUAL_AMOUNT, 0.00);
          updateTargetStat(key.get(SeriesStat.TARGET), delta, repository);
        }
      }
    });
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
  }

  private void updateTargetStat(Integer seriesId, Double delta, GlobRepository repository) {
    GlobList items = ProjectItem.getItemsForSeries(seriesId, repository);
    for (Glob projectItem : items) {
      Glob projectItemStat = repository.findOrCreate(KeyBuilder.create(ProjectItemStat.TYPE, projectItem.get(ProjectItem.ID)));
      Double actual = projectItemStat.get(ProjectItemStat.ACTUAL_AMOUNT);
      double newValue = actual + delta;
      repository.update(projectItemStat.getKey(),
                        ProjectItemStat.ACTUAL_AMOUNT,
                        newValue);
    }
  }
}
