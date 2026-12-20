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

public enum NumericDateType implements GlobConstantContainer {
  YYYY_MM_DD(0, "numericDateType.yyyymmdd", "yyyy/MM/dd", "{0}/{1}/{2}"),
  MM_DD_YYYY(1, "numericDateType.mmddyyyy", "MM/dd/yyyy", "{1}/{2}/{0}"),
  DD_MM_YYYY(2, "numericDateType.ddmmyyyy", "dd/MM/yyyy", "{2}/{1}/{0}");

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static StringField FORMAT;
  public static StringField MESSAGE_FORMAT;

  private int id;
  private String formatKey;
  private String format;
  private String messageFormat;

  NumericDateType(int id, String formatKey, String format, String messageFormat) {
    this.id = id;
    this.formatKey = formatKey;
    this.format = format;
    this.messageFormat = messageFormat;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("numericDateType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    FORMAT = builder.declareStringField("format");
    MESSAGE_FORMAT = builder.declareStringField("messageFormat");
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(NumericDateType.TYPE,
                            value(NumericDateType.ID, id),
                            value(NumericDateType.NAME, getLabel()),
                            value(NumericDateType.FORMAT, format),
                            value(NumericDateType.MESSAGE_FORMAT, messageFormat));
  }

  public Integer getId() {
    return id;
  }

  public String getFormat() {
    return format;
  }

  public String getMessageFormat() {
    return messageFormat;
  }

  public String getLabel() {
    return Lang.get(formatKey);
  }

  public static NumericDateType get(int id) {
    switch (id) {
      case 0:
        return YYYY_MM_DD;
      case 1:
        return MM_DD_YYYY;
      case 2:
        return DD_MM_YYYY;
    }
    throw new InvalidData(id + " not associated to any NumericDateType enum value");
  }

  public static NumericDateType getDefault() {
    Locale locale = Lang.getLocale();
    if (locale.equals(Lang.FR) || locale.equals(Locale.FRANCE)) {
      return DD_MM_YYYY;
    }
    else if (locale.equals(Lang.EN) || locale.equals(Locale.ENGLISH)) {
      return MM_DD_YYYY;
    }
    else {
      return YYYY_MM_DD;
    }
  }
}
