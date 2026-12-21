package com.budgetview.model;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.desktop.accounts.utils.MonthDay;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.MultiFieldUniqueIndex;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class DeferredCardDate {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static IntegerField DAY;
  public static DirectLink DAY_LINK;

  public static MultiFieldUniqueIndex ACCOUNT_AND_DATE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("DeferredCardDate");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    ACCOUNT = builder.declareIntegerField("account");
    MONTH = builder.declareIntegerField("month");
    DAY = builder.declareIntegerField("day");
    builder.addAnnotation(DbIndex.unique("ACCOUNT_AND_DATE", ACCOUNT, MONTH));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", false).add(MONTH, Month.ID).publish());
        DAY_LINK = Links.first(DAY_LINK, linkModel.getDirectLinkBuilder(null, "day", false).add(DAY, MonthDay.ID).publish());
    });
    TYPE = builder.build();
    ACCOUNT_AND_DATE = (MultiFieldUniqueIndex) DbIndex.findIndex(TYPE, "ACCOUNT_AND_DATE");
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
      outputStream.writeInteger(values.get(ID));
      outputStream.writeInteger(values.get(ACCOUNT));
      outputStream.writeInteger(values.get(MONTH));
      outputStream.writeInteger(values.get(DAY));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ID, input.readInteger());
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(MONTH, input.readInteger());
      fieldSetter.set(DAY, input.readInteger());
    }
  }
}