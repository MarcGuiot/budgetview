package com.budgetview.analytics.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import static org.globsframework.core.model.FieldValue.value;

public enum LogEntryType implements GlobConstantContainer {
  NEW_USER(1),
  KNOWN_USER(2),
  LICENCE_CHECK(3),
  DIFFERENT_CODE(4),
  PURCHASE(5);

  public static GlobType TYPE;

  public static IntegerField ID;

  private int id;

  LogEntryType(int id) {
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("commandType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(LogEntryType.TYPE,
                            value(LogEntryType.ID, id));
  }

  public Integer getId() {
    return id;
  }

  public static LogEntryType get(Integer id) {
    switch (id) {
      case 1:
        return NEW_USER;
      case 2:
        return KNOWN_USER;
      case 3:
        return LICENCE_CHECK;
      case 4:
        return DIFFERENT_CODE;
      case 5:
        return PURCHASE;
    }
    throw new InvalidParameter("No entry type found for value: " + id);
  }
}
