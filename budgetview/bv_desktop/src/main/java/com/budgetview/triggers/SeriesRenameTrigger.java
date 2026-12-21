package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.model.Series;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.*;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;

import static org.globsframework.core.model.utils.GlobMatchers.isTrue;

public class SeriesRenameTrigger extends AbstractChangeSetListener {

  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {

    if (changeSet.containsChanges(Series.TYPE)) {
      changeSet.safeAccept(Series.TYPE, new DefaultFieldValuesChangeSetVisitor() {
        public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
          Integer seriesId = key.get(Series.ID);
          if (values.contains(Series.NAME)) {
            GlobList globs =
              GlobList.of(repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, seriesId).getGlobs())
                .filterSelf(isTrue(Transaction.PLANNED), repository);
            for (Glob transaction : globs) {
              repository.update(transaction.getKey(), Transaction.LABEL,
                                Series.getPlannedTransactionLabel(seriesId, values));
            }
          }
        }
      });
    }
  }
}
