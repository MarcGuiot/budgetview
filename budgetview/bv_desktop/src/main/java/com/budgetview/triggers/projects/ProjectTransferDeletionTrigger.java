package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.model.ProjectItem;
import com.budgetview.model.ProjectTransfer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import java.util.Set;

public class ProjectTransferDeletionTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(ProjectItem.TYPE,  new DefaultFieldValuesChangeSetVisitor() {
      public void visitDeletion(Key projectItemKey, FieldValues values) throws Exception {
        Key projectTransferKey = KeyBuilder.create(ProjectTransfer.TYPE, projectItemKey.get(ProjectItem.ID));
        Glob transfer = repository.find(projectTransferKey);
        if (transfer != null) {
          repository.delete(transfer);
        }
      }
    });
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(ProjectTransfer.TYPE)) {
      for (Glob transfer : repository.getAll(ProjectTransfer.TYPE)) {
        if (repository.findLinkTarget(transfer, ProjectTransfer.PROJECT_ITEM_LINK) == null) {
          repository.delete(transfer);
        }
      }
    }
  }
}
