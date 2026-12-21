package com.budgetview.desktop.seriesgroups;

import com.budgetview.utils.Lang;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.ui.model.repository.LocalGlobRepository;
import org.globsframework.core.directory.Directory;

public class RenameSeriesGroupDialog extends SeriesGroupNamingDialog {

  private Key groupKey;

  public static void show(Key groupKey, GlobRepository repository, Directory directory) {
    SeriesGroupNamingDialog dialog = new RenameSeriesGroupDialog(groupKey, repository, directory);
    dialog.doShow();
  }

  private RenameSeriesGroupDialog(Key groupKey, GlobRepository parentRepository, Directory directory) {
    super(Lang.get("seriesGroup.rename.title"), Lang.get("seriesGroup.rename.message"),
          parentRepository, directory);
    this.groupKey = groupKey;
  }

  protected Key getGroupKey(LocalGlobRepository localRepository) {
    return groupKey;
  }

  protected void processOk(Key groupKey, LocalGlobRepository localRepository) {
  }
}
