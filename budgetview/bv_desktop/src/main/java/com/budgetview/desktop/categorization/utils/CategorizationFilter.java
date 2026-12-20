package com.budgetview.desktop.categorization.utils;

import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;

public interface CategorizationFilter extends Predicate<Glob> {
  void filterForTransactions(GlobList transactions);
}
