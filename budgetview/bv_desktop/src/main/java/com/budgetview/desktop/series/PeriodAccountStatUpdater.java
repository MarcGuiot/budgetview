package com.budgetview.desktop.series;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import java.util.function.Predicate;
import com.budgetview.desktop.accounts.position.DailyAccountPositionComputer;
import com.budgetview.desktop.accounts.utils.AccountMatchers;
import com.budgetview.desktop.model.PeriodAccountStat;
import com.budgetview.desktop.transactions.utils.TransactionMatchers;
import com.budgetview.model.Account;
import com.budgetview.model.Month;
import com.budgetview.model.Transaction;
import org.globsframework.gui.GlobSelection;
import org.globsframework.gui.GlobSelectionListener;
import org.globsframework.gui.SelectionService;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.core.directory.Directory;

import java.util.Set;
import java.util.SortedSet;

import static org.globsframework.core.model.FieldValue.value;

public class PeriodAccountStatUpdater implements ChangeSetListener, GlobSelectionListener {

  private GlobRepository repository;
  private final SelectionService selectionService;

  public static void init(GlobRepository repository, Directory directory) {
    repository.addTrigger(new PeriodAccountStatUpdater(repository, directory));
  }

  public PeriodAccountStatUpdater(GlobRepository repository, Directory directory) {
    this.repository = repository;
    this.selectionService = directory.get(SelectionService.class);
    this.selectionService.addListener(this, Month.TYPE);
  }

  public void selectionUpdated(GlobSelection selection) {
    recomputeAll();
  }

  public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
    if (changeSet.containsCreationsOrDeletions(Month.TYPE)
        || changeSet.containsChanges(Transaction.TYPE)
        || changeSet.containsChanges(Account.TYPE)) {
      recomputeAll();
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(Transaction.TYPE) || changedTypes.contains(Month.TYPE) || changedTypes.contains(Account.TYPE)) {
      recomputeAll();
    }
  }

  private void recomputeAll() {

    repository.startChangeSet();
    try {
      repository.deleteAll(PeriodAccountStat.TYPE);
      final SortedSet<Integer> monthIds = selectionService.getSelection(Month.TYPE).getSortedSet(Month.ID);
      if (!monthIds.isEmpty()) {
        for (Glob account : repository.getAll(Account.TYPE, AccountMatchers.activeUserCreatedMainAccounts(monthIds))) {
          Integer accountId = account.get(Account.ID);
          Glob stat = repository.findOrCreate(KeyBuilder.create(PeriodAccountStat.TYPE, accountId));
          computeAccountStat(stat.getKey(), accountId, monthIds);
          repository.update(stat.getKey(), value(PeriodAccountStat.SEQUENCE, account.get(Account.SEQUENCE)));
        }
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  private void computeAccountStat(Key accountStatKey, Integer accountId, SortedSet<Integer> monthIds) {
    if (monthIds.isEmpty()) {
      repository.update(accountStatKey,
                        value(PeriodAccountStat.OK, false),
                        value(PeriodAccountStat.UNCATEGORIZED_COUNT, 0));
      return;
    }
    boolean isOk = true;
    boolean transactionsFound = false;
    int uncategorized = 0;
    for (Integer monthId : monthIds) {
      for (Glob transaction : repository.findByIndex(Transaction.POSITION_MONTH_INDEX, monthId)) {
        if (accountId.equals(transaction.get(Transaction.ACCOUNT))) {
          transactionsFound = true;
          if (transaction.get(Transaction.ACCOUNT_POSITION, 0.00) < 0) {
            isOk = false;
          }
          if (!Transaction.isCategorized(transaction)) {
            uncategorized++;
          }
        }
      }
    }
    if (!transactionsFound) {
      Predicate<Glob> accountMatcher = TransactionMatchers.transactionsForAccount(accountId);
      Double lastKnownPosition = DailyAccountPositionComputer.getLastValue(accountMatcher, monthIds.first(), Transaction.ACCOUNT_POSITION, repository);
      isOk = lastKnownPosition == null || lastKnownPosition >= 0;
    }
    repository.update(accountStatKey,
                      value(PeriodAccountStat.OK, isOk),
                      value(PeriodAccountStat.UNCATEGORIZED_COUNT, uncategorized));
  }
}
