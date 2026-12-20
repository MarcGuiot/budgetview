package com.budgetview.desktop.components.expansion;

import com.budgetview.desktop.series.view.SeriesWrapper;
import org.globsframework.gui.actions.SingleSelectionAction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

public class CollapseSelectionAction extends SingleSelectionAction {
  private TableExpansionModel expansionModel;

  public CollapseSelectionAction(TableExpansionModel expansionModel, GlobRepository repository, Directory directory) {
    super("", SeriesWrapper.TYPE, repository, directory);
    this.expansionModel = expansionModel;
  }

  protected void process(Glob wrapper, GlobRepository repository, Directory directory) {
    if (expansionModel.isExpanded(wrapper)) {
      expansionModel.toggleExpansion(wrapper, false);
    }
  }
}
