package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.SerializedDates;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DateField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class CloudDesktopUser {
  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField EMAIL;

  public static IntegerField CLOUD_USER_ID;

  public static IntegerField DEVICE_ID;

  public static StringField DEVICE_TOKEN;

  public static BooleanField REGISTERED;

  public static BooleanField SYNCHRO_ENABLED;

  public static IntegerField LAST_UPDATE;

  public static DateField SUBSCRIPTION_END_DATE;

  public static boolean isTrue(BooleanField field, GlobRepository repository) {
    Glob user = repository.find(KEY);
    return user != null && user.isTrue(field);
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudDesktopUser");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    EMAIL = builder.declareStringField("email");
    CLOUD_USER_ID = builder.declareIntegerField("cloudUserId");
    DEVICE_ID = builder.declareIntegerField("deviceId");
    DEVICE_TOKEN = builder.declareStringField("deviceToken");
    REGISTERED = builder.declareBooleanField("registered");
    SYNCHRO_ENABLED = builder.declareBooleanField("synchroEnabled");
    LAST_UPDATE = builder.declareIntegerField("lastUpdate");
    SUBSCRIPTION_END_DATE = builder.declareDateField("subscriptionEndDate");
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }

  public static boolean isRegistered(GlobRepository repository) {
    return repository.contains(CloudDesktopUser.KEY) && repository.get(CloudDesktopUser.KEY).isTrue(CloudDesktopUser.REGISTERED);
  }

  public static void unregister(GlobRepository repository) {
    repository.deleteAll(CloudDesktopUser.TYPE, CloudProviderConnection.TYPE);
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
      outputStream.writeUtf8String(values.get(EMAIL));
      outputStream.writeInteger(values.get(CLOUD_USER_ID));
      outputStream.writeInteger(values.get(DEVICE_ID));
      outputStream.writeUtf8String(values.get(DEVICE_TOKEN));
      outputStream.writeBoolean(values.get(REGISTERED));
      outputStream.writeBoolean(values.get(SYNCHRO_ENABLED));
      outputStream.writeInteger(values.get(LAST_UPDATE));
      SerializedDates.writeDate(outputStream, values.get(SUBSCRIPTION_END_DATE));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeV1(fieldSetter, data);
      }
    }

    private void deserializeV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(EMAIL, input.readUtf8String());
      fieldSetter.set(CLOUD_USER_ID, input.readInteger());
      fieldSetter.set(DEVICE_ID, input.readInteger());
      fieldSetter.set(DEVICE_TOKEN, input.readUtf8String());
      fieldSetter.set(REGISTERED, input.readBoolean());
      fieldSetter.set(SYNCHRO_ENABLED, input.readBoolean());
      fieldSetter.set(LAST_UPDATE, input.readInteger());
      fieldSetter.set(SUBSCRIPTION_END_DATE, SerializedDates.readDate(input));
    }
  }
}
