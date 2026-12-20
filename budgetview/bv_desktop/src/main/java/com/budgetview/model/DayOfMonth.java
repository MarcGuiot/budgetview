package com.budgetview.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.model.Glob;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.model.utils.GlobConstantContainer;

import static org.globsframework.core.model.FieldValue.value;

public enum DayOfMonth implements GlobConstantContainer {
  DAY_1(1),
  DAY_2(2),
  DAY_3(3),
  DAY_4(4),
  DAY_5(5),
  DAY_6(6),
  DAY_7(7),
  DAY_8(8),
  DAY_9(9),
  DAY_10(10),
  DAY_11(11),
  DAY_12(12),
  DAY_13(13),
  DAY_14(14),
  DAY_15(15),
  DAY_16(16),
  DAY_17(17),
  DAY_18(18),
  DAY_19(19),
  DAY_20(20),
  DAY_21(21),
  DAY_22(22),
  DAY_23(23),
  DAY_24(24),
  DAY_25(25),
  DAY_26(26),
  DAY_27(27),
  DAY_28(28),
  DAY_29(29),
  DAY_30(30),
  DAY_31(31);

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LABEL;

  private int id;

  private DayOfMonth(int id) {
    this.id = id;
  }

  public Glob getGlob() {
    return ConstantGlobs.create(DayOfMonth.TYPE,
                            value(DayOfMonth.ID, id),
                            value(DayOfMonth.LABEL, Integer.toString(id)));
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dayOfMonth");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LABEL = builder.declareStringField("label", NamingField.UNIQUE_GLOB);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }
}
