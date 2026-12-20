package com.budgetview.desktop.transactions.utils;

import org.globsframework.utils.Dates;
import java.util.function.Predicate;
import com.budgetview.model.*;
import com.budgetview.shared.model.AccountType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.utils.Utils;

import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.*;

public class TransactionMatchers {
  public static Predicate<Glob> transactionsForMainAccounts(GlobRepository repository) {
    return transactionsForAccounts(Collections.singleton(Account.MAIN_SUMMARY_ACCOUNT_ID), repository);
  }

  public static Predicate<Glob> transactionsForSavingsAccounts(GlobRepository repository) {
    return transactionsForAccounts(Collections.singleton(Account.SAVINGS_SUMMARY_ACCOUNT_ID), repository);
  }

  public static Predicate<Glob> transactionsForAccount(Integer accountId) {
    return GlobMatchers.fieldEquals(Transaction.ACCOUNT, accountId);
  }

  public static Predicate<Glob> transactionsForAccounts(Set<Integer> accountIds, GlobRepository repository) {
    if (accountIds.contains(Account.ALL_SUMMARY_ACCOUNT_ID)) {
      return GlobMatchers.ALL;
    }

    accountIds = new HashSet<Integer>(accountIds);
    if (accountIds.contains(Account.MAIN_SUMMARY_ACCOUNT_ID)) {
      accountIds.addAll(
        GlobList.of(repository.getAll(Account.TYPE)).filterSelf(
          not(fieldEquals(Account.ACCOUNT_TYPE, AccountType.SAVINGS.getId())), repository)
          .getValueSet(Account.ID));
    }
    if (accountIds.contains(Account.SAVINGS_SUMMARY_ACCOUNT_ID)) {
      accountIds.addAll(
        GlobList.of(repository.getAll(Account.TYPE))
          .filterSelf(fieldEquals(Account.ACCOUNT_TYPE, AccountType.SAVINGS.getId()), repository)
          .getValueSet(Account.ID));
    }
    return GlobMatchers.contained(Transaction.ACCOUNT, accountIds);
  }

  public static Predicate<Glob> transactionsForMonths(Set<Integer> months) {
    return GlobMatchers.contained(Transaction.BUDGET_MONTH, months);
  }

  public static Predicate<Glob> transactionsForBudgetAreas(final Set<Integer> budgetAreaIds, final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob transaction) {
        Glob series = repository.findLinkTarget(transaction, Transaction.SERIES_LINK);
        return (series != null) && budgetAreaIds.contains(series.get(Series.BUDGET_AREA));
      }

