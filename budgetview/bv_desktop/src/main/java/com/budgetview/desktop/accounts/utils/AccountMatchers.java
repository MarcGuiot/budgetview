package com.budgetview.desktop.accounts.utils;

import org.globsframework.utils.Dates;
import java.util.function.Predicate;
import com.budgetview.model.Account;
import com.budgetview.model.AccountCardType;
import com.budgetview.model.Month;
import com.budgetview.shared.model.AccountType;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.utils.Utils;

import java.util.Date;
import java.util.SortedSet;

public class AccountMatchers {

  public static Predicate<Glob> userOrSummaryMainAccounts(final Integer userAccountId) {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        Integer accountId = account.get(Account.ID);
        return Utils.equal(accountId, userAccountId) || Utils.equal(accountId, Account.MAIN_SUMMARY_ACCOUNT_ID);
      }
    };
  }

  public static Predicate<Glob> userOrSummaryMainAccounts() {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return Account.isUserOrSummaryMain(account) && !account.get(Account.CARD_TYPE).equals(AccountCardType.DEFERRED.getId());
      }
    };
  }

  public static Predicate<Glob> userOrAllAccounts() {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return Account.isUserCreatedAccountOrAll(account);
      }
    };
  }

  public static Predicate<Glob> activeUserCreatedAccounts(final SortedSet<Integer> monthIds) {
    if (monthIds.isEmpty()) {
      return GlobMatchers.NONE;
    }
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        if (!Account.isUserCreatedAccount(account)) {
          return false;
        }
        if (account.get(Account.CLOSED_DATE) != null) {
          Integer endMonth = Month.getMonthId(Dates.toDate(account.get(Account.CLOSED_DATE)));
          if (endMonth < monthIds.first()) {
            return false;
          }
        }
        if (account.get(Account.OPEN_DATE) != null) {
          Integer openMonth = Month.getMonthId(Dates.toDate(account.get(Account.OPEN_DATE)));
          if (openMonth > monthIds.last()) {
            return false;
          }
        }
        return true;
      }
    };
  }

  public static Predicate<Glob> activeMainAccountsForPlannedTransactions(final Integer monthId) {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        if (account.get(Account.CARD_TYPE).equals(AccountCardType.DEFERRED.getId())) {
          return false;
        }
        if (!Account.isUserCreatedMainAccount(account)) {
          return false;
        }
        if (account.get(Account.CLOSED_DATE) != null) {
          Integer endMonth = Month.getMonthId(Dates.toDate(account.get(Account.CLOSED_DATE)));
          if (endMonth < monthId) {
            return false;
          }
        }
        if (account.get(Account.OPEN_DATE) != null) {
          Integer openMonth = Month.getMonthId(Dates.toDate(account.get(Account.OPEN_DATE)));
          if (openMonth > monthId) {
            return false;
          }
        }
        return true;
      }
    };
  }

  public static Predicate<Glob> activeUserCreatedMainAccounts(final SortedSet<Integer> monthIds) {
    if (monthIds.isEmpty()) {
      return GlobMatchers.NONE;
    }
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        if (!Account.isUserCreatedMainAccount(account)) {
          return false;
        }
        if (account.get(Account.CLOSED_DATE) != null) {
          Integer endMonth = Month.getMonthId(Dates.toDate(account.get(Account.CLOSED_DATE)));
          if (endMonth < monthIds.first()) {
            return false;
          }
        }
        if (account.get(Account.OPEN_DATE) != null) {
          Integer openMonth = Month.getMonthId(Dates.toDate(account.get(Account.OPEN_DATE)));
          if (openMonth > monthIds.last()) {
            return false;
          }
        }
        return true;
      }
    };
  }

  public static Predicate<Glob> activeUserCreatedSavingsAccounts(final SortedSet<Integer> monthIds) {
    if (monthIds.isEmpty()) {
      return GlobMatchers.NONE;
    }
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        if (!Account.isUserCreatedSavingsAccount(account)) {
          return false;
        }
        if (account.get(Account.CLOSED_DATE) != null) {
          Integer endMonth = Month.getMonthId(Dates.toDate(account.get(Account.CLOSED_DATE)));
          if (endMonth < monthIds.first()) {
            return false;
          }
        }
        if (account.get(Account.OPEN_DATE) != null) {
          Integer openMonth = Month.getMonthId(Dates.toDate(account.get(Account.OPEN_DATE)));
          if (openMonth > monthIds.last()) {
            return false;
          }
        }
        return true;
      }
    };
  }

  public static Predicate<Glob> accountsNotClosedAsOf(final Date date) {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        Date endDate = Dates.toDate(account.get(Account.CLOSED_DATE));
        return endDate == null || endDate.after(date);
      }
    };
  }

  public static Predicate<Glob> userCreatedAccounts() {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return Account.isUserCreatedAccount(account);
      }
    };
  }

  public static Predicate<Glob> userCreatedAccounts(final AccountType type) {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return Account.isUserCreatedAccount(account) && type.getId().equals(account.get(Account.ACCOUNT_TYPE));
      }
    };
  }

  public static Predicate<Glob> userCreatedMainAccounts() {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return Account.isUserCreatedMainAccount(account);
      }
    };
  }

  public static Predicate<Glob> userCreatedSavingsAccounts() {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return Account.isUserCreatedSavingsAccount(account);
      }
    };
  }

  public static Predicate<Glob> nonSummaryAccounts() {
    return new Predicate<Glob>() {
      public boolean test(Glob account) {
        return account != null &&
               !Account.SUMMARY_ACCOUNT_IDS.contains(account.get(Account.ID));
      }
    };
  }
}
