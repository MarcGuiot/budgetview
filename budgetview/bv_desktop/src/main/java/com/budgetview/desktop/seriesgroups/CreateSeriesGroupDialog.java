package com.budgetview.desktop.seriesgroups;

import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.utils.Lang;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.repository.LocalGlobRepository;
import org.globsframework.core.directory.Directory;

import static org.globsframework.core.model.FieldValue.value;

public class CreateSeriesGroupDialog extends SeriesGroupNamingDialog {

  public static void show(Key seriesKey, GlobRepository repository, Directory directory) {
    SeriesGroupNamingDialog dialog = new CreateSeriesGroupDialog(seriesKey, repository, directory);
    dialog.doShow();
  }

  private Key seriesKey;

  private CreateSeriesGroupDialog(Key seriesKey, GlobRepository parentRepository, Directory directory) {
    super(Lang.get("seriesGroup.creation.title"), Lang.get("seriesGroup.creation.message"), parentRepository, directory);
    this.seriesKey = seriesKey;
  }

  protected void processOk(Key groupKey, LocalGlobRepository localRepository) {
    localRepository.update(seriesKey, Series.GROUP, groupKey.get(SeriesGroup.ID));
  }

  protected Key getGroupKey(LocalGlobRepository localRepository) {
    BudgetArea budgetArea = Series.getBudgetArea(localRepository.get(seriesKey));
    return localRepository.create(SeriesGroup.TYPE,
                                  value(SeriesGroup.BUDGET_AREA, budgetArea.getId())).getKey();
  }
}
