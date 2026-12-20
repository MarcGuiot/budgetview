package com.budgetview.desktop.series.view;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import static org.globsframework.core.model.FieldValue.value;

public enum SeriesWrapperType implements GlobConstantContainer {
  SERIES(1),
  SERIES_GROUP(2),
  SUB_SERIES(3),
  BUDGET_AREA(4),
  SUMMARY(5);

  public static GlobType TYPE;

  public static IntegerField ID;

  private int id;

  private SeriesWrapperType(int id) {
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("SeriesWrapperType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(SeriesWrapperType.TYPE, value(SeriesWrapperType.ID, id));
  }

  public Integer getId() {
    return id;
  }

  public org.globsframework.core.model.Key getKey() {
    return KeyBuilder.create(SeriesWrapperType.TYPE, id);
  }

  public static SeriesWrapperType get(Glob wrapper) {
    return get(wrapper.get(SeriesWrapper.ITEM_TYPE));
  }

  public static SeriesWrapperType get(int id) {
    switch (id) {
      case 1:
        return SERIES;
      case 2:
        return SERIES_GROUP;
      case 3:
        return SUB_SERIES;
      case 4:
        return BUDGET_AREA;
      case 5:
        return SUMMARY;
    }
    throw new ItemNotFound(id + " is not associated to any SeriesWrapperType enum value");
  }

  public boolean isOfType(Glob wrapper) {
    return (wrapper != null) && (id == wrapper.get(SeriesWrapper.ITEM_TYPE));
  }
}