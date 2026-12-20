package com.budgetview.desktop.series.utils;

import com.budgetview.desktop.components.dialogs.ConfirmationDialog;
import com.budgetview.desktop.series.SeriesDeletionDialog;
import com.budgetview.model.Series;
import com.budgetview.model.Transaction;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.utils.Lang;
import org.globsframework.gui.SelectionService;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.repository.LocalGlobRepository;
import org.globsframework.core.utils.Ref;
import org.globsframework.core.directory.Directory;

import java.awt.*;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.fieldIn;

public class SeriesDeletionHandler {

  private GlobList seriesToDelete = GlobList.EMPTY;

  private Window dialog;
  private LocalGlobRepository localRepository;
  private GlobRepository repository;
  private Directory directory;
  private Directory localDirectory;
  private SelectionService selectionService;

  public SeriesDeletionHandler(Window dialog,
                               LocalGlobRepository localRepository, GlobRepository repository,
                               Directory directory, Directory localDirectory, SelectionService selectionService) {
    this.dialog = dialog;
    this.localRepository = localRepository;
    this.repository = repository;
    this.directory = directory;
    this.localDirectory = localDirectory;
    this.selectionService = selectionService;
  }

  public void delete(Glob currentSeries, boolean closeWindowOnConfirm, boolean commitOnSetDate) {
    seriesToDelete = new GlobList();
    seriesToDelete.add(currentSeries);
    Glob mirrorSeries = repository.findLinkTarget(currentSeries, Series.MIRROR_SERIES_LINK);
    if (mirrorSeries != null) {
      seriesToDelete.add(mirrorSeries);
    }

    Set<Integer> seriesIds = seriesToDelete.getValueSet(Series.ID);
    GlobList transactionsForSeries = GlobList.of(localRepository.getAll(Transaction.TYPE, fieldIn(Transaction.SERIES, seriesIds)));
    final Ref<SeriesDeletionDialog.Action> action = new Ref<SeriesDeletionDialog.Action>(SeriesDeletionDialog.Action.CANCEL);
    if (transactionsForSeries.isEmpty()) {
      doDelete(action);
    }
    else if (BudgetArea.TRANSFER.getId().equals(currentSeries.get(Series.BUDGET_AREA))) {
      ConfirmationDialog confirmationDialog = new ConfirmationDialog("seriesDeletion.title",
                                                                     Lang.get("seriesDeletion.savings.message"),
                                                                     dialog, directory,
                                                                     ConfirmationDialog.Mode.STANDARD) {
        protected void processOk() {
          doDelete(action);
        }
      };
      confirmationDialog.show();
    }
    else {
      SeriesDeletionDialog seriesDeletionDialog =
        new SeriesDeletionDialog(currentSeries, transactionsForSeries, localRepository, localDirectory, dialog);
      action.set(seriesDeletionDialog.show());
      if (action.get() == SeriesDeletionDialog.Action.DELETE) {
        doDelete(action);
      }
    }

    if (action.get() == SeriesDeletionDialog.Action.DELETE
        || (commitOnSetDate && action.get() == SeriesDeletionDialog.Action.SET_DATE)) {
      localRepository.commitChanges(false);
      localRepository.rollback();
      if (closeWindowOnConfirm) {
        dialog.setVisible(false);
      }
    }
  }

  private void doDelete(Ref<SeriesDeletionDialog.Action> action) {
    GlobList tmp = new GlobList(seriesToDelete);
    selectionService.clear(Series.TYPE);
    localRepository.deleteGlobs(tmp);
    action.set(SeriesDeletionDialog.Action.DELETE);
  }
}
