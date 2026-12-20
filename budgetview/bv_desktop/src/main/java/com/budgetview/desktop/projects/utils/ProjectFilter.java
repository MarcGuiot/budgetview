package com.budgetview.desktop.projects.utils;

import org.globsframework.support.LinkMatchers;
import org.globsframework.model.GlobList;
import java.util.function.Predicate;
import com.budgetview.model.ProjectItem;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import java.util.SortedSet;

import static org.globsframework.core.model.utils.GlobMatchers.linkedTo;

public class ProjectFilter implements Predicate<Glob> {

  private Integer firstMonth;
  private Integer currentMonth;
  private final GlobRepository repository;

  public ProjectFilter(SortedSet<Integer> selectedMonths, Integer currentMonth, GlobRepository repository) {
    this.repository = repository;
    this.currentMonth = currentMonth;
    if (!selectedMonths.isEmpty()) {
      firstMonth = selectedMonths.first();
    }
  }

  public boolean test(Glob project) {
    if ((project == null) || (firstMonth == null) || (currentMonth == null)) {
      return false;
    }

    Integer lastItemMonth =
      GlobList.of(repository.getAll(ProjectItem.TYPE, LinkMatchers.linkedTo(project.getKey(), ProjectItem.PROJECT_LINK)))
        .getSortedSet(ProjectItem.FIRST_MONTH)
        .last();

    return (lastItemMonth >= currentMonth) || (lastItemMonth >= firstMonth);
  }
}
