package com.budgetview.desktop.accounts;

import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import com.budgetview.desktop.model.BudgetStat;
import com.budgetview.desktop.signpost.SignpostService;
import com.budgetview.model.Account;
import com.budgetview.shared.model.AccountType;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.ChangeSet;
import org.globsframework.core.model.ChangeSetListener;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.*;

public class MainAccountViewPanel extends AccountViewPanel {

  public static final String HEADER_ID = "accountViewPanel.main.header";

  public MainAccountViewPanel(final GlobRepository repository, final Directory directory) {
    super(repository, directory, createMatcher(), AccountType.MAIN, Account.MAIN_SUMMARY_ACCOUNT_ID);

    repository.addChangeListener(new ChangeSetListener() {
      public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        if (changeSet.containsChanges(BudgetStat.TYPE)) {
          updateEstimatedPosition();
        }
      }

      public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
        if (changedTypes.contains(BudgetStat.TYPE)) {
          updateEstimatedPosition();
        }
      }
    });
  }

  public void registerSignpost() {
    directory.get(SignpostService.class).registerComponent(HEADER_ID, header);
  }

  private static Predicate<Glob> createMatcher() {
    return and(fieldEquals(Account.ACCOUNT_TYPE, AccountType.MAIN.getId()),
               not(fieldEquals(Account.ID, Account.MAIN_SUMMARY_ACCOUNT_ID)),
               not(fieldEquals(Account.ID, Account.ALL_SUMMARY_ACCOUNT_ID)));
  }

  protected AccountType getAccountType() {
    return AccountType.MAIN;
  }
}
