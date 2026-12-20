package com.budgetview.desktop.transactions.actions;

import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import com.budgetview.desktop.card.NavigationService;
import com.budgetview.utils.Lang;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import java.util.Set;

public class ShowTransactionsInAccountViewAction extends AbstractShowTransactionsAction {

  public ShowTransactionsInAccountViewAction(Set<Integer> monthIds, Predicate<Glob> matcher, GlobRepository repository,
                                             Directory directory) {
    super(Lang.get("showTransactionsInAccountViewAction.text"),
          monthIds, matcher, repository, directory);
  }

  protected void doShow(GlobList transactions, NavigationService navigationService) {
    navigationService.gotoData(transactions);
  }
}
