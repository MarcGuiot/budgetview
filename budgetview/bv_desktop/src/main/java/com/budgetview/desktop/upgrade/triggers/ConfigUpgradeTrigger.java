package com.budgetview.desktop.upgrade.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import com.budgetview.desktop.upgrade.UpgradeService;
import com.budgetview.model.Account;
import com.budgetview.model.AppVersionInformation;
import com.budgetview.model.UserVersionInformation;
import org.globsframework.core.model.*;
import org.globsframework.core.directory.Directory;

public class ConfigUpgradeTrigger extends AbstractChangeSetListener {
  private Directory directory;

  public ConfigUpgradeTrigger(Directory directory) {
    this.directory = directory;
  }

  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    if (changeSet.containsChanges(UserVersionInformation.KEY) ||
        changeSet.containsChanges(AppVersionInformation.KEY)) {
      Glob appVersion = repository.find(AppVersionInformation.KEY);
      Glob userVersion = repository.find(UserVersionInformation.KEY);
      if (appVersion == null || userVersion == null) {
        return;
      }
      if (userVersion.get(UserVersionInformation.CURRENT_BANK_CONFIG_VERSION)
          < (appVersion.get(AppVersionInformation.LATEST_BANK_CONFIG_SOFTWARE_VERSION))) {
        directory.get(UpgradeService.class).upgradeBankData(repository, appVersion);
      }
    }
    changeSet.safeAccept(Account.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
      }

      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
        if (values.contains(Account.BANK)) {
          directory.get(UpgradeService.class).updateOperations(repository, repository.get(key));
        }
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
      }
    });
  }
}
