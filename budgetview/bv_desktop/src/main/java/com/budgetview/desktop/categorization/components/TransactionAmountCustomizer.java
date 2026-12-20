package com.budgetview.desktop.categorization.components;

import org.globsframework.core.model.GlobRepository;
import org.globsframework.support.GlobExistence;
import com.budgetview.desktop.transactions.columns.TransactionRendererColors;
import com.budgetview.model.Transaction;
import org.globsframework.gui.views.LabelCustomizer;
import org.globsframework.core.model.Glob;

import javax.swing.*;

public class TransactionAmountCustomizer implements LabelCustomizer {
  private TransactionRendererColors colors;
  private GlobRepository repository;

  public TransactionAmountCustomizer(TransactionRendererColors colors, GlobRepository repository) {
    this.colors = colors;
    this.repository = repository;
  }

  public void process(JLabel label, Glob transaction, boolean isSelected, boolean hasFocus, int row, int column) {
    if (!GlobExistence.exists(transaction, repository)) {
      return;
    }
    colors.setForeground(label, isSelected, transaction,
                         TransactionRendererColors.getMode(transaction.get(Transaction.AMOUNT)),
                         false);
  }
}
