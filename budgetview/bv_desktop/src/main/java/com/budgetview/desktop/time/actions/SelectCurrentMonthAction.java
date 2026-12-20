package com.budgetview.desktop.time.actions;

import com.budgetview.utils.Lang;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import java.util.Collections;

public class SelectCurrentMonthAction extends AbstractMonthSelectionAction {
  public SelectCurrentMonthAction(GlobRepository repository, Directory directory) {
    super(Lang.get("selectMonth.currentMonth"), repository, directory);
  }

  protected Iterable<Integer> getSelection(int currentMonthId) {
    return Collections.singleton(currentMonthId);
  }
}
