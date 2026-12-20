package com.budgetview.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.utils.Lang;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.Glob;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import static org.globsframework.core.model.FieldValue.value;

public enum AccountCardType implements GlobConstantContainer {
  NOT_A_CARD("NOT_A_CARD", 0),
  UNDEFINED("UNDEFINED", 1),
  DEFERRED("DEFERRED", 2),
  CREDIT("CREDIT", 3);

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  private String name;
  private int id;

  AccountCardType(String name, int id) {
    this.name = name;
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountCardType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(AccountCardType.TYPE,
                            value(AccountCardType.ID, id),
                            value(AccountCardType.NAME, getName()));
  }

  public String getName() {
    return Strings.toNiceLowerCase(name);
  }

  public String getLabel() {
    return Lang.get("accountCardType." + Strings.toNiceLowerCase(name));
  }

  public static AccountCardType get(Glob account) {
    return get(account.get(Account.CARD_TYPE));
  }

  public static AccountCardType get(Integer id) {
    if (id == null) {
      return UNDEFINED;
    }
    switch (id) {
      case 0:
        return NOT_A_CARD;
      case 1:
        return UNDEFINED;
      case 2:
        return DEFERRED;
      case 3:
        return CREDIT;
    }
    throw new ItemNotFound(id + " not associated to any AccountType enum value");
  }

  public Integer getId() {
    return id;
  }

  public org.globsframework.core.model.Key getKey() {
    return KeyBuilder.create(AccountCardType.TYPE, id);
  }
}