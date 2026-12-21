package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultString;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import com.budgetview.desktop.model.ProjectItemStat;
import com.budgetview.model.util.ClosedMonthRange;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.util.SortedSet;

import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;
import static org.globsframework.core.model.utils.GlobMatchers.linkedTo;

public class ProjectItem {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField PROJECT;
  public static DirectLink PROJECT_LINK;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField ITEM_TYPE;
  public static DirectLink ITEM_TYPE_LINK;

  public static StringField LABEL;

  public static IntegerField FIRST_MONTH;

  public static BooleanField USE_SAME_AMOUNTS;

  public static DoubleField PLANNED_AMOUNT;

  public static IntegerField MONTH_COUNT;

  public static BooleanField ACTIVE;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  /**
   * @deprecated *
   */
  public static IntegerField SUB_SERIES;
  public static DirectLink SUB_SERIES_LINK;

  public static IntegerField PICTURE;
  public static DirectLink PICTURE_LINK;

  public static StringField URL;

  public static StringField DESCRIPTION;

  public static IntegerField SEQUENCE_NUMBER;

  public static NotUniqueIndex SERIES_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectItem");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    PROJECT = builder.declareIntegerField("project", Required.UNIQUE_GLOB);
    ACCOUNT = builder.declareIntegerField("account");
    ITEM_TYPE = builder.declareIntegerField("itemType", DefaultInteger.create(0), Required.UNIQUE_GLOB);
    LABEL = builder.declareStringField("label", NamingField.UNIQUE_GLOB, DefaultString.create(""));
    FIRST_MONTH = builder.declareIntegerField("firstMonth");
    USE_SAME_AMOUNTS = builder.declareBooleanField("useSameAmounts", DefaultBoolean.create(true));
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount", DefaultDouble.create(0.00), DoublePrecision.create(4));
    MONTH_COUNT = builder.declareIntegerField("monthCount", Required.UNIQUE_GLOB, DefaultInteger.create(1));
    ACTIVE = builder.declareBooleanField("active", DefaultBoolean.create(true));
    SERIES = builder.declareIntegerField("series", Required.UNIQUE_GLOB);
    SUB_SERIES = builder.declareIntegerField("subSeries");
    PICTURE = builder.declareIntegerField("picture");
    URL = builder.declareStringField("url");
    DESCRIPTION = builder.declareStringField("description");
    SEQUENCE_NUMBER = builder.declareIntegerField("sequenceNumber");
    builder.addAnnotation(DbIndex.notUnique("SERIES_INDEX", SERIES));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROJECT_LINK = Links.first(PROJECT_LINK, linkModel.getDirectLinkBuilder(null, "project", true).add(PROJECT, Project.ID).publish());
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        ITEM_TYPE_LINK = Links.first(ITEM_TYPE_LINK, linkModel.getDirectLinkBuilder(null, "itemType", true).add(ITEM_TYPE, ProjectItemType.ID).publish());
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", true).add(SERIES, Series.ID).publish());
        SUB_SERIES_LINK = Links.first(SUB_SERIES_LINK, linkModel.getDirectLinkBuilder(null, "subSeries", false).add(SUB_SERIES, SubSeries.ID).publish());
        PICTURE_LINK = Links.first(PICTURE_LINK, linkModel.getDirectLinkBuilder(null, "picture", false).add(PICTURE, Picture.ID).publish());
    });
    TYPE = builder.build();
    SERIES_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "SERIES_INDEX");
  }

  public static Double getTotalPlannedAmount(FieldValues projectItem, GlobRepository repository) {
    if (projectItem == null) {
      return null;
    }

    if (projectItem.isTrue(USE_SAME_AMOUNTS)) {
      Double planned = projectItem.get(ProjectItem.PLANNED_AMOUNT);
      Integer monthCount = projectItem.get(ProjectItem.MONTH_COUNT);
      if (planned == null || monthCount == null) {
        return 0.00;
      }
      return planned * monthCount;
    }

    return GlobList.of(repository.findByIndex(ProjectItemAmount.PROJECT_ITEM_INDEX, ProjectItemAmount.PROJECT_ITEM, projectItem.get(ID))
      .getGlobs())
      .getSum(ProjectItemAmount.PLANNED_AMOUNT);
  }

  public static Double getAmount(Glob item, int monthId, GlobRepository repository) {
    if (item.isTrue(USE_SAME_AMOUNTS)) {
      return item.get(PLANNED_AMOUNT, 0.00);
    }
    Glob monthAmount = ProjectItemAmount.findUnique(item.get(ID), monthId, repository);
    return monthAmount != null ? monthAmount.get(ProjectItemAmount.PLANNED_AMOUNT) : 0.00;
  }

  public static ClosedMonthRange getMonthRange(FieldValues values) {
    Integer firstMonth = values.get(ProjectItem.FIRST_MONTH);
    Integer monthCount = values.get(ProjectItem.MONTH_COUNT);
    if ((firstMonth == null) || (monthCount == null)) {
      return null;
    }
    return new ClosedMonthRange(firstMonth, getLastMonth(values));
  }

  public static int getLastMonth(FieldValues itemValues) {
    Integer monthCount = itemValues.get(MONTH_COUNT);
    int offset = monthCount != null & monthCount > 1 ? monthCount - 1 : 0;
    return Month.offset(itemValues.get(FIRST_MONTH), offset);
  }

  public static boolean usesExtrasSeries(FieldValues itemValues) {
    return !Utils.equal(ProjectItemType.TRANSFER.getId(), itemValues.get(ITEM_TYPE));
  }

  public static Glob findProjectItem(Glob series, GlobRepository repository) {
    if (series == null) {
      return null;
    }
    GlobList items = GlobList.of(repository.getAll(ProjectItem.TYPE, linkedTo(series, ProjectItem.SERIES_LINK)));
    Integer mirrorSeriesId = series.get(Series.MIRROR_SERIES);
    if (items.isEmpty() && mirrorSeriesId != null) {
      items = GlobList.of(repository.getAll(ProjectItem.TYPE, fieldEquals(ProjectItem.SERIES, mirrorSeriesId)));
      if (items.isEmpty()) {
        return null;
      }
    }
    if (items.size() > 1) {
      throw new UnexpectedApplicationState("More than 1 project for series " + series + " : " + items);
    }
    return items.getFirst();
  }

  public static GlobList getItemsForSeries(Integer seriesId, GlobRepository repository) {
    return GlobList.of(repository.findByIndex(ProjectItem.SERIES_INDEX, seriesId));
  }

  public static Integer getNextSequenceNumber(Integer projectId, GlobRepository repository) {
    SortedSet<Integer> numbers = GlobList.of(repository.getAll(TYPE, fieldEquals(PROJECT, projectId)))
      .getSortedSet(SEQUENCE_NUMBER);
    if (numbers.isEmpty()) {
      return 0;
    }
    return numbers.last() + 1;
  }

  public static Glob duplicate(Glob item, String itemLabel, Glob targetProject, int monthOffset, GlobRepository repository) {
    FieldValues values = FieldValuesBuilder.initWithoutKeyFields(item)
      .set(PROJECT, targetProject.get(Project.ID))
      .set(LABEL, itemLabel)
      .set(FIRST_MONTH, Month.offset(item.get(FIRST_MONTH), monthOffset))
      .remove(SERIES)
      .get();

    Glob duplicate = repository.create(TYPE, values.toArray());

    for (Glob projectAmount : repository.findLinkedTo(item, ProjectItemAmount.PROJECT_ITEM_LINK)) {
      FieldValues amountValues =
        FieldValuesBuilder.initWithoutKeyFields(projectAmount)
          .set(ProjectItemAmount.PROJECT_ITEM, duplicate.get(ID))
          .set(ProjectItemAmount.MONTH, Month.offset(projectAmount.get(ProjectItemAmount.MONTH), monthOffset))
          .get();
      repository.create(ProjectItemAmount.TYPE, amountValues.toArray());
    }

    for (Glob projectTransfer : repository.findLinkedTo(item, ProjectTransfer.PROJECT_ITEM_LINK)) {
      FieldValues transferValues =
        FieldValuesBuilder.initWithoutKeyFields(projectTransfer)
          .set(ProjectTransfer.PROJECT_ITEM, duplicate.get(ID))
          .get();
      repository.create(ProjectTransfer.TYPE, transferValues.toArray());
    }

    return duplicate;
  }

  public static void deleteAll(Glob item, GlobRepository repository) {
    repository.delete(ProjectTransfer.TYPE, linkedTo(item, ProjectTransfer.PROJECT_ITEM_LINK));
    repository.delete(ProjectItemAmount.TYPE, linkedTo(item, ProjectItemAmount.PROJECT_ITEM_LINK));
    repository.delete(ProjectItemStat.TYPE, linkedTo(item, ProjectItemStat.PROJECT_ITEM_LINK));
    repository.delete(item);
  }

  public static boolean isComplete(Glob item, GlobRepository repository) {
    if (item == null) {
      return false;
    }
    if (usesExtrasSeries(item)) {
      return true;
    }
    return ProjectTransfer.isComplete(ProjectTransfer.getTransferFromItem(item, repository));
  }

  public static class Serializer implements GlobSerializer {
    public int getWriteVersion() {
      return 5;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeInteger(fieldValues.get(ProjectItem.PROJECT));
      output.writeInteger(fieldValues.get(ProjectItem.ITEM_TYPE));
      output.writeUtf8String(fieldValues.get(ProjectItem.LABEL));
      output.writeInteger(fieldValues.get(ProjectItem.FIRST_MONTH));
      output.writeBoolean(fieldValues.get(ProjectItem.USE_SAME_AMOUNTS));
      output.writeDouble(fieldValues.get(ProjectItem.PLANNED_AMOUNT));
      output.writeInteger(fieldValues.get(ProjectItem.MONTH_COUNT));
      output.writeBoolean(fieldValues.get(ProjectItem.ACTIVE));
      output.writeInteger(fieldValues.get(ProjectItem.SERIES));
      output.writeInteger(fieldValues.get(ProjectItem.SUB_SERIES));
      output.writeInteger(fieldValues.get(ProjectItem.PICTURE));
      output.writeUtf8String(fieldValues.get(ProjectItem.URL));
      output.writeUtf8String(fieldValues.get(ProjectItem.DESCRIPTION));
      output.writeInteger(fieldValues.get(ProjectItem.SEQUENCE_NUMBER));
      output.writeInteger(fieldValues.get(ProjectItem.ACCOUNT));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 5) {
        deserializeDataV5(fieldSetter, data);
      }
      else if (version == 4) {
        deserializeDataV4(fieldSetter, data);
      }
      else if (version == 3) {
        deserializeDataV3(fieldSetter, data);
      }
      else if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
      else if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectItem.PROJECT, input.readInteger());
      fieldSetter.set(ProjectItem.ITEM_TYPE, input.readInteger());
      fieldSetter.set(ProjectItem.LABEL, input.readUtf8String());
      fieldSetter.set(ProjectItem.FIRST_MONTH, input.readInteger());
      fieldSetter.set(ProjectItem.USE_SAME_AMOUNTS, input.readBoolean());
      fieldSetter.set(ProjectItem.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(ProjectItem.MONTH_COUNT, input.readInteger());
      fieldSetter.set(ProjectItem.ACTIVE, input.readBoolean());
      fieldSetter.set(ProjectItem.SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.SUB_SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.PICTURE, input.readInteger());
      fieldSetter.set(ProjectItem.URL, input.readUtf8String());
      fieldSetter.set(ProjectItem.DESCRIPTION, input.readUtf8String());
      fieldSetter.set(ProjectItem.SEQUENCE_NUMBER, input.readInteger());
      fieldSetter.set(ProjectItem.ACCOUNT, input.readInteger());
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectItem.PROJECT, input.readInteger());
      fieldSetter.set(ProjectItem.ITEM_TYPE, input.readInteger());
      fieldSetter.set(ProjectItem.LABEL, input.readUtf8String());
      fieldSetter.set(ProjectItem.FIRST_MONTH, input.readInteger());
      fieldSetter.set(ProjectItem.USE_SAME_AMOUNTS, input.readBoolean());
      fieldSetter.set(ProjectItem.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(ProjectItem.MONTH_COUNT, input.readInteger());
      fieldSetter.set(ProjectItem.ACTIVE, input.readBoolean());
      fieldSetter.set(ProjectItem.SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.SUB_SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.PICTURE, input.readInteger());
      fieldSetter.set(ProjectItem.URL, input.readUtf8String());
      fieldSetter.set(ProjectItem.DESCRIPTION, input.readUtf8String());
      fieldSetter.set(ProjectItem.SEQUENCE_NUMBER, input.readInteger());
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectItem.PROJECT, input.readInteger());
      fieldSetter.set(ProjectItem.ITEM_TYPE, input.readInteger());
      fieldSetter.set(ProjectItem.LABEL, input.readUtf8String());
      fieldSetter.set(ProjectItem.FIRST_MONTH, input.readInteger());
      fieldSetter.set(ProjectItem.USE_SAME_AMOUNTS, input.readBoolean());
      fieldSetter.set(ProjectItem.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(ProjectItem.MONTH_COUNT, input.readInteger());
      fieldSetter.set(ProjectItem.ACTIVE, input.readBoolean());
      fieldSetter.set(ProjectItem.SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.SUB_SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.PICTURE, input.readInteger());
      fieldSetter.set(ProjectItem.URL, input.readUtf8String());
      fieldSetter.set(ProjectItem.DESCRIPTION, input.readUtf8String());
      fieldSetter.set(ProjectItem.SEQUENCE_NUMBER, 0);
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectItem.PROJECT, input.readInteger());
      fieldSetter.set(ProjectItem.ITEM_TYPE, ProjectItemType.EXPENSE.getId());
      fieldSetter.set(ProjectItem.LABEL, input.readUtf8String());
      fieldSetter.set(ProjectItem.FIRST_MONTH, input.readInteger());
      fieldSetter.set(ProjectItem.USE_SAME_AMOUNTS, true);
      fieldSetter.set(ProjectItem.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(ProjectItem.MONTH_COUNT, 1);
      fieldSetter.set(ProjectItem.ACTIVE, true);
      fieldSetter.set(ProjectItem.SERIES, null);
      fieldSetter.set(ProjectItem.SUB_SERIES, input.readInteger());
      fieldSetter.set(ProjectItem.PICTURE, null);
      fieldSetter.set(ProjectItem.URL, null);
      fieldSetter.set(ProjectItem.DESCRIPTION, null);
      fieldSetter.set(ProjectItem.SEQUENCE_NUMBER, 0);
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectItem.PROJECT, input.readInteger());
      fieldSetter.set(ProjectItem.ITEM_TYPE, ProjectItemType.EXPENSE.getId());
      fieldSetter.set(ProjectItem.LABEL, input.readUtf8String());
      fieldSetter.set(ProjectItem.FIRST_MONTH, input.readInteger());
      fieldSetter.set(ProjectItem.USE_SAME_AMOUNTS, true);
      fieldSetter.set(ProjectItem.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(ProjectItem.MONTH_COUNT, 1);
      fieldSetter.set(ProjectItem.ACTIVE, true);
      fieldSetter.set(ProjectItem.SERIES, null);
      fieldSetter.set(ProjectItem.SUB_SERIES, null);
      fieldSetter.set(ProjectItem.PICTURE, null);
      fieldSetter.set(ProjectItem.URL, null);
      fieldSetter.set(ProjectItem.DESCRIPTION, null);
      fieldSetter.set(ProjectItem.SEQUENCE_NUMBER, 0);
    }
  }
}
