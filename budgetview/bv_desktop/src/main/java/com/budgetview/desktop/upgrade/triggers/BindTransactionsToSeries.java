package com.budgetview.desktop.upgrade.triggers;

import org.globsframework.support.GlobExistence;
import com.budgetview.model.Series;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.FieldValue;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;

import static org.globsframework.core.model.FieldValue.value;

public class BindTransactionsToSeries implements PostProcessor.Functor {

  private final Integer seriesId;
  private final GlobList transactions;

  public BindTransactionsToSeries(Glob series, GlobList transactions) {
    this.seriesId = series.get(Series.ID);
    this.transactions = transactions;
  }

  public void apply(GlobRepository repository) {
    run(transactions, seriesId, repository);
  }

  public static void run(GlobList transactions, Integer seriesId, GlobRepository repository) {
    for (Glob transaction : transactions) {
      if (GlobExistence.exists(transaction, repository)) {
        repository.update(transaction.getKey(),
                          FieldValue.value(Transaction.SERIES, seriesId),
                          value(Transaction.SUB_SERIES, null));
      }
    }
  }
}
