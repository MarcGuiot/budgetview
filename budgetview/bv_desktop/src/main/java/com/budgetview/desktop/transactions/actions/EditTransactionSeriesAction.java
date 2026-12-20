package com.budgetview.desktop.transactions.actions;

import com.budgetview.desktop.series.SeriesEditor;
import com.budgetview.model.Series;
import com.budgetview.model.Transaction;
import com.budgetview.utils.Lang;
import org.globsframework.gui.actions.MultiSelectionAction;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.directory.Directory;

import java.util.Set;

public class EditTransactionSeriesAction extends MultiSelectionAction {

  public EditTransactionSeriesAction(GlobRepository repository, Directory directory) {
    super(Transaction.TYPE, repository, directory);
  }

  protected String getLabel(GlobList selection) {
    return Lang.get("transaction.editSeries");
  }

  protected void processSelection(GlobList selection) {
    Set<Integer> seriesIds = selection.getValueSet(Transaction.SERIES);
    setEnabled((seriesIds.size() == 1) && !Series.isUncategorized(seriesIds.iterator().next()));
  }

  protected void processClick(GlobList selection, GlobRepository repository, Directory directory) {
    Integer seriesId = selection.getValueSet(Transaction.SERIES).iterator().next();
    Glob series = repository.get(KeyBuilder.create(Series.TYPE, seriesId));
    SeriesEditor.get(directory).showSeries(series, selection.getValueSet(Transaction.BUDGET_MONTH));
  }
}
