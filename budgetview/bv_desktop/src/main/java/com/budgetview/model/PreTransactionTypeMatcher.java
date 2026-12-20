package com.budgetview.model;

import com.budgetview.model.util.TypeLoader;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.NoObfuscation;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;
import org.globsframework.core.metamodel.fields.StringField;

public class PreTransactionTypeMatcher {
  public static GlobType TYPE;

  @Key
  @NoObfuscation
  public static IntegerField ID;

  @NoObfuscation
  public static BooleanField FOR_OFX;

  @NoObfuscation
  public static StringField QIF_M;

  @NoObfuscation
  public static StringField QIF_P;

  @NoObfuscation
  public static StringField OFX_MEMO;

  @NoObfuscation
  public static StringField OFX_NAME;

  @NoObfuscation
  public static StringField OFX_CHECK_NUM;

  @NoObfuscation
  public static StringField LABEL;

  @NoObfuscation
  public static StringField ORIGINAL_LABEL;

  @NoObfuscation
  public static StringField BANK_TYPE;

  @NoObfuscation
  public static StringField GROUP_FOR_DATE;

  @NoObfuscation
  public static StringField DATE_FORMAT;

  @Target(TransactionType.class)
  @NoObfuscation
  public static LinkField TRANSACTION_TYPE;

  @Target(BankFormat.class)
  @NoObfuscation
  public static LinkField BANK_FORMAT;


  static {
    TypeLoader.init(PreTransactionTypeMatcher.class, "transactionMatcher");
  }
}
