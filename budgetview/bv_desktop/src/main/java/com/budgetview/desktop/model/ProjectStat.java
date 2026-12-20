package com.budgetview.desktop.model;

import com.budgetview.model.Project;
import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;

public class ProjectStat {
  public static GlobType TYPE;

  @Key @Target(Project.class)
  public static LinkField PROJECT;

  @DefaultDouble(0.00)
  @DoublePrecision(4)
  public static DoubleField ACTUAL_AMOUNT;

  @DefaultDouble(0.00)
  @DoublePrecision(4)
  public static DoubleField PLANNED_AMOUNT;

  public static IntegerField FIRST_MONTH;

  public static IntegerField LAST_MONTH;

  static {
    TypeLoader.init(ProjectStat.class, "projectStat");
  }
}
