package com.budgetview.budgea.model;

import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.NoObfuscation;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;
import org.globsframework.core.metamodel.fields.StringField;

public class BudgeaBankFieldValue {

  public static GlobType TYPE;

  @Key
  @NoObfuscation
  public static IntegerField ID;

  @Target(BudgeaBankField.class)
  @NoObfuscation
  public static LinkField FIELD;

  @NamingField
  @NoObfuscation
  public static StringField LABEL;

  @NoObfuscation
  public static StringField VALUE;

  static {
    TypeLoader.init(BudgeaBankFieldValue.class, "budgeaBankFieldValue");
  }
}