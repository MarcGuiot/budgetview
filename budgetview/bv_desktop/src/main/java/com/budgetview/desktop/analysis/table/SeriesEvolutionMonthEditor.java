package com.budgetview.desktop.analysis.table;

import org.globsframework.support.FieldLinks;
import org.globsframework.core.metamodel.fields.IntegerField;
import com.budgetview.desktop.analysis.SeriesChartsColors;
import com.budgetview.desktop.description.Formatting;
import com.budgetview.desktop.model.*;
import com.budgetview.desktop.series.SeriesEditor;
import com.budgetview.desktop.series.view.SeriesWrapper;
import com.budgetview.desktop.series.view.SeriesWrapperType;
import com.budgetview.model.Account;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import com.budgetview.model.SubSeries;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.shared.utils.Amounts;
import org.globsframework.gui.views.GlobTableView;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.model.format.utils.AbstractGlobStringifier;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.event.ActionEvent;
import java.util.Collections;

public class SeriesEvolutionMonthEditor extends SeriesEvolutionEditor {

  protected SeriesEvolutionMonthEditor(int offset, GlobTableView view,
                                       GlobRepository repository, Directory directory,
                                       SeriesChartsColors colors) {
    super(offset, view, directory.get(DescriptionService.class), repository, directory, colors);
    complete(new OpenSeriesAmountEditionDialogAction(directory));
  }

  protected String getText(Glob seriesWrapper) {

    Integer itemId = seriesWrapper.get(SeriesWrapper.ITEM_ID);

    switch (SeriesWrapperType.get(seriesWrapper)) {
      case BUDGET_AREA:
        return getBudgetAreaLabelText(BudgetArea.get(itemId));

      case SERIES:
        return getSeriesButtonText(itemId);

      case SERIES_GROUP:
        return getSeriesGroupButtonText(itemId);

      case SUMMARY:
        return getSummaryLabelText(seriesWrapper);

      case SUB_SERIES:
        return getSubSeriesButtonText(itemId);

      default:
        throw new InvalidParameter("Unexpected type: " + SeriesWrapperType.get(seriesWrapper));
    }
  }

  protected Border getBorderForSeries(Glob wrapper) {
    return null;
  }

  protected String getDescription(Glob seriesWrapper) {
    return null;
  }

  private String getBudgetAreaLabelText(BudgetArea budgetArea) {
    Glob budgetStat = repository.find(KeyBuilder.create(BudgetStat.TYPE, referenceMonthId));
    if (budgetArea.equals(BudgetArea.UNCATEGORIZED)) {
      return format(budgetStat, BudgetStat.UNCATEGORIZED_ABS, budgetArea);
    }
    else if (budgetStat != null) {
      return format(budgetStat, BudgetStat.getSummary(budgetArea), budgetArea);
    }
    return "";
  }

  private String getSeriesButtonText(Integer itemId) {
    return getButtonText(itemId, SeriesType.SERIES, Series.TYPE, Series.BUDGET_AREA);
  }

  private String getSeriesGroupButtonText(Integer itemId) {
    return getButtonText(itemId, SeriesType.SERIES_GROUP, SeriesGroup.TYPE, SeriesGroup.BUDGET_AREA);
  }

  private String getButtonText(Integer itemId, SeriesType seriesType, GlobType type, IntegerField budgetAreaField) {
    Glob seriesStat = repository.find(KeyBuilder.init(SeriesStat.TYPE)
                                        .set(SeriesStat.ACCOUNT, Account.ALL_SUMMARY_ACCOUNT_ID)
                                        .set(SeriesStat.MONTH, referenceMonthId)
                                        .set(SeriesStat.TARGET_TYPE, seriesType.getId())
                                        .set(SeriesStat.TARGET, itemId)
                                        .get());
    if (seriesStat == null) {
      return "";
    }

    Glob target = repository.get(KeyBuilder.create(type, itemId));
    BudgetArea budgetArea = BudgetArea.get(target.get(budgetAreaField));
    Double value = seriesStat.get(SeriesStat.SUMMARY_AMOUNT);
    return format(value, budgetArea);
  }

  private String getSubSeriesButtonText(Integer itemId) {
    Glob subSeriesStat = repository.find(KeyBuilder.init(SubSeriesStat.TYPE)
                                           .set(SubSeriesStat.MONTH, referenceMonthId)
                                           .set(SubSeriesStat.SUB_SERIES, itemId)
                                           .get());
    if (subSeriesStat == null) {
      return "";
    }

    Glob subSeries = repository.get(KeyBuilder.create(SubSeries.TYPE, itemId));
    Glob series = repository.get(KeyBuilder.create(Series.TYPE, subSeries.get(SubSeries.SERIES)));
    BudgetArea budgetArea = BudgetArea.get(series.get(Series.BUDGET_AREA));
    Double value = subSeriesStat.get(SubSeriesStat.ACTUAL_AMOUNT);
    return format(value, budgetArea);
  }

  private String getSummaryLabelText(Glob seriesWrapper) {
    Integer id = seriesWrapper.get(SeriesWrapper.ID);
    if (id.equals(SeriesWrapper.BALANCE_SUMMARY_ID)) {
      Glob budgetStat = repository.find(KeyBuilder.create(BudgetStat.TYPE, referenceMonthId));
      return format(budgetStat, BudgetStat.MONTH_BALANCE, null);
    }

    if (id.equals(SeriesWrapper.MAIN_POSITION_SUMMARY_ID)) {
      Glob budgetStat = repository.find(KeyBuilder.create(AccountStat.ACCOUNT, Account.MAIN_SUMMARY_ACCOUNT_ID,
                                                   AccountStat.MONTH, referenceMonthId));
      return format(budgetStat, AccountStat.END_POSITION, null);
    }

    if (id.equals(SeriesWrapper.SAVINGS_POSITION_SUMMARY_ID)) {
      Glob budgetStat = SavingsBudgetStat.findSummary(referenceMonthId, repository);
      return format(budgetStat, SavingsBudgetStat.END_OF_MONTH_POSITION, null);
    }

    throw new InvalidParameter("Unexpected ID: " + id);
  }

  private String format(Glob glob, DoubleField field, BudgetArea budgetArea) {
    if (glob == null) {
      return "";
    }
    return format(glob.get(field, 0.), budgetArea);
  }

  private String format(Double value, BudgetArea budgetArea) {
    if (Amounts.isNullOrZero(value)) {
      return "";
    }
    if (budgetArea != null) {
      return Formatting.toString(value, budgetArea);
    }
    return Formatting.toString(value);
  }

  public GlobStringifier getStringifier() {
    return new AbstractGlobStringifier() {
      public String toString(Glob seriesWrapper, GlobRepository repository) {
        if (seriesWrapper == null) {
          return null;
        }
        return getText(seriesWrapper);
      }
    };
  }

  private class OpenSeriesAmountEditionDialogAction extends AbstractAction {
    private Directory directory;

    public OpenSeriesAmountEditionDialogAction(Directory directory) {
      this.directory = directory;
    }

    public void actionPerformed(ActionEvent e) {
      SeriesEditor.get(directory).showAmount(currentSeries, Collections.singleton(referenceMonthId));
    }
  }
}
