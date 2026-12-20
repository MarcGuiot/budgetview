package com.budgetview.desktop.categorization.reconciliation;

import com.budgetview.model.Month;
import com.budgetview.model.Transaction;
import org.globsframework.core.model.Glob;
import org.globsframework.core.utils.Utils;

import java.util.Comparator;

public class ReferenceTransactionComparator implements Comparator<Glob> {

  private String label;
  private Integer month;
  private Integer day;
  private Double amount;

  public void setCurrent(Glob transaction) {
    this.amount = transaction.get(Transaction.AMOUNT);
    this.label = transaction.get(Transaction.LABEL);
    this.month = transaction.get(Transaction.POSITION_MONTH);
    this.day = transaction.get(Transaction.POSITION_DAY);
  }

  public int compare(Glob transaction1, Glob transaction2) {
    if ((transaction1 == null) && (transaction2 == null)) {
      return 0;
    }
    if (transaction1 == null) {
      return -1;
    }
    if (transaction2 == null) {
      return 1;
    }

    if (amount == null) {
      return Utils.compare(transaction1.get(Transaction.ID), transaction2.get(Transaction.ID));
    }

    double amountDistance1 = getAmountDistance(transaction1);
    double amountDistance2 = getAmountDistance(transaction2);
    if (amountDistance1 < amountDistance2) {
      return -1;
    }
    else if (amountDistance1 > amountDistance2) {
      return 1;
    }

    int dateDistance1 = getDateDistance(transaction1, month, day);
    int dateDistance2 = getDateDistance(transaction2, month, day);
    if (dateDistance1 < dateDistance2) {
      return -1;
    }
    else if (dateDistance1 > dateDistance2) {
      return 1;
    }

    // Les opérations qui portent le libellé de référence passent devant. Les deux côtés doivent être
    // examinés, sinon compare(a, b) et compare(b, a) valent tous deux -1 quand a et b le portent, ce que
    // TimSort signale par « Comparison method violates its general contract! ».
    String transactionLabel1 = transaction1.get(Transaction.LABEL);
    String transactionLabel2 = transaction2.get(Transaction.LABEL);
    boolean sameLabel1 = label != null && label.equalsIgnoreCase(transactionLabel1);
    boolean sameLabel2 = label != null && label.equalsIgnoreCase(transactionLabel2);
    if (sameLabel1 && !sameLabel2) {
      return -1;
    }
    if (sameLabel2 && !sameLabel1) {
      return 1;
    }

    int labelComparison = Utils.compare(transactionLabel1, transactionLabel2);
    if (labelComparison != 0) {
      return labelComparison;
    }

    return Integer.compare(transaction1.get(Transaction.ID), transaction2.get(Transaction.ID));
  }

  private double getAmountDistance(Glob transaction) {
    return Math.abs(amount - transaction.get(Transaction.AMOUNT));
  }

  public static int getDateDistance(Glob transaction, Integer month, Integer day) {
    return Month.distance(month, day,
                          transaction.get(Transaction.POSITION_MONTH),
                          transaction.get(Transaction.POSITION_DAY));
  }
}
