package com.budgetview.desktop.description.stringifiers;

import com.budgetview.model.Series;
import com.budgetview.model.SubSeries;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.model.format.utils.AbstractGlobStringifier;

public class TransactionSeriesStringifier extends AbstractGlobStringifier {

  private SeriesStringifier seriesStringifier = new SeriesStringifier();

  public String toString(Glob transaction, GlobRepository repository) {
    if (transaction == null){
      return null;
    }

    Integer seriesId = transaction.get(Transaction.SERIES);
    if (Series.UNCATEGORIZED_SERIES_ID.equals(seriesId)) {
      return "";
    }
    
    Glob series = repository.get(KeyBuilder.create(Series.TYPE, seriesId));
    String seriesName = seriesStringifier.toString(series, repository);
    Glob subSeries = repository.findLinkTarget(transaction, Transaction.SUB_SERIES_LINK);
    if (subSeries != null) {
      return seriesName + " / " + subSeries.get(SubSeries.NAME);
    }
    return seriesName;
  }
}
