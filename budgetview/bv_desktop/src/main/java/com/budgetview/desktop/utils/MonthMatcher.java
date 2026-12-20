package com.budgetview.desktop.utils;


import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import java.util.Set;

public interface MonthMatcher extends Predicate<Glob> {
  void filterMonths(Set<Integer> monthIds);
}
