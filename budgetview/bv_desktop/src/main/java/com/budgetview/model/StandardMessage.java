package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.SerializedDates;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class StandardMessage {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField MESSAGE;

  public static DateField DATE;

  public static BooleanField CLEARED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("standardMessage");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    MESSAGE = builder.declareStringField("message");
    DATE = builder.declareDateField("date");
    CLEARED = builder.declareBooleanField("cleared", DefaultBoolean.create(false));
    TYPE = builder.build();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeUtf8String(values.get(MESSAGE));
      SerializedDates.writeDate(outputStream, values.get(DATE));
      outputStream.writeBoolean(values.get(CLEARED));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeV1(fieldSetter, data);
      }
    }

    private void deserializeV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(MESSAGE, input.readUtf8String());
      fieldSetter.set(DATE, SerializedDates.readDate(input));
      fieldSetter.set(CLEARED, input.readBoolean());
    }
  }
}
