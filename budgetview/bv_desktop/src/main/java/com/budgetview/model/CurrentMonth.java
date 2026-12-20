package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.desktop.time.TimeService;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.util.Date;

public class CurrentMonth {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField LAST_TRANSACTION_MONTH;

  public static IntegerField LAST_TRANSACTION_DAY;

  public static IntegerField CURRENT_MONTH;

  public static IntegerField CURRENT_DAY;

  public static org.globsframework.core.model.Key KEY;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("currentMonth");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LAST_TRANSACTION_MONTH = builder.declareIntegerField("lastTransactionMonth", DefaultInteger.create(0));
    LAST_TRANSACTION_DAY = builder.declareIntegerField("lastTransactionDay", DefaultInteger.create(1));
    CURRENT_MONTH = builder.declareIntegerField("currentMonth", DefaultInteger.create(0));
    CURRENT_DAY = builder.declareIntegerField("currentDay", DefaultInteger.create(0));
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, 0);
  }

  public static Integer getLastTransactionMonth(GlobRepository repository) {
    Glob currentMonth = repository.find(CurrentMonth.KEY);
    if (currentMonth == null) {
      Date date = new Date();
      return Month.getMonthId(date);
    }
    Glob month = repository.find(KeyBuilder.create(Month.TYPE, currentMonth.get(LAST_TRANSACTION_MONTH)));
    if (month == null) {
      month = repository.find(KeyBuilder.create(Month.TYPE, currentMonth.get(CURRENT_MONTH)));
    }
    if (month == null) {
      month = GlobList.of(repository.getAll(Month.TYPE)).getFirst();
    }
    return month.get(Month.ID);
  }

  public static Integer getLastTransactionDay(GlobRepository repository) {
    Glob currentMonth = repository.find(CurrentMonth.KEY);
    if (currentMonth == null) {
      Date date = new Date();
      return Month.getDay(date);
    }
    return currentMonth.get(LAST_TRANSACTION_DAY);
  }

  public static Integer getCurrentMonth(GlobRepository repository) {
    return repository.get(CurrentMonth.KEY).get(CURRENT_MONTH);
  }

  public static Integer findCurrentMonth(GlobRepository repository) {
    Glob month = repository.find(CurrentMonth.KEY);
    if (month != null) {
      return month.get(CURRENT_MONTH);
    }
    return null;
  }

  public static boolean isCurrentMonth(int monthId, GlobRepository repository) {
    Glob currentMonth = repository.find(CurrentMonth.KEY);
    return currentMonth != null && currentMonth.get(LAST_TRANSACTION_MONTH) == monthId;
  }

  public static Integer getFirstMonth(GlobRepository repository) {
    return GlobList.of(repository.getAll(Month.TYPE)).getSortedSet(Month.ID).first();
  }

  public static Integer getLastMonth(GlobRepository repository) {
    return GlobList.of(repository.getAll(Month.TYPE)).getSortedSet(Month.ID).last();
  }

  public static Date getAsDate(GlobRepository repository) {
    Glob currentMonth = repository.get(KEY);
    return Month.toDate(currentMonth.get(CURRENT_MONTH), currentMonth.get(CURRENT_DAY));
  }

  public static class Serializer implements GlobSerializer {

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeInteger(values.get(ID));
      outputStream.writeInteger(values.get(LAST_TRANSACTION_MONTH));
      outputStream.writeInteger(values.get(LAST_TRANSACTION_DAY));
      outputStream.writeInteger(values.get(CURRENT_MONTH));
      outputStream.writeInteger(values.get(CURRENT_DAY));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
      else if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ID, input.readInteger());
      fieldSetter.set(LAST_TRANSACTION_MONTH, input.readInteger());
      fieldSetter.set(LAST_TRANSACTION_DAY, input.readInteger());
      fieldSetter.set(CURRENT_MONTH, TimeService.getCurrentMonth());
      fieldSetter.set(CURRENT_DAY, TimeService.getCurrentDay());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ID, input.readInteger());
      fieldSetter.set(LAST_TRANSACTION_MONTH, input.readInteger());
      fieldSetter.set(LAST_TRANSACTION_DAY, input.readInteger());
      fieldSetter.set(CURRENT_MONTH, input.readInteger());
      fieldSetter.set(CURRENT_DAY, input.readInteger());
    }

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }
  }
}