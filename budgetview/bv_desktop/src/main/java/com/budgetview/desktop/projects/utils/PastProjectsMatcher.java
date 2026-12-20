package com.budgetview.desktop.projects.utils;

import java.util.function.Predicate;
import com.budgetview.desktop.model.ProjectStat;
import com.budgetview.model.CurrentMonth;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

public class PastProjectsMatcher implements Predicate<Glob> {
  private final GlobRepository repository;

  public PastProjectsMatcher(GlobRepository repository) {
    this.repository = repository;
  }

  public boolean test(Glob stat) {
    Integer lastMonth = stat.get(ProjectStat.LAST_MONTH);
    return lastMonth != null && lastMonth < CurrentMonth.getCurrentMonth(repository);
  }
}
