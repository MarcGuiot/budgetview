package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.SerializedDates;
import org.globsframework.support.JavaStrings;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class TransactionImport {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField SOURCE;

  public static DateField IMPORT_DATE;

  public static BooleanField IS_WITH_SERIES;

  public static BooleanField REPLACE_SERIES;

  public static BytesField FILE_CONTENT;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("transactionImport");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    SOURCE = builder.declareStringField("source");
    IMPORT_DATE = builder.declareDateField("importDate");
    IS_WITH_SERIES = builder.declareBooleanField("isWithSeries", DefaultBoolean.create(false));
    REPLACE_SERIES = builder.declareBooleanField("replaceSeries", DefaultBoolean.create(false));
    FILE_CONTENT = builder.declareBytesField("fileContent");
    TYPE = builder.build();
  }

  public static class Serializer implements GlobSerializer {

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput stream = serializedByteArrayOutput.getOutput();
      stream.writeUtf8String(values.get(TransactionImport.SOURCE));
      SerializedDates.writeDate(stream, values.get(TransactionImport.IMPORT_DATE));
      stream.writeBytes(values.get(TransactionImport.FILE_CONTENT));
      stream.writeBoolean(values.get(TransactionImport.IS_WITH_SERIES));
      stream.writeBoolean(values.get(TransactionImport.REPLACE_SERIES));
      return serializedByteArrayOutput.toByteArray();
    }

    public int getWriteVersion() {
      return 5;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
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
      fieldSetter.set(TransactionImport.SOURCE, input.readUtf8String());
      fieldSetter.set(TransactionImport.IMPORT_DATE, SerializedDates.readDate(input));
      fieldSetter.set(TransactionImport.FILE_CONTENT, input.readBytes());
      fieldSetter.set(TransactionImport.IS_WITH_SERIES, input.readBoolean());
      fieldSetter.set(TransactionImport.REPLACE_SERIES, input.readBoolean());
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(TransactionImport.SOURCE, input.readUtf8String());
      fieldSetter.set(TransactionImport.IMPORT_DATE, SerializedDates.readDate(input));
      fieldSetter.set(TransactionImport.FILE_CONTENT, input.readBytes());
      fieldSetter.set(TransactionImport.IS_WITH_SERIES, input.readBoolean());
      fieldSetter.set(TransactionImport.REPLACE_SERIES, false);
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(TransactionImport.SOURCE, input.readUtf8String());
      fieldSetter.set(TransactionImport.IMPORT_DATE, SerializedDates.readDate(input));
      fieldSetter.set(TransactionImport.FILE_CONTENT, input.readBytes());
      fieldSetter.set(TransactionImport.REPLACE_SERIES, false);
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(TransactionImport.SOURCE, input.readUtf8String());
      fieldSetter.set(TransactionImport.IMPORT_DATE, SerializedDates.readDate(input));
      fieldSetter.set(TransactionImport.REPLACE_SERIES, false);
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(TransactionImport.SOURCE, JavaStrings.read(input));
      fieldSetter.set(TransactionImport.IMPORT_DATE, SerializedDates.readDate(input));
      fieldSetter.set(TransactionImport.REPLACE_SERIES, false);
    }
  }
}