      public String toString() {
        return "transactions for BudgetAreas " + budgetAreaIds;
      }
    };
  }

  public static Predicate<Glob> transactionsForSeries(final Integer targetSeriesId) {
    return new Predicate<Glob>() {
      public boolean test(Glob transaction) {
        Integer seriesId = transaction.get(Transaction.SERIES);
        return Utils.equal(targetSeriesId, seriesId);
      }

      public String toString() {
        return "transaction for series " + targetSeriesId;
      }
    };
  }

  public static Predicate<Glob> transactionsForSeries(final Set<Integer> targetSeries) {
    return new Predicate<Glob>() {
      public boolean test(Glob transaction) {
        Integer seriesId = transaction.get(Transaction.SERIES);
        return targetSeries.contains(seriesId);
      }

      public String toString() {
        return "transaction for series " + targetSeries;
      }
    };
  }

  public static Predicate<Glob> uncategorized() {
    return and(fieldEquals(Transaction.SERIES, Series.UNCATEGORIZED_SERIES_ID),
               isNotTrue(Transaction.PLANNED),
               not(fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.OPEN_ACCOUNT_EVENT.getId())),
               not(fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.CLOSE_ACCOUNT_EVENT.getId())));
  }

  public static Predicate<Glob> categorizedTransactions() {
    return and(isNotNull(Transaction.SERIES),
               not(fieldEquals(Transaction.SERIES, Series.UNCATEGORIZED_SERIES_ID)),
               isNotTrue(Transaction.PLANNED)
    );
  }

  public static Predicate<Glob> exportableTransactions() {
    return and(
      isNotTrue(Transaction.PLANNED),
      isNotTrue(Transaction.MIRROR)
    );
  }

  public static Predicate<Glob> transactionsToReconcile() {
    return new Predicate<Glob>() {
      public boolean test(Glob transaction) {
        return transaction != null && transaction.isTrue(Transaction.TO_RECONCILE);
      }
    };
  }

  public static Predicate<Glob> missingReconciliationAnnotation(final Set<Key> reconciledTransactions, final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob transaction) {
        if (transaction == null) {
          return false;
        }
        Glob source = repository.findLinkTarget(transaction, Transaction.SPLIT_SOURCE_LINK);
        if (source != null) {
          return !source.isTrue(Transaction.RECONCILIATION_ANNOTATION_SET) || reconciledTransactions.contains(source.getKey());
        }
        return !transaction.isTrue(Transaction.RECONCILIATION_ANNOTATION_SET) || reconciledTransactions.contains(transaction.getKey());
      }
    };
  }

  public static Predicate<Glob> realTransactions() {
    return and(isNotTrue(Transaction.TO_RECONCILE),
               isFalse(Transaction.PLANNED),
               not(GlobMatchers.fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.OPEN_ACCOUNT_EVENT.getId())),
               not(GlobMatchers.fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.CLOSE_ACCOUNT_EVENT.getId())));
  }

  public static Predicate<Glob> realTransactions(int accountId) {
    return and(GlobMatchers.fieldEquals(Transaction.ACCOUNT, accountId),
               isNotTrue(Transaction.TO_RECONCILE),
               isFalse(Transaction.PLANNED),
               not(GlobMatchers.fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.OPEN_ACCOUNT_EVENT.getId())),
               not(GlobMatchers.fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.CLOSE_ACCOUNT_EVENT.getId())));
  }

  public static Predicate<Glob> realTransactions(int accountId, int monthId, int day) {
    return and(realTransactions(accountId),
               or(GlobMatchers.fieldStrictlyLessThan(Transaction.POSITION_MONTH, monthId),
                  and(fieldEquals(Transaction.POSITION_MONTH, monthId),
                      fieldLessOrEqual(Transaction.POSITION_DAY, day))));
  }

  public static Predicate<Glob> uncategorizedForAccounts(Set<Integer> selectedAccounts) {
    return and(fieldEquals(Transaction.SERIES, Series.UNCATEGORIZED_SERIES_ID),
               fieldIn(Transaction.ACCOUNT, selectedAccounts),
               userCreated());
  }

  public static Predicate<Glob> userCreated() {
    return and(not(fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.OPEN_ACCOUNT_EVENT.getId())),
               not(fieldEquals(Transaction.TRANSACTION_TYPE, TransactionType.CLOSE_ACCOUNT_EVENT.getId())),
               isFalse(Transaction.PLANNED),
               isFalse(Transaction.MIRROR));
  }

  public static Predicate<Glob> uncategorizedForMonths(Set<Integer> selectedMonthIds) {
    return and(fieldEquals(Transaction.SERIES, Series.UNCATEGORIZED_SERIES_ID),
               fieldIn(Transaction.BUDGET_MONTH, selectedMonthIds));
  }

  public static class AccountDateMatcher implements Predicate<Glob> {
    private Set<Integer> months = new HashSet<Integer>();

    public AccountDateMatcher(GlobList months) {
      this(months.getValueSet(Month.ID));
    }

    public AccountDateMatcher(Set<Integer> months) {
      this.months = months;
    }

    public boolean test(Glob item) {
      Date startDate = Dates.toDate(item.get(Account.OPEN_DATE));
      Date endDate = Dates.toDate(item.get(Account.CLOSED_DATE));
      if (startDate == null && endDate == null) {
        return true;
      }
      if (startDate != null && endDate != null) {
        int startMonthId = Month.getMonthId(startDate);
        int endMonthId = Month.getMonthId(endDate);
        for (Integer month : months) {
          if (month >= startMonthId && month <= endMonthId) {
            return true;
          }
        }
        return false;
      }
      if (startDate != null) {
        int startMonthId = Month.getMonthId(startDate);
        for (Integer month : months) {
          if (month >= startMonthId) {
            return true;
          }
        }
        return false;
      }
      // endDate != null
      int endMonthId = Month.getMonthId(endDate);
      for (Integer month : months) {
        if (month <= endMonthId) {
          return true;
        }
      }
      return false;
    }

    public String toString() {
      return "AccountDateMatcher" + months;
    }
  }
}
