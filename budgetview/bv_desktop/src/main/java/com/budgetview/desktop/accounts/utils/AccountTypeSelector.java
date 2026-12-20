package com.budgetview.desktop.accounts.utils;

import com.budgetview.utils.Lang;
import org.globsframework.core.model.Glob;

public abstract class AccountTypeSelector {
  private String label;

  public AccountTypeSelector(String labelKey) {
    this.label = Lang.get(labelKey);
  }

  public abstract void apply();

  public abstract boolean isApplied(Glob account);

  public String toString() {
    return label;
  }
}
