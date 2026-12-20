package com.budgetview.desktop.description.stringifiers;

import com.budgetview.model.Series;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.model.format.GlobStringifiers;
import org.globsframework.model.format.utils.AbstractGlobStringifier;
import org.globsframework.core.utils.Strings;

public class SeriesDescriptionStringifier extends AbstractGlobStringifier {
  private static final GlobStringifier TRANSACTION_STRINGIFIER = GlobStringifiers.target(Transaction.SERIES_LINK, new SeriesDescriptionStringifier());

  public static GlobStringifier transactionSeries() {
    return TRANSACTION_STRINGIFIER;
  }

  public String toString(Glob series, GlobRepository repository) {
    if (series == null) {
      return "";
    }

    return toString(series);
  }

  public static String toString(Glob series) {
    return Strings.toSplittedHtml(series.get(Series.DESCRIPTION), 50);
  }
}
