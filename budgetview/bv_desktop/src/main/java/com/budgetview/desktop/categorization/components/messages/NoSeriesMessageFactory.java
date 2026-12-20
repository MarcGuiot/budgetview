package com.budgetview.desktop.categorization.components.messages;

import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

public class NoSeriesMessageFactory {
  public static DynamicMessage create(BudgetArea budgetArea, GlobRepository repository, Directory directory) {
    if (BudgetArea.TRANSFER.equals(budgetArea)) {
      return new NoSavingsSeriesMessage(repository, directory);
    }
    return new NoSeriesMessage(budgetArea, repository, directory);
  }
}
