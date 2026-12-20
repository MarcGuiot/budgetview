package com.budgetview.desktop.transactions.search;

import java.util.function.Predicate;
import com.budgetview.desktop.components.filtering.FilterManager;
import com.budgetview.desktop.components.filtering.components.TextFilterPanel;
import com.budgetview.desktop.description.stringifiers.TransactionSeriesStringifier;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.core.directory.Directory;

import java.util.Map;
import java.util.WeakHashMap;

import static org.globsframework.core.model.utils.GlobMatchers.fieldContainsIgnoreCaseAndAccents;
import static org.globsframework.core.model.utils.GlobMatchers.or;

public class TransactionFilterPanel extends TextFilterPanel {
  private static DescriptionService descriptionService;

  public TransactionFilterPanel(FilterManager filterSet, GlobRepository repository, Directory directory) {
    super(filterSet, repository, directory);
    descriptionService = directory.get(DescriptionService.class);
  }

  protected Predicate<Glob> createMatcher(String searchFilter) {
    searchFilter = searchFilter.toLowerCase();
    return or(fieldContainsIgnoreCaseAndAccents(Transaction.ORIGINAL_LABEL, searchFilter),
              fieldContainsIgnoreCaseAndAccents(Transaction.LABEL, searchFilter),
              fieldContainsIgnoreCaseAndAccents(Transaction.NOTE, searchFilter),
              new AmountMatcher(searchFilter, descriptionService),
              new SeriesMatcher(searchFilter));
  }

  private class AmountMatcher implements Predicate<Glob> {
    final GlobStringifier amountStringifier;
    private final String searchFilter;

    public AmountMatcher(String searchFilter, DescriptionService descriptionService) {
      this.searchFilter = searchFilter;
      amountStringifier = descriptionService.getStringifier(Transaction.AMOUNT);
    }

    public boolean test(Glob item) {
      String text = amountStringifier.toString(item, repository);
      return text != null && text.contains(searchFilter);
    }
  }

  private class SeriesMatcher implements Predicate<Glob> {
    private Map<Integer, String> seriesNamesCache;
    private Map<Integer, String> subSeriesNamesCache;
    private final GlobStringifier seriesNameStringifier;
    private final String searchFilter;

    public SeriesMatcher(String searchFilter) {
      this.searchFilter = searchFilter.toLowerCase();
      seriesNamesCache = new WeakHashMap<Integer, String>();
      subSeriesNamesCache = new WeakHashMap<Integer, String>();
      seriesNameStringifier = new TransactionSeriesStringifier();
    }

    public boolean test(Glob transaction) {
      Integer subSeriesId = transaction.get(Transaction.SUB_SERIES);
      String text =
        subSeriesId != null ?
        getSubSeriesText(transaction, subSeriesId, repository) :
        getSeriesText(transaction, repository);
      return text != null && text.toLowerCase().contains(searchFilter);
    }

    private String getSeriesText(Glob transaction, GlobRepository repository) {
      String seriesName = seriesNamesCache.get(transaction.get(Transaction.SERIES));
      if (seriesName == null) {
        seriesName = seriesNameStringifier.toString(transaction, repository);
        seriesNamesCache.put(transaction.get(Transaction.SERIES), seriesName);
      }
      return seriesName;
    }

    private String getSubSeriesText(Glob transaction, Integer subSeriesId, GlobRepository repository) {
      String seriesName = subSeriesNamesCache.get(subSeriesId);
      if (seriesName == null) {
        seriesName = seriesNameStringifier.toString(transaction, repository);
        subSeriesNamesCache.put(subSeriesId, seriesName);
      }
      return seriesName;
    }
  }
}
