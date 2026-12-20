package com.budgetview.io.importer.analyzer;

import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import java.util.List;

public interface TransactionAnalyzer {
  void processTransactions(Integer bankId, List<Glob> transactions, GlobRepository globRepository);
}
