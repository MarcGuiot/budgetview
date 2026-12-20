package com.budgetview.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.exceptions.InvalidData;

import static org.globsframework.core.model.FieldValue.value;

public enum ImportType implements GlobConstantContainer {
  OFX(0),
  QIF(1),
  JSON(2),
  CSV(3);

  public static GlobType TYPE;

  public static IntegerField ID;

  private final int id;

  ImportType(int id) {
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("importType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(ImportType.TYPE, value(ImportType.ID, id));
  }

  public int getId() {
    return id;
  }

  public static ImportType get(Integer id) {
    if (id == null) {
      return null;
    }
    switch (id) {
      case 0: return OFX;
      case 1: return QIF;
      case 2: return JSON;
      case 3: return CSV;
    }
    throw new InvalidData("Unexpected import type:" + id);
  }
}
