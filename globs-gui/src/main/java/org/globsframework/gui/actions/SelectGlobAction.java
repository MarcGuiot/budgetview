package org.globsframework.gui.actions;

import org.globsframework.gui.SelectionService;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class SelectGlobAction extends AbstractAction {
  private final SelectionService selectionService;
  private Key key;
  private GlobRepository repository;

  public SelectGlobAction(Key key, String label, GlobRepository repository, Directory directory) {
    super(label);
    this.key = key;
    this.repository = repository;
    this.selectionService = directory.get(SelectionService.class);
    this.selectionService.track(repository);
  }

  public void actionPerformed(ActionEvent actionEvent) {
    Glob glob = repository.find(key);
    if (glob != null) {
      selectionService.select(glob);
    }
  }
}
