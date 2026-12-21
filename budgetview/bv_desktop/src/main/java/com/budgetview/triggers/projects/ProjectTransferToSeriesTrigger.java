package com.budgetview.triggers.projects;
import org.globsframework.ui.model.*;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import com.budgetview.model.*;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.Utils;

import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.linkedTo;

public class ProjectTransferToSeriesTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(ProjectTransfer.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key projectTransferKey, FieldValues values) throws Exception {
        Glob item = ProjectTransfer.getItemFromTransfer(projectTransferKey.asFieldValues(), repository);
        if (Utils.equal(ProjectItemType.get(item), ProjectItemType.TRANSFER) &&
            ProjectTransfer.usesSavingsAccounts(values, repository) &&
            ProjectItem.isComplete(item, repository)) {
          createSavingsSeriesIfComplete(projectTransferKey, repository);
        }
      }

      public void visitUpdate(Key projectTransferKey, FieldValuesWithPrevious values) throws Exception {
        Glob transfer = repository.get(projectTransferKey);
        FieldValues newTransferValues = FieldValuesBuilder.init(transfer.toArray())
          .set(values)
          .get();
        FieldValues previousTransferValues = FieldValuesBuilder.init(transfer.toArray())
          .set(values.getPreviousValues())
          .get();
        boolean isSavings = ProjectTransfer.usesSavingsAccounts(newTransferValues, repository);
        boolean wasSavings = ProjectTransfer.usesSavingsAccounts(previousTransferValues, repository);
        if (isSavings && !wasSavings) {
          createSavingsSeriesIfComplete(projectTransferKey, repository);
        }
        else if (wasSavings && !isSavings) {
          deleteSavingsSeries(projectTransferKey, previousTransferValues, repository);
        }
        else if (isSavings) {
          updateSavingsSeries(projectTransferKey, newTransferValues, repository);
        }
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
      }
    });
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
  }

  public static Glob createSavingsSeriesIfComplete(Key projectTransferKey, GlobRepository repository) {
    Glob projectTransfer = repository.get(projectTransferKey);
    Glob item = ProjectTransfer.getItemFromTransfer(projectTransferKey.asFieldValues(), repository);
    if (!ProjectItem.isComplete(item, repository)) {
      return null;
    }
    Integer firstMonth = item.get(ProjectItem.FIRST_MONTH);
    Integer lastMonth = ProjectItem.getLastMonth(item);
    Glob series = repository.create(Series.TYPE,
                                    value(Series.BUDGET_AREA, BudgetArea.TRANSFER.getId()),
                                    value(Series.NAME, item.get(ProjectItem.LABEL)),
                                    value(Series.ACTIVE, item.get(ProjectItem.ACTIVE)),
                                    value(Series.IS_AUTOMATIC, false),
                                    value(Series.IS_INITIAL, false),
                                    value(Series.INITIAL_AMOUNT, null),
                                    value(Series.FROM_ACCOUNT, projectTransfer.get(ProjectTransfer.FROM_ACCOUNT)),
                                    value(Series.TARGET_ACCOUNT, projectTransfer.get(ProjectTransfer.TO_ACCOUNT)),
                                    value(Series.TO_ACCOUNT, projectTransfer.get(ProjectTransfer.TO_ACCOUNT)),
                                    value(Series.FIRST_MONTH, firstMonth),
                                    value(Series.LAST_MONTH, lastMonth));
    repository.update(item.getKey(), ProjectItem.SERIES, series.get(Series.ID));
    return series;
  }

  private void updateSavingsSeries(Key projectTransferKey, FieldValues values, GlobRepository repository) {
    Glob item = ProjectTransfer.getItemFromTransfer(projectTransferKey.asFieldValues(), repository);
    Key seriesKey = KeyBuilder.create(Series.TYPE, item.get(ProjectItem.SERIES));
    // Amounts are always positive so the TARGET_ACCOUNT of the Series should always be its TO_ACCOUNT
    repository.update(seriesKey,
                      value(Series.FROM_ACCOUNT, values.get(ProjectTransfer.FROM_ACCOUNT)),
                      value(Series.TARGET_ACCOUNT, values.get(ProjectTransfer.TO_ACCOUNT)),
                      value(Series.TO_ACCOUNT, values.get(ProjectTransfer.TO_ACCOUNT)));
  }

  private void deleteSavingsSeries(Key key, FieldValues previousValues, GlobRepository repository) {
    Key seriesKey = KeyBuilder.create(Series.TYPE, previousValues.get(ProjectItem.SERIES));
    Glob series = repository.find(seriesKey);
    if (series != null) {
      Integer mirrorId = series.get(Series.MIRROR_SERIES);
      if (mirrorId != null) {
        Glob mirror = repository.find(KeyBuilder.create(Series.TYPE, mirrorId));
        if (mirror != null) {
          Transaction.uncategorize(GlobList.of(repository.getAll(Transaction.TYPE, linkedTo(series, Transaction.SERIES_LINK))), repository);
          repository.delete(mirror);
        }
      }
      repository.delete(series);
    }

    Glob item = repository.find(KeyBuilder.create(ProjectItem.TYPE, key.get(ProjectTransfer.PROJECT_ITEM)));
    ProjectItemToSeriesTrigger.createSeries(item.getKey(), item, repository);
  }
}
