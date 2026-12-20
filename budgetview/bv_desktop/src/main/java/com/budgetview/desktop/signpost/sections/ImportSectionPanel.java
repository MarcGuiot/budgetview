package com.budgetview.desktop.signpost.sections;

import com.budgetview.desktop.actions.ImportFileAction;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

public class ImportSectionPanel extends SignpostSectionPanel {
  public ImportSectionPanel(GlobRepository repository, Directory directory) {
    super(SignpostSection.IMPORT, repository, directory);
  }

  protected boolean isCompleted(GlobRepository repository) {
    return repository.contains(Transaction.TYPE);
  }

  protected AbstractAction getAction(Directory directory) {
    return ImportFileAction.initForMenu(SignpostSection.IMPORT.getLabel(), repository, directory);
  }
}
