package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.model.Account;
import com.budgetview.model.ProjectAccountGraph;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import java.util.Set;

public class ProjectAccountGraphTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Account.TYPE, new DefaultFieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
        repository.findOrCreate(KeyBuilder.create(ProjectAccountGraph.TYPE, key.get(Account.ID)));
      }

      public void visitDeletion(Key key, FieldValues values) throws Exception {
        repository.delete(KeyBuilder.create(ProjectAccountGraph.TYPE, key.get(Account.ID)));
      }
    });
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
      if (changedTypes.contains(Account.TYPE)) {
        Set<Integer> accountIds = GlobList.of(repository.getAll(Account.TYPE)).getValueSet(Account.ID);
        accountIds.removeAll(GlobList.of(repository.getAll(ProjectAccountGraph.TYPE)).getValueSet(ProjectAccountGraph.ACCOUNT));
        for (Integer accountId : accountIds) {
          repository.findOrCreate(KeyBuilder.create(ProjectAccountGraph.TYPE, accountId));
        }
      }
  }
}
