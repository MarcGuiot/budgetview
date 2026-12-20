package com.budgetview.desktop.cloud.accounts;

import org.globsframework.support.LinkMatchers;
import com.budgetview.desktop.cloud.CloudService;
import com.budgetview.desktop.undo.UndoRedoService;
import com.budgetview.model.RealAccount;
import com.budgetview.shared.cloud.CloudSubscriptionStatus;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.utils.Functor;
import org.globsframework.utils.Log;
import org.globsframework.core.directory.Directory;
import org.prevayler.foundation.UnexpectedException;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.*;

public class CloudAccountStatus {

  public static void processDeletion(Key accountKey, GlobRepository localRepository, GlobRepository targetRepository, Directory directory, Functor functor) {

    try {

      targetRepository.startChangeSet();

      Integer providerConnectionId = null;
      Integer providerAccountId = null;
      for (Glob realAccount : targetRepository.getAll(RealAccount.TYPE,
                                                      and(LinkMatchers.linkedTo(accountKey, RealAccount.ACCOUNT_LINK),
                                                          isNotNull(RealAccount.PROVIDER_ACCOUNT_ID)))) {
        if (realAccount.isTrue(RealAccount.ENABLED)) {
          providerConnectionId = realAccount.get(RealAccount.PROVIDER_CONNECTION_ID);
          providerAccountId = realAccount.get(RealAccount.PROVIDER_ACCOUNT_ID);
        }
        localRepository.update(realAccount,
                               value(RealAccount.ACCOUNT, null),
                               value(RealAccount.ENABLED, false));
      }

      functor.run();

      if (providerAccountId != null) {
        UndoRedoService.Change change = new CloudAccountChange(providerConnectionId, providerAccountId, directory, targetRepository);
        change.apply();
        targetRepository.completeChangeSet();
        directory.get(UndoRedoService.class).appendToNextUndo(change);
      }
      else {
        targetRepository.completeChangeSet();
      }
    }
    catch (Exception e) {
      throw new UnexpectedException(e);
    }
  }

  private static class CloudAccountChange implements UndoRedoService.Change {
    private Integer providerConnectionId;
    private final Integer providerAccountId;
    private final Directory directory;
    private final GlobRepository globalRepository;

    public CloudAccountChange(Integer providerConnectionId, Integer providerAccountId, Directory directory, GlobRepository globalRepository) {
      this.providerConnectionId = providerConnectionId;
      this.providerAccountId = providerAccountId;
      this.directory = directory;
      this.globalRepository = globalRepository;
    }

    public void apply() {
      send(false);
    }

    public void revert() {
      send(true);
    }

    private void send(boolean enabled) {
      CloudAccountUpdates updates = CloudAccountUpdates.build()
        .add(providerConnectionId, providerAccountId, enabled)
        .get();

      directory.get(CloudService.class).updateAccounts(updates, globalRepository, new CloudService.Callback() {
        public void processCompletion() {
        }

        public void processSubscriptionError(CloudSubscriptionStatus status) {
        }

        public void processError(Exception e) {
          Log.write("Failed to update account status", e);
        }
      });
    }

    public String toString() {
      return "Change cloud provider account " + providerAccountId;
    }
  }
}
