package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.model.Account;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.utils.DefaultChangeSetListener;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import static org.globsframework.core.model.FieldValue.value;

public class AccountGraphTrigger extends DefaultChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    if (changeSet.containsChanges(Account.TYPE)) {
      changeSet.safeAccept(Account.TYPE, new DefaultFieldValuesChangeSetVisitor() {
        public void visitCreation(Key key, FieldValues values) throws Exception {
          repository.update(key, value(Account.SHOW_CHART, Account.isMain(repository.get(key))));
        }

        public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
          if (values.contains(Account.ACCOUNT_TYPE)) {
            repository.update(key, value(Account.SHOW_CHART, Account.isMain(values)));
          }
        }
      });
    }
  }


}
