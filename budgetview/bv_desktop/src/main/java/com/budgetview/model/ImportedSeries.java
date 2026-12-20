package com.budgetview.model;

import org.globsframework.support.GlobModels;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;

public class ImportedSeries {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static IntegerField BUDGET_AREA;
  public static DirectLink BUDGET_AREA_LINK;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  public static IntegerField SUB_SERIES;
  public static DirectLink SUB_SERIES_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("importedSeries");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name");
    BUDGET_AREA = builder.declareIntegerField("budgetArea", DefaultInteger.create(2), Required.UNIQUE_GLOB);
    SERIES = builder.declareIntegerField("series");
    SUB_SERIES = builder.declareIntegerField("subSeries");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BUDGET_AREA_LINK = Links.first(BUDGET_AREA_LINK, linkModel.getDirectLinkBuilder(null, "budgetArea", true).add(BUDGET_AREA, BudgetArea.ID).publish());
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", false).add(SERIES, Series.ID).publish());
        SUB_SERIES_LINK = Links.first(SUB_SERIES_LINK, linkModel.getDirectLinkBuilder(null, "subSeries", false).add(SUB_SERIES, SubSeries.ID).publish());
    });
    TYPE = builder.build();
    GlobModels.publishLinks(TYPE);
  }

}
