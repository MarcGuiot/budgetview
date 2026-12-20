package com.budgetview.desktop.description.stringifiers;

import com.budgetview.model.Account;
import com.budgetview.utils.Lang;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobStringifier;

import java.util.Comparator;

public class AccountStringifier implements GlobStringifier {
  public String toString(Glob account, GlobRepository repository) {
    if (account == null) {
      return "";
    }
    if (account.get(Account.ID).equals(Account.MAIN_SUMMARY_ACCOUNT_ID)) {
      return Lang.get("account.summary.main");
    }
    if (account.get(Account.ID).equals(Account.SAVINGS_SUMMARY_ACCOUNT_ID)) {
      return Lang.get("account.summary.savings");
    }
    if (account.get(Account.ID).equals(Account.ALL_SUMMARY_ACCOUNT_ID)) {
      return Lang.get("account.summary.all");
    }
    if (account.get(Account.ID).equals(Account.EXTERNAL_ACCOUNT_ID)) {
      return (Lang.get("seriesEdition.account.external"));
    }

    return account.get(Account.NAME);
  }

  public Comparator<Glob> getComparator(GlobRepository repository) {
    return new AccountComparator();
  }
}
