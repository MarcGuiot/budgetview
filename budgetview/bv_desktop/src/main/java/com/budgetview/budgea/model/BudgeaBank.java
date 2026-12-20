package com.budgetview.budgea.model;

import com.budgetview.model.Bank;
import com.budgetview.model.util.TypeLoader;
import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.annotations.Target;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.LinkField;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;

import static org.globsframework.core.model.utils.GlobMatchers.and;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class BudgeaBank {
  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  @Target(Bank.class)
  public static LinkField BANK;

  static {
    TypeLoader.init(BudgeaBank.class, "budgeaBank");
  }

  public static Glob findBudgetViewBank(int budgeaId, GlobRepository repository) {
    GlobList banks = GlobList.of(repository.getAll(Bank.TYPE, and(fieldEquals(Bank.PROVIDER, Provider.BUDGEA.getId()),
                                                      fieldEquals(Bank.PROVIDER_ID, budgeaId))));
    return banks.isEmpty() ? null : banks.getFirst();
  }
}