package com.budgetview.model;

import com.budgetview.desktop.description.Formatting;
import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;

public class Day {
  public static GlobType TYPE;

  @Key
  @Target(Month.class)
  public static LinkField MONTH;

  @Key
  public static IntegerField DAY;

  static {
    TypeLoader.init(Day.class, "day");
  }

  public static String getFullLabel(org.globsframework.core.model.Key dayKey) {
    int month = dayKey.get(Day.MONTH);
    int day = dayKey.get(Day.DAY);
    return Formatting.getFullLabel(month, day);
  }
}
