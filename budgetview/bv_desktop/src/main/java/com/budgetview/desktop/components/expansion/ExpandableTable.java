package com.budgetview.desktop.components.expansion;

import java.util.function.Predicate;
import org.globsframework.gui.views.GlobTableView;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.utils.GlobMatchers;

public class ExpandableTable {

  private GlobTableView globTable;
  private Predicate<Glob> baseMatcher = GlobMatchers.ALL;

  public ExpandableTable(Predicate<Glob> baseMatcher) {
    this.baseMatcher = baseMatcher;
  }

  public void setTable(GlobTableView globTable) {
    this.globTable = globTable;
  }

  public Glob getSelectedGlob() {
    return globTable.getGlobAt(globTable.getComponent().getSelectedRow());
  }

  public void select(Glob seriesWrapper) {
    globTable.select(seriesWrapper);
  }

  public void setFilter(Predicate<Glob> matcher) {
    globTable.setFilter(GlobMatchers.and(baseMatcher, matcher));
  }
}
