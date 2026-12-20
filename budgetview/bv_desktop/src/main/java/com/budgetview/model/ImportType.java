package com.budgetview.model;

import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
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

  @Key
  public static IntegerField ID;

  private final int id;

  ImportType(int id) {
    this.id = id;
  }

  static {
    TypeLoader.init(ImportType.class, "importType");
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
