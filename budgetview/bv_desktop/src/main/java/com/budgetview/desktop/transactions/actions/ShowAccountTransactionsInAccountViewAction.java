package com.budgetview.desktop.transactions.actions;

import org.globsframework.model.GlobList;
import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import com.budgetview.desktop.card.NavigationService;
import com.budgetview.model.Account;
import com.budgetview.utils.Lang;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.Set;

public class ShowAccountTransactionsInAccountViewAction extends AbstractAction {

  private Set<Key> accounts;
  private Directory directory;

  public ShowAccountTransactionsInAccountViewAction(Predicate<Glob> matcher, GlobRepository repository, Directory directory) {
    super(Lang.get("showTransactionsInAccountViewAction.text"));
    this.accounts = GlobList.of(repository.getAll(Account.TYPE, matcher)).getKeySet();
    this.directory = directory;
  }

  public void actionPerformed(ActionEvent actionEvent) {
    directory.get(NavigationService.class).gotoDataForAccounts(accounts);
  }
}
