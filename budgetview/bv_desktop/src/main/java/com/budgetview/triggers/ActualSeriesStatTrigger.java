package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import com.budgetview.desktop.model.SeriesStat;
import com.budgetview.model.Month;
import com.budgetview.model.Series;
import com.budgetview.model.Transaction;
import com.budgetview.shared.utils.Amounts;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.utils.GlobFunctor;
import org.globsframework.core.utils.Utils;

import java.util.Set;

public class ActualSeriesStatTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    processTransactions(changeSet, repository);
  }

  private void processTransactions(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Transaction.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key transactionKey, FieldValues values) throws Exception {
        processTransaction(values, 1, repository, true);
      }

      public void visitUpdate(Key transactionKey, FieldValuesWithPrevious values) throws Exception {
        if (!values.contains(Transaction.SERIES)
            && !values.contains(Transaction.BUDGET_MONTH)
            && !values.contains(Transaction.AMOUNT)
            && !values.contains(Transaction.PLANNED)) {
          return;
        }

        Glob transaction = repository.get(transactionKey);
        if (transaction.isTrue(Transaction.PLANNED) || Transaction.isOpenCloseAccount(transaction)) {
          return;
        }

        Integer previousSeriesId;
        Integer currentSeriesId;
        if (values.contains(Transaction.SERIES)) {
          previousSeriesId = values.getPrevious(Transaction.SERIES);
          currentSeriesId = values.get(Transaction.SERIES);
        }
        else {
          previousSeriesId = transaction.get(Transaction.SERIES);
          currentSeriesId = transaction.get(Transaction.SERIES);
        }

        Integer previousMonthId;
        Integer currentMonthId;
        if (values.contains(Transaction.BUDGET_MONTH)) {
          previousMonthId = values.getPrevious(Transaction.BUDGET_MONTH);
          currentMonthId = values.get(Transaction.BUDGET_MONTH);
        }
        else {
          previousMonthId = transaction.get(Transaction.BUDGET_MONTH);
          currentMonthId = transaction.get(Transaction.BUDGET_MONTH);
        }

        Boolean isPlanned = null;
        if (values.contains(Transaction.PLANNED)) {
          isPlanned = values.get(Transaction.PLANNED);
        }

        Double previousAmount;
        Double currentAmount;
        if (values.contains(Transaction.AMOUNT)) {
          previousAmount = values.getPrevious(Transaction.AMOUNT);
          currentAmount = values.get(Transaction.AMOUNT);
        }
        else {
          previousAmount = transaction.get(Transaction.AMOUNT);
          currentAmount = transaction.get(Transaction.AMOUNT);
        }

        Integer accountId = transaction.get(Transaction.ACCOUNT);

        Glob previousStat = repository.find(SeriesStat.createKeyForSeries(previousSeriesId, previousMonthId));
        Glob previousAccountStat = repository.find(SeriesStat.createKeyForSeries(accountId, previousSeriesId, previousMonthId));
        if (previousStat != null && (isPlanned == null || isPlanned)) {
          updateStat(previousStat, previousAmount, -1, repository);
          updateStat(previousAccountStat, previousAmount, -1, repository);
        }

        Glob currentStat = repository.findOrCreate(SeriesStat.createKeyForSeries(currentSeriesId, currentMonthId));
        Glob currentAccountStat = repository.findOrCreate(SeriesStat.createKeyForSeries(accountId, currentSeriesId, currentMonthId));
        if ((isPlanned == null || !isPlanned)) {
          updateStat(currentStat, currentAmount, 1, repository);
          updateStat(currentAccountStat, currentAmount, 1, repository);
        }
      }

      public void visitDeletion(Key transactionKey, FieldValues previousValues) throws Exception {
        processTransaction(previousValues, -1, repository, false);
      }
    });
  }

  private void processTransaction(FieldValues values, int multiplier, GlobRepository repository, boolean throwIfNull) {
    final Integer seriesId = values.get(Transaction.SERIES);
    if (seriesId == null ||
        values.isTrue(Transaction.PLANNED) ||
        Transaction.isOpenCloseAccount(values)) {
      return;
    }

    final Double transactionAmount = values.get(Transaction.AMOUNT);
    Key statKey = SeriesStat.createKeyForSeries(seriesId, values.get(Transaction.BUDGET_MONTH));
    Key accountStatKey = SeriesStat.createKeyForSeries(values.get(Transaction.ACCOUNT), seriesId, values.get(Transaction.BUDGET_MONTH));
    // Une suppression ne fait que retrancher : on ne cree pas de stat. Sinon, a la suppression d'un
    // compte, on recreait la stat du compte qu'AccountDeletionTrigger venait d'effacer (lien casse).
    boolean create = multiplier > 0;
    updateStat(create ? repository.findOrCreate(statKey) : repository.find(statKey), transactionAmount, multiplier, repository);
    updateStat(create ? repository.findOrCreate(accountStatKey) : repository.find(accountStatKey), transactionAmount, multiplier, repository);
  }

  private void updateStat(Glob stat, Double transactionAmount, int multiplier, GlobRepository repository) {
    if (stat == null) {
      return;
    }
    double newValue = Utils.zeroIfNull(stat.get(SeriesStat.ACTUAL_AMOUNT)) + multiplier * transactionAmount;
    if (Amounts.isNearZero(newValue)) {
      IsTransactionPresent transactionPresent = new IsTransactionPresent(stat);
      repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, stat.get(SeriesStat.TARGET))
        .saveApply(transactionPresent, repository);
      if (transactionPresent.found) {
        repository.update(stat.getKey(), SeriesStat.ACTUAL_AMOUNT, 0.00);
      }
      else {
        repository.update(stat.getKey(), SeriesStat.ACTUAL_AMOUNT, null);
      }
    }
    else {
      repository.update(stat.getKey(), SeriesStat.ACTUAL_AMOUNT, newValue);
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    init(repository);
  }

  public void init(GlobRepository repository) {
    repository.deleteAll(SeriesStat.TYPE);

    GlobList allSeries = GlobList.of(repository.getAll(Series.TYPE));
    for (Glob month : repository.getAll(Month.TYPE)) {
      for (Glob series : allSeries) {
        repository.create(SeriesStat.createKeyForSeries(series.get(Series.ID), month.get(Month.ID)));
      }
    }

    for (Glob transaction : repository.getAll(Transaction.TYPE)) {
      processTransaction(transaction, 1, repository, true);
    }
  }

  private static class IsTransactionPresent implements GlobFunctor {
    private final int month;
    private boolean found = false;

    public IsTransactionPresent(Glob stat) {
      this.month = stat.get(SeriesStat.MONTH);
    }

    public void run(Glob glob, GlobRepository repository) throws Exception {
      if (glob.get(Transaction.BUDGET_MONTH) == month && !glob.isTrue(Transaction.PLANNED)) {
        found = true;
      }
    }
  }
}