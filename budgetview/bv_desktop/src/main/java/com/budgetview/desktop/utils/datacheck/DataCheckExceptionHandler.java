package com.budgetview.desktop.utils.datacheck;

import com.budgetview.desktop.utils.FirstResetExceptionHandler;
import org.globsframework.core.utils.exceptions.ExceptionHandler;

public class DataCheckExceptionHandler implements FirstResetExceptionHandler {

  private DataCheckReport report;

  public DataCheckExceptionHandler(DataCheckReport report) {
    this.report = report;
  }

  public void onException(Throwable ex) {
    report.addError(ex);
  }

  public void setFirstReset(boolean firstReset) {

  }
}
