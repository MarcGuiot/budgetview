package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class CsvMapping {
  public static GlobType TYPE;

  public static IntegerField ID;
  
  public static StringField FIELD_NAME;

  public static StringField CSV_TYPE_NAME;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("csvMapping");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    FIELD_NAME = builder.declareStringField("fieldName");
    CSV_TYPE_NAME = builder.declareStringField("csvTypeName");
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
      outputStream.writeUtf8String(values.get(FIELD_NAME));
      outputStream.writeUtf8String(values.get(CSV_TYPE_NAME));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        SerializedInput input = SerializedInputOutputFactory.init(data);
        fieldSetter.set(FIELD_NAME, input.readUtf8String());
        fieldSetter.set(CSV_TYPE_NAME, input.readUtf8String());
      }
    }
  }
}
