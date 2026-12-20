package com.budgetview.desktop.description.stringifiers;

import com.budgetview.model.Series;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.core.model.utils.GlobFieldsComparator;

import java.util.Comparator;

public class SeriesStringifier implements GlobStringifier {
  public static final GlobFieldsComparator COMPARATOR = new GlobFieldsComparator(Series.NAME, true, Series.ID, true);

  public String toString(Glob series, GlobRepository repository) {
    if (series == null || series.get(Series.ID).equals(Series.UNCATEGORIZED_SERIES_ID)) {
      return "";
    }
    return series.get(Series.NAME);
  }

  public Comparator<Glob> getComparator(GlobRepository repository) {
    return COMPARATOR;
  }
}
