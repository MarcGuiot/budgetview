package org.globsframework.gui.components;

import org.globsframework.gui.GlobSelection;
import org.globsframework.gui.GlobSelectionListener;
import org.globsframework.gui.SelectionService;
import org.globsframework.gui.splits.utils.Disposable;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;

public class GlobSelectionToggle implements GlobSelectionListener, ActionListener, Disposable {
  private JToggleButton toggleButton;
  private GlobRepository repository;
  private SelectionService selectionService;
  private Key selectionKey;
  private GlobType type;
  private boolean selectionInProgress;

  public GlobSelectionToggle(Key key, GlobRepository repository, Directory directory) {
    this.toggleButton = new JToggleButton();
    this.repository = repository;
    this.selectionKey = key;
    this.type = key.getGlobType();

    this.toggleButton.addActionListener(this);

    this.selectionService = directory.get(SelectionService.class);
    this.selectionService.track(repository);
    this.selectionService.addListener(this, type);
    updateToggle(selectionService.getSelection(type));
  }

  public void selectionUpdated(GlobSelection selection) {
    updateToggle(selection.getAll(type));
  }

  private void updateToggle(GlobList selection) {
    selectionInProgress = true;
    try {
      toggleButton.setSelected(selection.getKeyList().contains(selectionKey));
    }
    finally {
      selectionInProgress = false;
    }
  }

  public void actionPerformed(ActionEvent actionEvent) {
    if (selectionInProgress) {
      return;
    }

    selectionInProgress = true;
    try {
      Glob glob = repository.get(selectionKey);
      GlobList newSelection = new GlobList();
      if (toggleButton.getModel().isSelected()) {
        newSelection.add(glob);
      }
      else {
        newSelection.addAll(selectionService.getSelection(type));
        newSelection.remove(glob);
      }
      selectionService.select(newSelection, type);
    }
    finally {
      selectionInProgress = false;
    }
  }

  public JToggleButton getComponent() {
    return toggleButton;
  }

  public void dispose() {
    this.selectionService.removeListener(this);
  }
}
