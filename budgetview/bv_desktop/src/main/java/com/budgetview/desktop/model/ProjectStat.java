package com.budgetview.desktop.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Project;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;

public class ProjectStat {
  public static GlobType TYPE;

  public static IntegerField PROJECT;
  public static DirectLink PROJECT_LINK;

  public static DoubleField ACTUAL_AMOUNT;

  public static DoubleField PLANNED_AMOUNT;

  public static IntegerField FIRST_MONTH;

  public static IntegerField LAST_MONTH;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectStat");
    PROJECT = builder.declareIntegerField("project", KeyField.ZERO);
    ACTUAL_AMOUNT = builder.declareDoubleField("actualAmount", DefaultDouble.create(0.00), DoublePrecision.create(4));
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount", DefaultDouble.create(0.00), DoublePrecision.create(4));
    FIRST_MONTH = builder.declareIntegerField("firstMonth");
    LAST_MONTH = builder.declareIntegerField("lastMonth");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROJECT_LINK = Links.first(PROJECT_LINK, linkModel.getDirectLinkBuilder(null, "project", false).add(PROJECT, Project.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }
}
