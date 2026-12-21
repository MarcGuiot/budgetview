package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import com.budgetview.desktop.model.SeriesStat;
import com.budgetview.desktop.model.SeriesType;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import java.util.HashSet;
import java.util.Set;

import static com.budgetview.desktop.model.SeriesStat.isSummaryForGroup;
import static com.budgetview.desktop.model.SeriesStat.isSummaryForSeries;
import static org.globsframework.core.model.utils.GlobMatchers.*;

public class SeriesStatForGroupsTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {

    final Set<Integer> groupIds = new HashSet<Integer>();

    changeSet.safeAccept(SeriesStat.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
        addToChangedGroupsIfNeeded(key, values);
      }

      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
        addToChangedGroupsIfNeeded(key, values);
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        addToChangedGroupsIfNeeded(key, previousValues);
      }

      protected void addToChangedGroupsIfNeeded(Key seriesStatKey, FieldValues values) {
        if (isSummaryForGroup(seriesStatKey.asFieldValues())) {
          return;
        }
        Glob series = SeriesStat.findSeries(values, repository);
        if ((series == null) || (series.get(Series.GROUP) == null)) {
          return;
        }
        groupIds.add(series.get(Series.GROUP));
      }
    });

    changeSet.safeAccept(Series.TYPE, new DefaultFieldValuesChangeSetVisitor() {
      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
        if (values.contains(Series.GROUP)) {
          Integer groupId = values.get(Series.GROUP);
          addGroup(groupId);
          Integer previousGroupId = values.getPrevious(Series.GROUP);
          addGroup(previousGroupId);
        }
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        addGroup(previousValues.get(Series.GROUP));
      }

      protected void addGroup(Integer groupId) {
        if (groupId != null) {
          groupIds.add(groupId);
        }
      }
    });

    changeSet.safeAccept(SeriesGroup.TYPE, new DefaultFieldValuesChangeSetVisitor() {
      public void visitDeletion(Key key, FieldValues values) throws Exception {
        Integer groupId = key.get(SeriesGroup.ID);
        groupIds.remove(groupId);
        repository.delete(SeriesStat.TYPE,
                          and(fieldEquals(SeriesStat.TARGET, groupId),
                              fieldEquals(SeriesStat.TARGET_TYPE, SeriesType.SERIES_GROUP.getId())));
      }
    });

    updateAll(groupIds, repository);
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(SeriesStat.TYPE)) {
      repository.delete(SeriesStat.TYPE, isSummaryForGroup());
      updateAll(GlobList.of(repository.getAll(SeriesGroup.TYPE)).getValueSet(SeriesGroup.ID), repository);
    }
  }

  protected void updateAll(Set<Integer> groupIds, GlobRepository repository) {
    for (Integer groupId : groupIds) {
      updateStatForGroup(groupId, repository);
    }
  }

  private void updateStatForGroup(Integer groupId, GlobRepository repository) {

    Set<Integer> seriesIds = GlobList.of(repository.getAll(Series.TYPE, fieldEquals(Series.GROUP, groupId))).getValueSet(Series.ID);
    GlobList seriesStatList = GlobList.of(repository.getAll(SeriesStat.TYPE, and(isSummaryForSeries(), fieldIn(SeriesStat.TARGET, seriesIds))));

    for (Integer monthId : seriesStatList.getValueSet(SeriesStat.MONTH)) {
      FieldValuesBuilder values = new FieldValuesBuilder();
      values.set(SeriesStat.ACTIVE, false);

      for (Integer seriesId : seriesIds) {
        Glob seriesStat = SeriesStat.findSummaryForSeries(seriesId, monthId, repository);
        if (seriesStat != null && seriesStat.isTrue(SeriesStat.ACTIVE)) {
          values.set(SeriesStat.ACTIVE, true);
          values.add(SeriesStat.PLANNED_AMOUNT, seriesStat.get(SeriesStat.PLANNED_AMOUNT));
          values.add(SeriesStat.ACTUAL_AMOUNT, seriesStat.get(SeriesStat.ACTUAL_AMOUNT));
          values.add(SeriesStat.OVERRUN_AMOUNT, seriesStat.get(SeriesStat.OVERRUN_AMOUNT));
          values.add(SeriesStat.REMAINING_AMOUNT, seriesStat.get(SeriesStat.REMAINING_AMOUNT));
          values.add(SeriesStat.SUMMARY_AMOUNT, seriesStat.get(SeriesStat.SUMMARY_AMOUNT));
        }
      }

      Key key = SeriesStat.keyForGroupSummary(groupId, monthId);
      if (repository.contains(key)) {
        repository.delete(key);
      }
      repository.findOrCreate(key);
      repository.update(key, values.toArray());
    }
  }
}
