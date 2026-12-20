package com.budgetview.budgea.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Bank;
import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;

import static org.globsframework.core.model.utils.GlobMatchers.and;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class BudgeaBank {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField BANK;
  public static DirectLink BANK_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("budgeaBank");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    BANK = builder.declareIntegerField("bank");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BANK_LINK = Links.first(BANK_LINK, linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, Bank.ID).publish());
    });
    TYPE = builder.build();
  }

  public static Glob findBudgetViewBank(int budgeaId, GlobRepository repository) {
    GlobList banks = GlobList.of(repository.getAll(Bank.TYPE, and(fieldEquals(Bank.PROVIDER, Provider.BUDGEA.getId()),
                                                      fieldEquals(Bank.PROVIDER_ID, budgeaId))));
    return banks.isEmpty() ? null : banks.getFirst();
  }
}