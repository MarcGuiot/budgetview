package com.budgetview.desktop.utils.datacheck.check;

import org.globsframework.model.GlobList;
import com.budgetview.desktop.utils.datacheck.DataCheckReport;
import com.budgetview.model.Project;
import com.budgetview.model.ProjectItem;
import com.budgetview.triggers.projects.ProjectToSeriesGroupTrigger;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import static com.budgetview.model.ProjectItemType.isExpenses;

public class ProjectCheck {
  public static void allProjectsHaveSeriesGroup(GlobRepository repository, DataCheckReport report) {
    for (Glob project : GlobList.of(repository.getAll(ProjectItem.TYPE, isExpenses())).getTargets(ProjectItem.PROJECT_LINK, repository)) {
      if (repository.findLinkTarget(project, Project.SERIES_GROUP_LINK) == null) {
        report.addFix("Missing SeriesGroup for project with expense items, creating it", Project.toString(project));
        ProjectToSeriesGroupTrigger.createGroup(project, repository);
      }
    }
  }
}
