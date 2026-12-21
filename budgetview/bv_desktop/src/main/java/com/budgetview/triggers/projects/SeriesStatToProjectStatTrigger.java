package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.desktop.model.ProjectStat;
import com.budgetview.desktop.model.SeriesStat;
import com.budgetview.desktop.model.SeriesType;
import com.budgetview.model.Project;
import com.budgetview.model.Series;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;

import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;

public class SeriesStatToProjectStatTrigger implements ChangeSetListener {

  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    if (changeSet.containsChanges(SeriesStat.TYPE)) {
      updateAll(changeSet.getChanged(SeriesStat.TYPE), repository);
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(Project.TYPE) || changedTypes.contains(SeriesStat.TYPE)) {
      for (Glob project : repository.getAll(Project.TYPE)) {
        update(project, repository);
      }
    }
  }

  private void updateAll(Set<Key> modifiedStats, GlobRepository repository) {
    Set<Integer> seriesIds = new HashSet<Integer>();
    for (Key modifiedStat : modifiedStats) {
      if (SeriesType.SERIES.equals(SeriesType.get(modifiedStat.get(SeriesStat.TARGET_TYPE)))) {
        seriesIds.add(modifiedStat.get(SeriesStat.TARGET));
      }
    }
    for (Integer seriesId : seriesIds) {
      Glob series = repository.find(KeyBuilder.create(Series.TYPE, seriesId));
      if (series != null) {
        Glob project = Project.findProject(series, repository);
        if (project != null) {
          update(project, repository);
        }
      }
    }
  }

  private void update(Glob project, GlobRepository repository) {
    double actual = 0;
    for (Integer seriesId : Project.getSeriesIds(project, repository)) {
      for (Glob seriesStat : SeriesStat.getAllSummaryMonths(seriesId, SeriesType.SERIES, repository)) {
        Double statActual = seriesStat.get(SeriesStat.ACTUAL_AMOUNT);
        if (statActual != null) {
          actual += statActual;
        }
      }

      Glob projectStat = repository.findOrCreate(KeyBuilder.create(ProjectStat.TYPE, project.get(Project.ID)));
      repository.update(projectStat.getKey(),
                        value(ProjectStat.ACTUAL_AMOUNT, actual));

    }
  }
}
