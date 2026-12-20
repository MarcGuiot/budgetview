package com.budgetview.budgea.model;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.support.GlobModels;

public class BudgeaModel {

  private static GlobModel MODEL = GlobModels.create(
    BudgeaBank.TYPE,
    BudgeaBankField.TYPE,
    BudgeaBankFieldType.TYPE,
    BudgeaBankFieldValue.TYPE,
    BudgeaConnection.TYPE,
    BudgeaConnectionValue.TYPE
  );

  public static GlobModel get() {
    return MODEL;
  }
}
