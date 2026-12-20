package com.budgetview.shared.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import static org.globsframework.core.model.FieldValue.value;

import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.utils.exceptions.ItemNotFound;

public enum AccountType implements GlobConstantContainer {
  MAIN("MAIN", 1),
  SAVINGS("SAVINGS", 2);

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  private String name;
  private int id;

  AccountType(String name, int id) {
    this.name = name;
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(AccountType.TYPE,
                            value(AccountType.ID, id),
                            value(AccountType.NAME, getName()));
  }

  public String getName() {
    return Strings.toNiceLowerCase(name);
  }

  public static AccountType get(int id) {
    switch (id) {
      case 1:
        return MAIN;
      case 2:
        return SAVINGS;
    }
    throw new ItemNotFound(id + " not associated to any AccountType enum value");
  }

  public static AccountType get(String name) {
    for (AccountType type : values()) {
      if (type.name.equalsIgnoreCase(name)) {
        return type;
      }
    }
    throw new ItemNotFound(name + " not associated to any AccountType enum value");
  }

  public Integer getId() {
    return id;
  }

  public org.globsframework.core.model.Key getKey() {
    return KeyBuilder.create(AccountType.TYPE, id);
  }
}