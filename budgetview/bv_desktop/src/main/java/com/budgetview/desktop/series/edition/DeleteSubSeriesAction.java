package com.budgetview.desktop.series.edition;

import com.budgetview.model.SubSeries;
import com.budgetview.model.Transaction;
import com.budgetview.utils.Lang;
import org.globsframework.gui.actions.MultiSelectionAction;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

import static org.globsframework.core.model.utils.GlobMatchers.fieldIn;

public class DeleteSubSeriesAction extends MultiSelectionAction {
  private JDialog owner;

  public DeleteSubSeriesAction(GlobRepository repository, Directory directory, JDialog owner) {
    super(SubSeries.TYPE, repository, directory);
    this.owner = owner;
  }

  protected String getLabel(GlobList selection) {
    return Lang.get("delete");
  }

  protected void processClick(GlobList subSeriesList, GlobRepository repository, Directory directory) {
    GlobList transactions =
      GlobList.of(repository.getAll(Transaction.TYPE,
                        fieldIn(Transaction.SUB_SERIES,
                                subSeriesList.getValueSet(SubSeries.ID))));
    if (!transactions.isEmpty()) {
      DeleteSubSeriesDialog dialog = new DeleteSubSeriesDialog(subSeriesList,
                                                               repository, directory,
                                                               owner);
      dialog.show();
    }
    else {
      repository.deleteGlobs(subSeriesList);
      setEnabled(false);
    }
  }
}