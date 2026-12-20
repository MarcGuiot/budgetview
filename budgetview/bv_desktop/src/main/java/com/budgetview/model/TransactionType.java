package com.budgetview.model;

import org.globsframework.support.GlobConstants;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.ConstantGlobs;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.Glob;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.exceptions.ItemNotFound;

import static org.globsframework.core.model.FieldValue.value;

public enum TransactionType implements GlobConstantContainer {
  VIREMENT("VIREMENT", 1),
  CHECK("CHECK", 2),
  WITHDRAWAL("WITHDRAWAL", 3),
  DEPOSIT("DEPOSIT", 4),
  PRELEVEMENT("PRELEVEMENT", 5),
  CREDIT("CREDIT", 6),
  CREDIT_CARD("CREDIT_CARD", 7),
  BANK_FEES("BANK_FEES", 9),
  INTERNAL_TRANSFER("INTERNAL_TRANSFER", 10),
  PLANNED("PLANNED", 11),
  MANUAL("MANUAL", 12),
  OPEN_ACCOUNT_EVENT("OPEN_ACCOUNT_EVENT", 13),
  CLOSE_ACCOUNT_EVENT("CLOSE_ACCOUNT_EVENT", 14);


  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static boolean isOfType(Glob transaction, TransactionType type) {
    return Utils.equal(transaction.get(Transaction.TRANSACTION_TYPE), type.getGlob().get(ID));
  }

  public static TransactionType getType(Integer id) {
    if (id == null) {
      return null;
    }
    for (TransactionType type : values()) {
      if (type.id == id) {
        return type;
      }
    }
    return null;
  }

  public static Integer getId(TransactionType transactionType) {
    return transactionType.id;
  }

  private Glob glob;
  private final int id;
  private String name;

  TransactionType(String name, int id) {
    this.id = id;
    this.name = name;
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name.toLowerCase();
  }

  public Glob getGlob() {
    if (glob == null) {
      glob = ConstantGlobs.create(TYPE,
                              value(ID, id),
                              value(NAME, getName()));
    }
    return glob;
  }

  public static TransactionType get(Glob transactionTypeMatcher) throws ItemNotFound {
    Integer transactionTypeId = transactionTypeMatcher.get(PreTransactionTypeMatcher.TRANSACTION_TYPE);
    for (TransactionType transactionType : values()) {
      if (Utils.equal(transactionType.id, transactionTypeId)) {
        return transactionType;
      }
    }
    throw new ItemNotFound("Unknown transactionType: " + transactionTypeId);
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("transactionType");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    TYPE = builder.build();
    GlobConstants.register(TYPE, values());
  }
}
