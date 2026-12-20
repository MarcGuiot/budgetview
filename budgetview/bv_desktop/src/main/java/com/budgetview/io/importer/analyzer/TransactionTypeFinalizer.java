package com.budgetview.io.importer.analyzer;

import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

public interface TransactionTypeFinalizer {
  boolean processTransaction(Glob transaction, GlobRepository globRepository);
}
