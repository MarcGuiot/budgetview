package com.budgetview.desktop.transactions.columns;

import org.globsframework.core.model.GlobRepository;
import org.globsframework.support.GlobExistence;
import com.budgetview.model.Transaction;
import org.globsframework.gui.splits.ImageLocator;
import org.globsframework.gui.views.LabelCustomizer;
import org.globsframework.core.model.Glob;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

public class SplitTransactionCustomizer implements LabelCustomizer {

  private Icon icon;
  private Directory directory;
  private GlobRepository repository;

  public SplitTransactionCustomizer(Directory directory, GlobRepository repository) {
    this.directory = directory;
    this.repository = repository;
  }

  public void process(JLabel label, Glob transaction, boolean isSelected, boolean hasFocus, int row, int column) {
    if (GlobExistence.exists(transaction, repository) && Transaction.isSplitTransaction(transaction)) {
      label.setIcon(getIcon());
    }
    else {
      label.setIcon(null);
    }
  }

  private Icon getIcon() {
    if (icon == null) {
      icon = directory.get(ImageLocator.class).get("split_on.png");
    }
    return icon;
  }
}
