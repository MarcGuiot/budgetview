package com.budgetview.desktop.description.stringifiers;

import com.budgetview.model.DayOfMonth;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.core.model.utils.GlobFieldComparator;

import java.util.Comparator;

public class DayOfMonthStringifier implements GlobStringifier {
  public String toString(Glob glob, GlobRepository repository) {
    return glob.get(DayOfMonth.LABEL);
  }

  public Comparator<Glob> getComparator(GlobRepository repository) {
    return new GlobFieldComparator(DayOfMonth.ID);
  }
}
