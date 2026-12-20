package com.budgetview.desktop.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import com.budgetview.utils.Lang;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import static org.globsframework.core.model.FieldValue.value;

public enum Card implements GlobConstantContainer {
  DASHBOARD("home", 0),
  CATEGORIZATION("categorization", 1),
  BUDGET("budget", 2),
  ANALYSIS("analysis", 3),
  DATA("data", 4),
  PROJECTS("projects", 5);
//  ADDONS("addons", 6);

  public static GlobType TYPE;

  public static IntegerField ID;

  private int id;
  private String name;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("card");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  Card(String name, int id) {
    this.name = name;
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public String getLabel() {
    return Lang.get("cards." + getName());
  }

  public String getDescription() {
    return Lang.get("cards." + getName() + ".description");
  }

  public Glob getGlob() {
    return ConstantGlobs.create(Card.TYPE, value(ID, id));
  }

  public static Card get(FieldValues cardValues) {
    return get(cardValues.get(Card.ID));
  }

  public static Card get(int id) {
    switch (id) {
      case 0:
        return DASHBOARD;
      case 1:
        return CATEGORIZATION;
      case 2:
        return BUDGET;
      case 3:
        return ANALYSIS;
      case 4:
        return DATA;
      case 5:
        return PROJECTS;
//      case 6:
//        return ADDONS;
    }
    throw new ItemNotFound(id + " is not associated to any Card enum value");
  }

  public static Card get(String name) {
    return Card.valueOf(Strings.toNiceUpperCase(name));
  }

  public org.globsframework.core.model.Key getKey() {
    return KeyBuilder.newKey(Card.TYPE, id);
  }

  public int getId() {
    return id;
  }
}
