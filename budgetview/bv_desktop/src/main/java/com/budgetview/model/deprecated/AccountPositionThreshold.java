package com.budgetview.model.deprecated;

import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

/** @deprecated */
public class AccountPositionThreshold {
  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static DoubleField THRESHOLD;

  public static DoubleField THRESHOLD_FOR_WARN;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountBalanceLimit");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    THRESHOLD = builder.declareDoubleField("threshold", DefaultDouble.create(0.0));
    THRESHOLD_FOR_WARN = builder.declareDoubleField("thresholdForWarn", DefaultDouble.create(50.0));
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }

  public static Double getValue(GlobRepository repository) {
    Glob limit = repository.find(KEY);
    if (limit == null) {
      return null;
    }
    Double value = limit.get(THRESHOLD);
    if (value == null) {
      return 0.0;
    }
    return value;
  }

  public static class Serializer implements GlobSerializer {

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeDouble(values.get(THRESHOLD));
      outputStream.writeDouble(values.get(THRESHOLD_FOR_WARN));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
      if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(THRESHOLD, input.readDouble());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(THRESHOLD, input.readDouble());
      fieldSetter.set(THRESHOLD_FOR_WARN, input.readDouble());
    }

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }
  }

}
