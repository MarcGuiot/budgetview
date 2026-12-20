package com.budgetview.desktop.transactions.reconciliation.annotations;

import com.budgetview.model.Transaction;
import com.budgetview.utils.Lang;
import org.globsframework.gui.actions.MultiSelectionAction;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.TypeChangeSetListener;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

public class AnnotateReconciledTransactionAction extends MultiSelectionAction {

  public AnnotateReconciledTransactionAction(GlobRepository repository, Directory directory) {
    super(Transaction.TYPE, repository, directory);
    repository.addChangeListener(new TypeChangeSetListener(Transaction.TYPE) {
      public void update(GlobRepository repository) {
        updateLabel();
      }
    });
  }

  protected String getLabel(GlobList selection) {
    return "";
  }

  protected void processSelection(GlobList selection) {
    updateLabel();
  }

  private void updateLabel() {
    boolean reconcile = shouldReconcile(selectionService.getSelection(Transaction.TYPE));
    putValue(Action.NAME, Lang.get(reconcile ? "reconciliation.annotation.action.do" : "reconciliation.annotation.action.undo"));
  }

  protected void processClick(GlobList transactions, GlobRepository repository, Directory directory) {
    boolean reconcile = shouldReconcile(transactions);
    try {
      repository.startChangeSet();
      for (Glob transaction : selectionService.getSelection(Transaction.TYPE)) {
        repository.update(transaction.getKey(), Transaction.RECONCILIATION_ANNOTATION_SET, reconcile);
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  private boolean shouldReconcile(GlobList transactions) {
    for (Glob transaction : transactions) {
      if (!transaction.isTrue(Transaction.RECONCILIATION_ANNOTATION_SET)) {
        return true;
      }
    }
    return false;
  }
}
