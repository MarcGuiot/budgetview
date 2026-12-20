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
import org.globsframework.core.utils.exceptions.ItemNotFound;

import static org.globsframework.core.model.FieldValue.value;

public enum SeriesOrder implements GlobConstantContainer {
  DEFAULT(0),
  NAME_ASCENDING(1),
  NAME_DESCENDING(2),
  REAL_AMOUNT_ASCENDING(3),
  REAL_AMOUNT_DESCENDING(4),
  PLANNED_AMOUNT_ASCENDING(5),
  PLANNED_AMOUNT_DESCENDING(6);

  public static GlobType TYPE;

  public static IntegerField ID;

  private int id;

  SeriesOrder(int id) {
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("seriesOrder");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(SeriesOrder.TYPE, value(SeriesOrder.ID, id));
  }

  public boolean isAscending() {
    return (id % 2) == 0;
  }

  public static SeriesOrder get(int id) {
    for (SeriesOrder seriesOrder : values()) {
      if (seriesOrder.id == id) {
        return seriesOrder;
      }
    }
    throw new ItemNotFound("No SeriesOrder found for id: " + id);
  }

  public Integer getId() {
    return id;
  }
}
