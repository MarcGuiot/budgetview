package com.budgetview.desktop.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.ProjectItem;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DoubleField;

public class ProjectItemStat {
  public static GlobType TYPE;

  public static IntegerField PROJECT_ITEM;
  public static DirectLink PROJECT_ITEM_LINK;

  public static DoubleField ACTUAL_AMOUNT;

  public static DoubleField PLANNED_AMOUNT;

  public static BooleanField CATEGORIZATION_WARNING;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectItemStat");
    PROJECT_ITEM = builder.declareIntegerField("projectItem", KeyField.ZERO);
    ACTUAL_AMOUNT = builder.declareDoubleField("actualAmount", DefaultDouble.create(0.00), DoublePrecision.create(4));
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount", DefaultDouble.create(0.00), DoublePrecision.create(4));
    CATEGORIZATION_WARNING = builder.declareBooleanField("categorizationWarning", DefaultBoolean.create(false));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROJECT_ITEM_LINK = Links.first(PROJECT_ITEM_LINK, linkModel.getDirectLinkBuilder(null, "projectItem", false).add(PROJECT_ITEM, ProjectItem.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }
}
