package com.budgetview.desktop.transactions.columns;

import org.globsframework.core.model.GlobRepository;
import org.globsframework.support.GlobExistence;
import com.budgetview.model.Transaction;
import org.globsframework.gui.splits.ImageLocator;
import org.globsframework.gui.views.LabelCustomizer;
import org.globsframework.core.model.Glob;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

public class ReconciliationCustomizer implements LabelCustomizer {
  private Icon icon;
  private Directory directory;
  private GlobRepository repository;

  public ReconciliationCustomizer(Directory directory, GlobRepository repository) {
    this.directory = directory;
    this.repository = repository;
  }

  public void process(JLabel label, Glob transaction, boolean isSelected, boolean hasFocus, int row, int column) {
    if (!GlobExistence.exists(transaction, repository)) {
      return;
    }
    if (transaction.isTrue(Transaction.TO_RECONCILE)) {
      label.setIcon(getIcon());
    }
  }

  private Icon getIcon() {
    if (icon == null) {
      icon = directory.get(ImageLocator.class).get("to_reconcile.png");
    }
    return icon;
  }
}
