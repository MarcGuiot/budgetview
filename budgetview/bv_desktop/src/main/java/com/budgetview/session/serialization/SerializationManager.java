package com.budgetview.session.serialization;

import com.budgetview.model.*;
import com.budgetview.model.deprecated.*;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobType;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SerializationManager {
  // Les sérialiseurs étaient une propriété des types (updateProperty), qui n'existe plus dans le Globs public
  private static final Map<GlobType, GlobSerializer> SERIALIZERS = new ConcurrentHashMap<GlobType, GlobSerializer>();
  public static Set<GlobType> REMOVED_GLOB = new HashSet<GlobType>();

  public static void init(GlobModel globModel) {

    REMOVED_GLOB.add(Bank.TYPE);
    REMOVED_GLOB.add(BankEntity.TYPE);


    register(Account.TYPE, new Account.Serializer());
    register(DeferredCardPeriod.TYPE, new DeferredCardPeriod.Serializer());
    register(DeferredCardDate.TYPE, new DeferredCardDate.Serializer());
    register(Category.TYPE, new Category.Serializer());
    register(Transaction.TYPE, new Transaction.Serializer());
    register(TransactionImport.TYPE, new TransactionImport.Serializer());
    register(Month.TYPE, new Month.Serializer());
    register(CurrentMonth.TYPE, new CurrentMonth.Serializer());
    register(Series.TYPE, new Series.Serializer());
    register(SeriesBudget.TYPE, new SeriesBudget.Serializer());
    register(SeriesToCategory.TYPE, new SeriesToCategory.Serializer());
    register(UserPreferences.TYPE, new UserPreferences.Serializer());
    register(UserVersionInformation.TYPE, new UserVersionInformation.Serializer());
    register(AccountPositionThreshold.TYPE, new AccountPositionThreshold.Serializer());
    register(SubSeries.TYPE, new SubSeries.Serializer());
    register(Notes.TYPE, new Notes.Serializer());
    register(SignpostStatus.TYPE, new SignpostStatus.Serializer());
    register(Project.TYPE, new Project.Serializer());
    register(ProjectItem.TYPE, new ProjectItem.Serializer());
    register(RealAccount.TYPE, new RealAccount.Serializer());
    register(CsvMapping.TYPE, new CsvMapping.Serializer());
    register(Bank.TYPE, new Bank.Serializer());
    register(BankEntity.TYPE, new BankEntity.Serializer());
    register(AccountPositionError.TYPE, new AccountPositionError.Serializer());
    register(Synchro.TYPE, new Synchro.Serializer());
    register(Picture.TYPE, new Picture.Serializer());
    register(ProjectTransfer.TYPE, new ProjectTransfer.Serializer());
    register(ProjectItemAmount.TYPE, new ProjectItemAmount.Serializer());
    register(LayoutConfig.TYPE, new LayoutConfig.Serializer());
    register(SeriesGroup.TYPE, new SeriesGroup.Serializer());
    register(AddOns.TYPE, new AddOns.Serializer());
    register(StandardMessage.TYPE, new StandardMessage.Serializer());
    register(ProjectAccountGraph.TYPE, new ProjectAccountGraph.Serializer());
    register(CloudDesktopUser.TYPE, new CloudDesktopUser.Serializer());
    register(CloudProviderConnection.TYPE, new CloudProviderConnection.Serializer());

    // WARNING : Make sure that all serialized globtypes used a hardcoded name - obfuscation may caused backups to
    // become unreadable
  }

  private static void register(GlobType type, GlobSerializer serializer) {
    SERIALIZERS.put(type, serializer);
  }

  /** Le sérialiseur du type, ou null s'il n'est pas sérialisé. */
  public static GlobSerializer getSerializer(GlobType type) {
    return SERIALIZERS.get(type);
  }
}
