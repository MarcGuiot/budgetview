package com.budgetview.io.importer;

import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.io.importer.utils.TypedInputStream;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.exceptions.InvalidFormat;
import org.globsframework.core.utils.exceptions.OperationCancelled;

import java.awt.*;
import java.io.IOException;

public interface AccountFileImporter {
  GlobList loadTransactions(TypedInputStream inputStream,
                            GlobRepository initialRepository,
                            GlobRepository targetRepository, Window parent)
    throws InvalidFormat, OperationCancelled, IOException;
}
