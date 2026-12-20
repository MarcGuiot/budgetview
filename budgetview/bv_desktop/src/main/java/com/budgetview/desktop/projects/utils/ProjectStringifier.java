package com.budgetview.desktop.projects.utils;

import com.budgetview.model.Project;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.core.model.utils.GlobUtils;

import java.util.Comparator;

public class ProjectStringifier implements GlobStringifier {
  public String toString(Glob glob, GlobRepository repository) {
    return GlobUtils.safeGet(glob, Project.NAME);
  }

  public Comparator<Glob> getComparator(GlobRepository repository) {
    return ProjectComparator.current(repository);
  }
}
