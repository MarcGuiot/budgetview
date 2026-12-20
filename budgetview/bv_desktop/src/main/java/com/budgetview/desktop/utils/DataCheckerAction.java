package com.budgetview.desktop.utils;

import com.budgetview.desktop.utils.datacheck.DataCheckingService;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class DataCheckerAction extends AbstractAction {

  public static final String LABEL = "Check data (see logs)";

  private GlobRepository repository;
  private Directory directory;

  public DataCheckerAction(GlobRepository repository, Directory directory) {
    super(LABEL);
    this.repository = repository;
    this.directory = directory;
  }

  public void actionPerformed(ActionEvent e) {
    check(null);
  }

  public boolean check(Throwable exception) {
    DataCheckingService checker = new DataCheckingService(repository, directory);
    return checker.check(exception);
  }
}
