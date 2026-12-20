package com.budgetview.triggers.savings;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesBudget;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.model.*;
import org.globsframework.core.model.repository.LocalGlobRepository;
import org.globsframework.utils.Log;

public class UpdateMirrorSeriesBudgetChangeSetVisitor implements FieldValuesChangeSetVisitor {
  private LocalGlobRepository localRepository;

  public UpdateMirrorSeriesBudgetChangeSetVisitor(LocalGlobRepository localRepository) {
    this.localRepository = localRepository;
  }

  public void visitCreation(Key key, FieldValues values) throws Exception {
    updateMirror(key, values);
  }

  public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
    updateMirror(key, values);
  }

  private void updateMirror(Key key, FieldValues values) {
    Glob budget = localRepository.get(key);
    final Glob series = localRepository.find(KeyBuilder.create(Series.TYPE, budget.get(SeriesBudget.SERIES)));
    if (!series.get(Series.BUDGET_AREA).equals(BudgetArea.TRANSFER.getId())){
      return;
    }
    Glob fromAccount = localRepository.findLinkTarget(series, Series.FROM_ACCOUNT_LINK);
    Glob toAccount = localRepository.findLinkTarget(series, Series.TO_ACCOUNT_LINK);
//    if (Account.areBothImported(fromAccount, toAccount))
    {
//      if (series.isTrue(Series.IS_MIRROR)) {
//        return;
//      }
      Integer mirrorSeries = series.get(Series.MIRROR_SERIES);
      final Glob mirrorBudget =
        GlobList.of(localRepository.findByIndex(SeriesBudget.SERIES_INDEX, SeriesBudget.SERIES, mirrorSeries)
          .findByIndex(SeriesBudget.MONTH, budget.get(SeriesBudget.MONTH)).getGlobs()).getFirst();
      if (mirrorBudget == null){
        Log.write("[Triggers] Missing mirror budget for " + mirrorSeries);
        return ;
      }
      values.safeApply(new FieldValues.Functor() {
        public void process(Field field, Object value) throws Exception {
          if (field.equals(SeriesBudget.ACTUAL_AMOUNT) || field.equals(SeriesBudget.SERIES)) {
            return;
          }
          if (field.equals(SeriesBudget.PLANNED_AMOUNT)) {
            localRepository.update(mirrorBudget.getKey(), SeriesBudget.PLANNED_AMOUNT, value == null ? null : -((Double)value));
          }
          else {
            localRepository.update(mirrorBudget.getKey(), field, value);
          }
        }
      });
    }
  }

  public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
  }
}
