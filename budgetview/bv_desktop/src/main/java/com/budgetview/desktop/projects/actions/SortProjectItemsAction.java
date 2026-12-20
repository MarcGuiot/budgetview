package com.budgetview.desktop.projects.actions;

import com.budgetview.model.Project;
import com.budgetview.utils.Lang;
import org.globsframework.gui.actions.SingleSelectionAction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.directory.Directory;

public class SortProjectItemsAction extends SingleSelectionAction {
  public SortProjectItemsAction(GlobRepository repository, Directory directory) {
    super(Lang.get("projectEdition.sortItems"), Project.TYPE, GlobMatchers.ALL, repository, directory);
  }

  protected void process(Glob project, GlobRepository repository, Directory directory) {
    repository.startChangeSet();
    try {
      Project.sortItems(project, repository);
    }
    finally {
      repository.completeChangeSet();
    }
  }
}
