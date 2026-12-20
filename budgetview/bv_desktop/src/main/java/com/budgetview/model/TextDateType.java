package com.budgetview.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import com.budgetview.utils.Lang;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.exceptions.InvalidData;

import java.util.Locale;

import static org.globsframework.core.model.FieldValue.value;

public enum TextDateType implements GlobConstantContainer {
  DAY_MONTH_YEAR(0, "textDateType.dayMonthYear", "{2} {1} {0}"),
  MONTH_DAY_YEAR(1, "textDateType.monthDayYear", "{1} {2}, {0}");

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static StringField FORMAT;

  private int id;
  private String formatKey;
  private String format;

  TextDateType(int id, String formatKey, String format) {
    this.id = id;
    this.formatKey = formatKey;
    this.format = format;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("textDateType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    FORMAT = builder.declareStringField("format");
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(TextDateType.TYPE,
                            value(TextDateType.ID, id),
                            value(TextDateType.NAME, getLabel()),
                            value(TextDateType.FORMAT, format));
  }

  public static TextDateType get(int id) {
    switch (id) {
      case 0:
        return DAY_MONTH_YEAR;
      case 1:
        return MONTH_DAY_YEAR;
    }
    throw new InvalidData(id + " not associated to any TextDateType enum value");
  }

  public Integer getId() {
    return id;
  }

  public String getLabel() {
    return Lang.get(formatKey);
  }

  public String getFormat() {
    return format;
  }

  public static TextDateType getDefault() {
    Locale locale = Lang.getLocale();
    if (locale.equals(Lang.FR) || locale.equals(Locale.FRANCE)) {
      return DAY_MONTH_YEAR;
    }
    else {
      return MONTH_DAY_YEAR;
    }
  }
}
