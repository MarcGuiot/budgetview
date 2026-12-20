package com.budgetview.desktop.seriesgroups;

import com.budgetview.utils.Lang;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class AddToNewSeriesGroupAction extends AbstractAction {

  private final Key seriesKey;
  private final GlobRepository repository;
  private final Directory directory;

  public AddToNewSeriesGroupAction(Key seriesKey, GlobRepository repository, Directory directory) {
    super(Lang.get("seriesGroup.menu.addToNew"));
    this.seriesKey = seriesKey;
    this.repository = repository;
    this.directory = directory;
  }

  public void actionPerformed(ActionEvent e) {
    CreateSeriesGroupDialog.show(seriesKey, repository, directory);
  }
}
