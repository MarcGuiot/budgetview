package com.budgetview.desktop.series.view;

import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import com.budgetview.model.SubSeries;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.utils.Lang;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.model.format.utils.AbstractGlobStringifier;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.InvalidParameter;

public class SeriesWrapperStringifier extends AbstractGlobStringifier {
  private GlobStringifier seriesStringifier;
  private final GlobStringifier seriesGroupStringifier;
  private GlobStringifier subSeriesStringifier;
  private GlobStringifier budgetAreaStringifier;
  private GlobRepository parentRepository;

  public SeriesWrapperStringifier(GlobRepository parentRepository, Directory directory) {
    this.parentRepository = parentRepository;

    DescriptionService descriptionService = directory.get(DescriptionService.class);
    seriesStringifier = descriptionService.getStringifier(Series.TYPE);
    seriesGroupStringifier = descriptionService.getStringifier(SeriesGroup.TYPE);
    subSeriesStringifier = descriptionService.getStringifier(SubSeries.TYPE);
    budgetAreaStringifier = descriptionService.getStringifier(BudgetArea.TYPE);
  }

  public String toString(Glob wrapper, GlobRepository repository) {
    switch (SeriesWrapperType.get(wrapper)) {

      case BUDGET_AREA:
        Glob budgetArea = parentRepository.find(KeyBuilder.create(BudgetArea.TYPE, wrapper.get(SeriesWrapper.ITEM_ID)));
        if (budgetArea == null) {
          return "";
        }
        return budgetAreaStringifier.toString(budgetArea, repository);

      case SERIES:
        Glob series = parentRepository.find(KeyBuilder.create(Series.TYPE, wrapper.get(SeriesWrapper.ITEM_ID)));
        if (series == null) {
          return "";
        }
        return seriesStringifier.toString(series, repository);

      case SERIES_GROUP:
        Glob seriesGroup = parentRepository.find(KeyBuilder.create(SeriesGroup.TYPE, wrapper.get(SeriesWrapper.ITEM_ID)));
        if (seriesGroup == null) {
          return "";
        }
        return seriesGroupStringifier.toString(seriesGroup, repository);

      case SUB_SERIES:
        Glob subSeries = parentRepository.find(KeyBuilder.create(SubSeries.TYPE, wrapper.get(SeriesWrapper.ITEM_ID)));
        if (subSeries == null) {
          return "";
        }
        return subSeriesStringifier.toString(subSeries, repository);

      case SUMMARY:
        Integer id = wrapper.get(SeriesWrapper.ID);
        if (id.equals(SeriesWrapper.BALANCE_SUMMARY_ID)) {
          return Lang.get("seriesWrapper.balanceSummary");
        }
        if (id.equals(SeriesWrapper.MAIN_POSITION_SUMMARY_ID)) {
          return Lang.get("seriesWrapper.mainSummary");
        }
        if (id.equals(SeriesWrapper.SAVINGS_POSITION_SUMMARY_ID)) {
          return Lang.get("seriesWrapper.savingsSummary");
        }

      default:
        throw new InvalidParameter("Unexpected case: " + wrapper);
    }

  }
}
