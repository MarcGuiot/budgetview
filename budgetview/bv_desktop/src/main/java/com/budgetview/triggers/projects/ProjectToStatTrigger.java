package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.desktop.model.ProjectStat;
import com.budgetview.model.Project;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;

public class ProjectToStatTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Project.TYPE, new DefaultFieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
        repository.create(ProjectStat.TYPE,
                          value(ProjectStat.PROJECT, key.get(Project.ID)));
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        Key projectStatKey = KeyBuilder.create(ProjectStat.TYPE, previousValues.get(Project.ID));
        repository.delete(projectStatKey);
      }
    });
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(Project.TYPE)) {
      repository.deleteAll(ProjectStat.TYPE);
      for (Glob project : repository.getAll(Project.TYPE)) {
        repository.create(ProjectStat.TYPE,
                          value(ProjectStat.PROJECT, project.get(Project.ID)));
      }
    }
  }
}
