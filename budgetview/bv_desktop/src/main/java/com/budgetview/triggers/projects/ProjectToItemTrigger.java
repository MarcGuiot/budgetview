package com.budgetview.triggers.projects;

import org.globsframework.model.*;
import com.budgetview.model.Project;
import com.budgetview.model.ProjectItem;
import org.globsframework.core.model.*;
import org.globsframework.core.model.utils.DefaultChangeSetVisitor;

import static org.globsframework.core.model.utils.GlobMatchers.linkedTo;

public class ProjectToItemTrigger extends AbstractChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Project.TYPE, new DefaultChangeSetVisitor() {
      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        repository.delete(ProjectItem.TYPE, linkedTo(key, ProjectItem.PROJECT));
      }
    });
  }
}
