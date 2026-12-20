package com.budgetview.desktop.accounts.position;

import org.globsframework.utils.Dates;
import com.budgetview.desktop.description.Formatting;
import com.budgetview.desktop.utils.AmountColors;
import com.budgetview.model.Account;
import com.budgetview.model.Month;
import com.budgetview.model.Transaction;
import com.budgetview.model.UserPreferences;
import com.budgetview.utils.Lang;
import org.globsframework.gui.GlobsPanelBuilder;
import org.globsframework.gui.views.GlobLabelView;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.model.format.GlobListStringifier;
import org.globsframework.core.model.utils.ChangeSetMatchers;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.*;

public abstract class AccountPositionLabels {

  protected final GlobRepository repository;
  private Directory directory;
  private GlobLabelView accountPosition;
  private AmountColors amountColors;
  private Key accountKey;

  protected AccountPositionLabels(Key accountKey, GlobRepository repository, Directory directory) {
    this.accountKey = accountKey;
    this.repository = repository;
    this.directory = directory;
    this.amountColors = new AmountColors(directory);
  }

  public static void registerReferencePositionLabels(GlobsPanelBuilder builder,
                                                     Integer accountId,
                                                     String positionLabelName,
                                                     String titleLabelName,
                                                     String titleLabelKey) {
    Key summaryAccount = KeyBuilder.create(Account.TYPE, accountId);
    builder.addLabel(positionLabelName, Account.POSITION_WITH_PENDING)
      .setAutoHideIfEmpty(true)
      .forceSelection(summaryAccount);
    builder.addLabel(titleLabelName, Account.TYPE, new ReferenceAmountStringifier(titleLabelKey))
      .setUpdateMatcher(ChangeSetMatchers.changesForKey(UserPreferences.KEY))
      .setAutoHideIfEmpty(true)
      .forceSelection(summaryAccount);
  }

  protected abstract GlobType getType();

  protected abstract Double getEndOfMonthPosition(Key accountKey, GlobRepository repository, Integer monthId);

  protected abstract Color getLabelColor(Double position, AmountColors amountColors);

  public JLabel getEstimatedAccountPositionLabel(boolean updateColor) {
    accountPosition =
      GlobLabelView.init(Month.TYPE, repository, directory,
                         new EstimatedPositionStringifier(accountKey, updateColor))
        .setUpdateMatcher(ChangeSetMatchers.changesForTypes(getType()))
        .setAutoHideIfEmpty(true);
    Glob account = repository.find(accountKey);
    if (account != null) {
      accountPosition.setName("estimatedAccountPosition." + account.get(Account.NAME));
    }
    return accountPosition.getComponent();
  }

  public JLabel getEstimatedAccountPositionDateLabel() {
    GlobLabelView accountPosition =
      GlobLabelView.init(Month.TYPE, repository, directory,
                         new EstimatedPositionDateStringifier())
        .setUpdateMatcher(ChangeSetMatchers.changesForKey(UserPreferences.KEY));
    Glob account = repository.find(accountKey);
    if (account != null) {
      accountPosition.setName("estimatedAccountPositionDate." + account.get(Account.NAME));
    }
    return accountPosition.getComponent();
  }

  private static class ReferenceAmountStringifier implements GlobListStringifier {
    private String key;

    private ReferenceAmountStringifier(String key) {
      this.key = key;
    }

    public String toString(GlobList list, GlobRepository repository) {
      if (list.isEmpty() || list.get(0).get(Account.POSITION_DATE) == null) {
        return "";
      }
      Glob account = list.get(0);
      return Lang.get(key, getAccountPositionDate(account));
    }
  }

  public static String getAccountPositionDate(Glob account) {
    return Formatting.toString(Dates.toDate(account.get(Account.POSITION_DATE)));
  }

  private class EstimatedPositionStringifier implements GlobListStringifier {

    private final Key accountKey;
    private boolean updateColor;

    public EstimatedPositionStringifier(Key accountKey, boolean updateColor) {
      this.accountKey = accountKey;
      this.updateColor = updateColor;
    }

    public String toString(GlobList months, GlobRepository repository) {
      if (!repository.contains(Transaction.TYPE)) {
        return "-";
      }

      months.sort(Month.ID);
      Glob lastMonth = months.getLast();
      Double position = null;
      if (lastMonth != null) {
        position = getEndOfMonthPosition(accountKey, repository, lastMonth.get(Month.ID));
      }
      if (updateColor) {
        accountPosition.getComponent().setForeground(getLabelColor(position, amountColors));
      }
      if (position == null) {
        return "-";
      }
      return Formatting.toString(position);
    }
  }

  private static class EstimatedPositionDateStringifier implements GlobListStringifier {
    public String toString(GlobList months, GlobRepository repository) {
      months.sort(Month.ID);
      Glob lastMonth = months.getLast();
      if (lastMonth == null) {
        return null;
      }
      Integer monthId = lastMonth.get(Month.ID);
      return Lang.get("accountView.total.date", Formatting.toString(Month.getLastDay(monthId)));
    }
  }
}
