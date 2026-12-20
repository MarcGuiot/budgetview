package com.budgetview.desktop.categorization.components;

import com.budgetview.model.Series;
import com.budgetview.model.SubSeries;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.model.format.utils.AbstractGlobStringifier;
import org.globsframework.core.directory.Directory;

public class CompactSeriesStringifier extends AbstractGlobStringifier {
  private GlobStringifier seriesStringifier;

  public CompactSeriesStringifier(Directory directory) {
    DescriptionService descriptionService = directory.get(DescriptionService.class);
    seriesStringifier = descriptionService.getStringifier(Transaction.SERIES_LINK);
  }

  public String toString(Glob transaction, GlobRepository repository) {
    if (transaction == null) {
      return "";
    }
    Integer seriesId = transaction.get(Transaction.SERIES);
    if (Series.UNCATEGORIZED_SERIES_ID.equals(seriesId)) {
      return "";
    }

    StringBuilder builder = new StringBuilder();
    builder.append(seriesStringifier.toString(transaction, repository));
    Integer subSeriesId = transaction.get(Transaction.SUB_SERIES);
    if (subSeriesId != null) {
      Glob subSeries = repository.get(KeyBuilder.create(SubSeries.TYPE, subSeriesId));
      if (subSeries != null) {
        builder.append(" / ");
        builder.append(subSeries.get(SubSeries.NAME));
      }
    }

    return builder.toString();
  }
}
