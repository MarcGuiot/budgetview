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
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import static org.globsframework.core.model.FieldValue.value;

public enum AccountUpdateMode implements GlobConstantContainer {
  AUTOMATIC("AUTOMATIC", 1),
  MANUAL("MANUAL", 2);

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  private String name;
  private int id;

  AccountUpdateMode(String name, int id) {
    this.name = name;
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountUpdateMode");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(AccountUpdateMode.TYPE,
                            value(AccountUpdateMode.ID, id),
                            value(AccountUpdateMode.NAME, getName()));
  }

  public String getName() {
    return Lang.get("account.updateMode." + name.toLowerCase());
  }

  public static AccountUpdateMode get(int id) {
    switch (id) {
      case 1:
        return AUTOMATIC;
      case 2:
        return MANUAL;
    }
    throw new ItemNotFound(id + " not associated to any AccountUpdateMode enum value");
  }

  public Integer getId() {
    return id;
  }

  public org.globsframework.core.model.Key getKey() {
    return KeyBuilder.create(AccountUpdateMode.TYPE, id);
  }

  public static boolean isAutomatic(Glob account) {
    return Utils.equal(AUTOMATIC.id, account.get(Account.UPDATE_MODE));
  }
}