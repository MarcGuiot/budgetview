package com.budgetview.desktop.bank.actions;

import com.budgetview.desktop.components.dialogs.ConfirmationDialog;
import com.budgetview.desktop.components.dialogs.MessageDialog;
import com.budgetview.desktop.components.dialogs.MessageType;
import com.budgetview.model.Account;
import com.budgetview.model.Bank;
import com.budgetview.model.BankEntity;
import com.budgetview.utils.Lang;
import org.globsframework.gui.actions.SingleSelectionAction;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import java.awt.*;
import java.util.Collections;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.*;

public class DeleteBankAction extends SingleSelectionAction {
  private Window owner;
  private Set<Integer> excludedAccountIds = Collections.EMPTY_SET;

  public DeleteBankAction(Window owner, GlobRepository repository, Directory directory) {
    super(Lang.get("bank.delete.action"), Bank.TYPE, isTrue(Bank.USER_CREATED), repository, directory);
    this.owner = owner;
  }

  public void setExcludedAccounts(Set<Integer> excludedAccountIds) {
    this.excludedAccountIds = excludedAccountIds;
  }

  protected void process(final Glob bank, final GlobRepository repository, Directory directory) {
    GlobList accounts = GlobList.of(repository.findLinkedTo(bank, Account.BANK_LINK));
    accounts.filterSelf(not(fieldIn(Account.ID,  excludedAccountIds)), repository);
    if (accounts.size() > 0) {
      MessageDialog.show("bank.delete.title",
                         MessageType.INFO, owner, directory,
                         "bank.delete.used", accounts.get(0).get(Account.NAME));
      return;
    }

    ConfirmationDialog confirmationDialog =
      new ConfirmationDialog("bank.delete.title", Lang.get("bank.delete.confirm"), owner, directory) {
        protected void processOk() {
          try {
            repository.startChangeSet();
            repository.delete(BankEntity.TYPE, linkedTo(bank, BankEntity.BANK_LINK));
            repository.delete(bank);
          }
          finally {
            repository.completeChangeSet();
          }
        }
      };
    confirmationDialog.show();
  }
}
