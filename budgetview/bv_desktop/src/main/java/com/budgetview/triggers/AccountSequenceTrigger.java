package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.desktop.accounts.utils.AutomaticAccountComparator;
import com.budgetview.model.Account;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import java.util.Set;

public class AccountSequenceTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    if (changeSet.containsChanges(Account.TYPE)) {
      changeSet.safeAccept(Account.TYPE, new DefaultFieldValuesChangeSetVisitor() {
        public void visitCreation(Key key, FieldValues values) throws Exception {
          Integer max = GlobList.of(repository.getAll(Account.TYPE)).getMaxValue(Account.SEQUENCE);
          if (max == null) {
            max = 0;
          }
          repository.update(key, Account.SEQUENCE, max + 1);
        }

        public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {

        }

        public void visitDeletion(Key key, FieldValues previousValues) throws Exception {

        }

        public void complete() {

        }
      });
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
  }

  public static void resetSequence(GlobRepository repository) {
    int sequence = 0;
    for (Glob account : GlobList.of(repository.getAll(Account.TYPE)).sortSelf(new AutomaticAccountComparator())) {
      repository.update(account.getKey(), Account.SEQUENCE, sequence++);
    }
  }
}
