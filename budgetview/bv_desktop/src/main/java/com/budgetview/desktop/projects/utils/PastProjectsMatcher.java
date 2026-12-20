package com.budgetview.desktop.projects.utils;

import com.budgetview.desktop.model.ProjectStat;
import com.budgetview.model.CurrentMonth;
import org.globsframework.model.Glob;
import org.globsframework.model.GlobRepository;
import org.globsframework.model.utils.GlobMatcher;

public class PastProjectsMatcher implements GlobMatcher {
  private final GlobRepository repository;

  public PastProjectsMatcher(GlobRepository repository) {
    this.repository = repository;
  }

  public boolean test(Glob stat) {
    Integer lastMonth = stat.get(ProjectStat.LAST_MONTH);
    return lastMonth != null && lastMonth < CurrentMonth.getCurrentMonth(repository);
  }
}
