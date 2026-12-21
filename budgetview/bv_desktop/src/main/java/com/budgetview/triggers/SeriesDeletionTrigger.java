package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.support.LinkMatchers;
import org.globsframework.model.*;
import org.globsframework.support.GlobExistence;
import com.budgetview.desktop.model.SeriesStat;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesBudget;
import com.budgetview.model.SubSeries;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.utils.DefaultChangeSetListener;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;
import org.globsframework.ui.model.utils.GlobFunctor;

import static com.budgetview.desktop.model.SeriesStat.linkedToSeries;
import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;
import static org.globsframework.core.model.utils.GlobMatchers.linkedTo;

public class SeriesDeletionTrigger extends DefaultChangeSetListener {
  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Series.TYPE, new DefaultFieldValuesChangeSetVisitor() {
      public void visitDeletion(Key seriesKey, FieldValues values) throws Exception {
        propagateSeriesDeletion(seriesKey, true, repository);
      }
    });
  }

  public static void propagateSeriesDeletion(Key seriesKey, boolean deleteMirror, GlobRepository repository) {
    repository.startChangeSet();
    try {
      Integer seriesId = seriesKey.get(Series.ID);

      if (deleteMirror) {
        for (Glob mirror : repository.getAll(Series.TYPE, fieldEquals(Series.MIRROR_SERIES, seriesId))) {
          if (GlobExistence.exists(mirror, repository)) {
            propagateSeriesDeletion(mirror.getKey(), false, repository);
          }
        }
      }

      repository.delete(SeriesStat.TYPE, linkedToSeries(seriesKey));

      repository.deleteGlobs(GlobList.of(repository.findByIndex(SeriesBudget.SERIES_INDEX,
                                               SeriesBudget.SERIES, seriesId).getGlobs()));

      GlobList.of(repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, seriesId)
        .getGlobs())
        .safeApply(new GlobFunctor() {
          public void run(Glob transaction, GlobRepository repository) throws Exception {
            repository.update(transaction.getKey(),
                              value(Transaction.SERIES, Series.UNCATEGORIZED_SERIES_ID),
                              value(Transaction.SUB_SERIES, null));
          }
        }, repository);

      repository.delete(SubSeries.TYPE,
                        LinkMatchers.linkedTo(seriesKey, SubSeries.SERIES_LINK));

    }
    finally {
      repository.completeChangeSet();
    }
  }
}
