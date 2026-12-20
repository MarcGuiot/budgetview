package com.budgetview.desktop.accounts.position;

import com.budgetview.desktop.model.SavingsBudgetStat;
import com.budgetview.desktop.utils.AmountColors;
import com.budgetview.model.Account;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.directory.Directory;

import java.awt.*;

public class SavingsAccountPositionLabels extends AccountPositionLabels {

  public SavingsAccountPositionLabels(Key accountKey, GlobRepository repository, Directory directory) {
    super(accountKey, repository, directory);
  }

  protected GlobType getType() {
    return SavingsBudgetStat.TYPE;
  }

  protected Double getEndOfMonthPosition(Key accountKey, GlobRepository repository, Integer monthId) {
    Glob stats = repository.find(KeyBuilder.create(SavingsBudgetStat.ACCOUNT, accountKey.get(Account.ID),
                                            SavingsBudgetStat.MONTH, monthId));
    if (stats == null) {
      return null;
    }
    return stats.get(SavingsBudgetStat.END_OF_MONTH_POSITION);
  }

  protected Color getLabelColor(Double position, AmountColors amountColors) {
    return amountColors.getNormalColor();
  }
}
