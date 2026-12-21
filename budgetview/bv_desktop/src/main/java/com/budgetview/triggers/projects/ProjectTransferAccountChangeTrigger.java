package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.model.Account;
import com.budgetview.model.ProjectItem;
import com.budgetview.model.ProjectTransfer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.core.model.utils.GlobUtils;

import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.fieldIn;
import static org.globsframework.core.model.utils.GlobMatchers.or;

public class ProjectTransferAccountChangeTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
    if (!changeSet.containsChanges(Account.TYPE)) {
      return;
    }

    Set<Integer> accountIds = new HashSet<Integer>();
    accountIds.addAll(GlobUtils.getValues(changeSet.getDeleted(Account.TYPE), Account.ID));
    accountIds.addAll(GlobUtils.getValues(changeSet.getUpdated(Account.ACCOUNT_TYPE), Account.ID));
    for (Glob transfer : repository.getAll(ProjectTransfer.TYPE,
                                           or(fieldIn(ProjectTransfer.FROM_ACCOUNT, accountIds),
                                              fieldIn(ProjectTransfer.TO_ACCOUNT, accountIds)))) {
      update(transfer, repository);
    }
  }

  private void update(Glob transfer, GlobRepository repository) {
    Key fromAccountKey = KeyBuilder.create(Account.TYPE, transfer.get(ProjectTransfer.FROM_ACCOUNT));
    Key toAccountKey = KeyBuilder.create(Account.TYPE, transfer.get(ProjectTransfer.TO_ACCOUNT));

    if (!repository.contains(fromAccountKey) || !repository.contains(toAccountKey)) {
      deleteTransfer(transfer, repository);
      return;
    }

    if (!Account.isSavings(repository.get(fromAccountKey)) &&
        !Account.isSavings(repository.get(toAccountKey))) {
      deleteTransfer(transfer, repository);
      return;
    }
  }

  private void deleteTransfer(Glob transfer, GlobRepository repository) {
    repository.delete(KeyBuilder.create(ProjectItem.TYPE, transfer.get(ProjectTransfer.PROJECT_ITEM)));
    repository.delete(transfer);
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
  }
}
