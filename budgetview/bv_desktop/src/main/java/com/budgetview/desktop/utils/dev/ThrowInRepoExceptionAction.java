package com.budgetview.desktop.utils.dev;

import com.budgetview.model.User;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.ui.model.repository.LocalGlobRepository;
import org.globsframework.ui.model.repository.LocalGlobRepositoryBuilder;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class ThrowInRepoExceptionAction extends AbstractAction {
  private GlobRepository repository;

  public ThrowInRepoExceptionAction(GlobRepository repository) {
    super("Throw exception in repository");
    this.repository = repository;
  }

  public void actionPerformed(ActionEvent e) {
    LocalGlobRepository repository1 = LocalGlobRepositoryBuilder.init(repository).get();
    repository1.create(User.KEY);
    repository1.commitChanges(true);
  }
}