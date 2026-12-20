package com.budgetview.desktop.utils;

import org.globsframework.core.utils.exceptions.ExceptionHandler;

/** ExceptionHandler prévenu du premier chargement des données (setFirstReset de l'ancien ExceptionHandler de Globs). */
public interface FirstResetExceptionHandler extends ExceptionHandler {
  void setFirstReset(boolean firstReset);
}
