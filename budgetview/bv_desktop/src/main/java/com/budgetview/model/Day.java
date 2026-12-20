package com.budgetview.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.desktop.description.Formatting;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;

public class Day {
  public static GlobType TYPE;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static IntegerField DAY;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("day");
    MONTH = builder.declareIntegerField("month", KeyField.ZERO);
    DAY = builder.declareIntegerField("day", KeyField.ONE);
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }

  public static String getFullLabel(org.globsframework.core.model.Key dayKey) {
    int month = dayKey.get(Day.MONTH);
    int day = dayKey.get(Day.DAY);
    return Formatting.getFullLabel(month, day);
  }
}
