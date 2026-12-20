package com.budgetview.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import java.util.function.Predicate;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.exceptions.InvalidData;

import static org.globsframework.core.model.FieldValue.value;

public enum ProjectItemType implements GlobConstantContainer {
  EXPENSE(0),
  TRANSFER(1);

  public static GlobType TYPE;

  public static IntegerField ID;

  private int id;

  ProjectItemType(int id) {
    this.id = id;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectItemType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }

  public Glob getGlob() {
    return ConstantGlobs.create(ProjectItemType.TYPE,
                            value(ProjectItemType.ID, id));
  }

  public static ProjectItemType get(Glob item) {
    return get(item.get(ProjectItem.ITEM_TYPE));
  }

  public static ProjectItemType get(int id) {
    switch (id) {
      case 0:
        return EXPENSE;
      case 1:
        return TRANSFER;
    }
    throw new InvalidData(id + " not associated to any ProjectItemType enum value");
  }

  public Integer getId() {
    return id;
  }

  public static Predicate<Glob> isExpenses() {
    return new Predicate<Glob>() {
      public boolean test(Glob item) {
        return item != null && Utils.equal(EXPENSE.id, item.get(ProjectItem.ITEM_TYPE));
      }
    };
  }

  public static Predicate<Glob> isTransfer() {
    return new Predicate<Glob>() {
      public boolean test(Glob item) {
        return item != null && Utils.equal(TRANSFER.id, item.get(ProjectItem.ITEM_TYPE));
      }
    };
  }
}
