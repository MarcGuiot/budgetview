package com.budgetview.desktop.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.model.Month;
import com.budgetview.model.SubSeries;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;

public class SubSeriesStat {
  public static GlobType TYPE;

  public static IntegerField SUB_SERIES;
  public static DirectLink SUB_SERIES_LINK;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static DoubleField ACTUAL_AMOUNT;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("subSeriesStat");
    SUB_SERIES = builder.declareIntegerField("subSeries", KeyField.ZERO);
    MONTH = builder.declareIntegerField("month", KeyField.ONE);
    ACTUAL_AMOUNT = builder.declareDoubleField("actualAmount", DefaultDouble.create(0.00));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        SUB_SERIES_LINK = Links.first(SUB_SERIES_LINK, linkModel.getDirectLinkBuilder(null, "subSeries", false).add(SUB_SERIES, SubSeries.ID).publish());
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
    });
    TYPE = builder.build();
  }

  public static org.globsframework.core.model.Key createKey(Integer subSeriesId, Integer month) {
    return KeyBuilder.create(SUB_SERIES, subSeriesId,
                                               MONTH, month);
  }
}
