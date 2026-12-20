package com.budgetview.desktop.model;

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

public enum WeatherType implements GlobConstantContainer {
  SUNNY(0),
  CLOUDY(1),
  RAINY(2);

  public static GlobType TYPE;

  public static IntegerField ID;

  private final int id;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("weatherType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  WeatherType(int id) {
    this.id = id;
  }

  public Glob getGlob() {
    return ConstantGlobs.create(WeatherType.TYPE,
                            value(WeatherType.ID, id));
  }

  public Integer getId() {
    return id;
  }


  public static WeatherType get(Integer id) {
    if (id == null) {
      return null;
    }
    switch (id) {
      case 0:
        return SUNNY;
      case 1:
        return CLOUDY;
      case 2:
        return RAINY;
    }
    throw new InvalidData(id + " not associated to any enum value");
  }

  public boolean worseThan(WeatherType other) {
    return id > other.id;
  }

  public String getName() {
    return name().toLowerCase();
  }
}

