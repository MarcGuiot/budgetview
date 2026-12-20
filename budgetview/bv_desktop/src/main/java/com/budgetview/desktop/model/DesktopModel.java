package com.budgetview.desktop.model;

import com.budgetview.budgea.model.BudgeaModel;
import com.budgetview.desktop.accounts.utils.MonthDay;
import com.budgetview.desktop.series.view.SeriesWrapper;
import com.budgetview.desktop.series.view.SeriesWrapperType;
import com.budgetview.model.*;
import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.support.GlobConstants;
import org.globsframework.support.GlobModels;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class DesktopModel {
  // Un seul modèle avec tous les types (le DefaultGlobModel public n'a qu'un modèle interne et pas d'add(GlobModel))
  private static GlobModel MODEL = GlobModels.create(allTypes(PicsouModel.get(), BudgeaModel.get(),
                                                              SeriesType.TYPE,
           SeriesShape.TYPE,
           BudgetStat.TYPE,
           Card.TYPE,
           PeriodSeriesStat.TYPE,
           SavingsBudgetStat.TYPE,
           SeriesStat.TYPE,
           SubSeriesStat.TYPE,
           SeriesWrapper.TYPE,
           SeriesWrapperType.TYPE,
           MonthDay.TYPE,
           ColorTheme.TYPE));

  private static GlobType[] allTypes(GlobModel picsouModel, GlobModel budgeaModel, GlobType... types) {
    List<GlobType> all = new ArrayList<GlobType>(picsouModel.getAll());
    all.addAll(budgeaModel.getAll());
    all.addAll(Arrays.asList(types));
    return all.toArray(new GlobType[0]);
  }

  public static GlobModel get() {
    return MODEL;
  }

  public static GlobType[] getUserSpecificTypes() {
    Set<GlobType> typeNotToRemove = GlobConstants.get(MODEL).getTypes();
    typeNotToRemove.addAll(Arrays.asList(PreTransactionTypeMatcher.TYPE, BankFormat.TYPE,
                                         User.TYPE, AppVersionInformation.TYPE));

    Collection<GlobType> allTypes = new ArrayList<GlobType>(MODEL.getAll());
    allTypes.removeAll(typeNotToRemove);
    return allTypes.toArray(new GlobType[allTypes.size()]);
  }
}
