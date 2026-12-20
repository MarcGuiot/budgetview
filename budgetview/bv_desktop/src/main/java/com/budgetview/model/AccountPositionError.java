package com.budgetview.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.SerializedDates;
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

public class AccountPositionError {
  public static GlobType TYPE;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static BooleanField CLEARED;

  public static DateField UPDATE_DATE;

  public static DoubleField IMPORTED_POSITION;

  public static DoubleField LAST_REAL_OPERATION_POSITION;

  // Full date : see Month.toFullDate
  public static IntegerField LAST_PREVIOUS_IMPORT_DATE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("accountPositionError");
    ACCOUNT = builder.declareIntegerField("account", KeyField.ZERO);
    CLEARED = builder.declareBooleanField("cleared", DefaultBoolean.create(false));
    UPDATE_DATE = builder.declareDateField("updateDate");
    IMPORTED_POSITION = builder.declareDoubleField("importedPosition");
    LAST_REAL_OPERATION_POSITION = builder.declareDoubleField("lastRealOperationPosition");
    LAST_PREVIOUS_IMPORT_DATE = builder.declareIntegerField("lastPreviousImportDate");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
    });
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
      SerializedDates.writeDate(outputStream, values.get(UPDATE_DATE));
      outputStream.writeBoolean(values.get(CLEARED));
      outputStream.writeDouble(values.get(IMPORTED_POSITION));
      outputStream.writeDouble(values.get(LAST_REAL_OPERATION_POSITION));
      outputStream.writeInteger(values.get(LAST_PREVIOUS_IMPORT_DATE));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeV1(fieldSetter, data);
      }
    }

    private void deserializeV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(UPDATE_DATE, SerializedDates.readDate(input));
      fieldSetter.set(CLEARED, input.readBoolean());
      fieldSetter.set(IMPORTED_POSITION, input.readDouble());
      fieldSetter.set(LAST_REAL_OPERATION_POSITION, input.readDouble());
      fieldSetter.set(LAST_PREVIOUS_IMPORT_DATE, input.readInteger());
    }
  }
}