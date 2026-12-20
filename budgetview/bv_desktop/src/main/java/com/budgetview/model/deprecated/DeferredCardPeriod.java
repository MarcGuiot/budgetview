package com.budgetview.model.deprecated;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.desktop.accounts.utils.MonthDay;
import com.budgetview.model.Account;
import com.budgetview.model.Month;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;

@Deprecated
public class DeferredCardPeriod {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static IntegerField FROM_MONTH;
  public static DirectLink FROM_MONTH_LINK;

  public static IntegerField DAY;
  public static DirectLink DAY_LINK;


  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("DeferredCardPeriod");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    ACCOUNT = builder.declareIntegerField("account");
    FROM_MONTH = builder.declareIntegerField("fromMonth");
    DAY = builder.declareIntegerField("day", DefaultInteger.create(31));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
        FROM_MONTH_LINK = Links.first(FROM_MONTH_LINK, linkModel.getDirectLinkBuilder(null, "fromMonth", false).add(FROM_MONTH, Month.ID).publish());
        DAY_LINK = Links.first(DAY_LINK, linkModel.getDirectLinkBuilder(null, "day", false).add(DAY, MonthDay.ID).publish());
    });
    TYPE = builder.build();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
      else if (version == 2){
        // no read ==> deferredCardPeriod remove
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ACCOUNT, input.readInteger());
      fieldSetter.set(FROM_MONTH, input.readInteger());
      fieldSetter.set(DAY, input.readInteger());
    }

  }
}