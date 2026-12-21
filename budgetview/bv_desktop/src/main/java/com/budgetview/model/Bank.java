package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultString;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import org.globsframework.support.JavaStrings;
import com.budgetview.shared.model.Provider;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import static org.globsframework.core.model.utils.GlobMatchers.and;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class Bank {
  public static final int GENERIC_BANK_ID = -123456;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static StringField SHORT_NAME;

  public static StringField COUNTRY;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_ID;

  public static StringField URL;

  public static StringField ICON;

  public static StringField DOWNLOAD_URL;

  public static StringField ORG;

  public static StringField FID;

  public static IntegerField BANK_FORMAT;
  public static DirectLink BANK_FORMAT_LINK;

  public static BooleanField INVALID_POSITION;

  public static BooleanField OFX_DOWNLOAD;

  public static BooleanField SYNCHRO_ENABLED;

  public static BooleanField USER_CREATED;

  public static org.globsframework.core.model.Key GENERIC_BANK_KEY;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("bank");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    SHORT_NAME = builder.declareStringField("shortName", NamingField.UNIQUE_GLOB);
    COUNTRY = builder.declareStringField("country", DefaultString.create(""));
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_ID = builder.declareIntegerField("providerId");
    URL = builder.declareStringField("url", DefaultString.create(""));
    ICON = builder.declareStringField("icon", NamingField.UNIQUE_GLOB);
    DOWNLOAD_URL = builder.declareStringField("downloadUrl", DefaultString.create(""));
    ORG = builder.declareStringField("org", DefaultString.create(""));
    FID = builder.declareStringField("fid", DefaultString.create(""));
    BANK_FORMAT = builder.declareIntegerField("bankFormat");
    INVALID_POSITION = builder.declareBooleanField("invalidPosition", DefaultBoolean.create(false));
    OFX_DOWNLOAD = builder.declareBooleanField("ofxDownload");
    SYNCHRO_ENABLED = builder.declareBooleanField("synchroEnabled", DefaultBoolean.create(false));
    USER_CREATED = builder.declareBooleanField("userCreated", DefaultBoolean.create(false));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
        BANK_FORMAT_LINK = Links.first(BANK_FORMAT_LINK, linkModel.getDirectLinkBuilder(null, "bankFormat", false).add(BANK_FORMAT, BankFormat.ID).publish());
    });
    TYPE = builder.build();
    GENERIC_BANK_KEY = KeyBuilder.create(TYPE, GENERIC_BANK_ID);
  }

  public static Integer findIdByProviderId(int provider, int providerBankId, GlobRepository repository) {
    Glob bank = findByProviderId(provider, providerBankId, repository);
    return bank != null ? bank.get(Bank.ID) : null;
  }

  public static Glob findByProviderId(int provider, int providerBankId, GlobRepository repository) {
    GlobList banks = GlobList.of(repository.getAll(TYPE, and(fieldEquals(PROVIDER, provider),
                                                 fieldEquals(PROVIDER_ID, providerBankId))));
    return banks.isEmpty() ? null : banks.getFirst();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 7;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return fieldValues.isTrue(USER_CREATED);
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeUtf8String(values.get(NAME));
      outputStream.writeUtf8String(values.get(SHORT_NAME));
      outputStream.writeUtf8String(values.get(URL));
      outputStream.writeUtf8String(values.get(ICON));
      outputStream.writeUtf8String(values.get(COUNTRY));
      outputStream.writeUtf8String(values.get(DOWNLOAD_URL));
      outputStream.writeUtf8String(values.get(FID));
      outputStream.writeUtf8String(values.get(ORG));
      outputStream.writeBoolean(values.get(INVALID_POSITION));
      outputStream.writeBoolean(values.get(OFX_DOWNLOAD));
      outputStream.writeBoolean(values.get(SYNCHRO_ENABLED));
      outputStream.writeBoolean(values.get(USER_CREATED));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 7) {
        deserializeDataV7(fieldSetter, data);
      }
      else if (version == 6) {
        deserializeDataV6(fieldSetter, data);
      }
      else if (version == 5) {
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

    private void deserializeDataV7(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(SHORT_NAME, input.readUtf8String());
      fieldSetter.set(URL, input.readUtf8String());
      fieldSetter.set(ICON, input.readUtf8String());
      fieldSetter.set(COUNTRY, input.readUtf8String());
      fieldSetter.set(DOWNLOAD_URL, input.readUtf8String());
      fieldSetter.set(FID, input.readUtf8String());
      fieldSetter.set(ORG, input.readUtf8String());
      fieldSetter.set(INVALID_POSITION, input.readBoolean());
      fieldSetter.set(OFX_DOWNLOAD, input.readBoolean());
      fieldSetter.set(SYNCHRO_ENABLED, input.readBoolean());
      fieldSetter.set(USER_CREATED, input.readBoolean());
    }

    private void deserializeDataV6(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(SHORT_NAME, input.readUtf8String());
      fieldSetter.set(URL, input.readUtf8String());
      fieldSetter.set(ICON, input.readUtf8String());
      fieldSetter.set(DOWNLOAD_URL, input.readUtf8String());
      fieldSetter.set(FID, input.readUtf8String());
      fieldSetter.set(ORG, input.readUtf8String());
      fieldSetter.set(INVALID_POSITION, input.readBoolean());
      fieldSetter.set(OFX_DOWNLOAD, input.readBoolean());
      fieldSetter.set(SYNCHRO_ENABLED, input.readBoolean());
      fieldSetter.set(USER_CREATED, input.readBoolean());
    }

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(URL, input.readUtf8String());
      fieldSetter.set(DOWNLOAD_URL, input.readUtf8String());
      fieldSetter.set(FID, input.readUtf8String());
      fieldSetter.set(ORG, input.readUtf8String());
      fieldSetter.set(INVALID_POSITION, input.readBoolean());
      fieldSetter.set(OFX_DOWNLOAD, input.readBoolean());
      fieldSetter.set(SYNCHRO_ENABLED, input.readBoolean());
      fieldSetter.set(USER_CREATED, input.readBoolean());
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(URL, input.readUtf8String());
      fieldSetter.set(DOWNLOAD_URL, input.readUtf8String());
      fieldSetter.set(FID, input.readUtf8String());
      fieldSetter.set(ORG, input.readUtf8String());
      fieldSetter.set(INVALID_POSITION, input.readBoolean());
      fieldSetter.set(OFX_DOWNLOAD, input.readBoolean());
      fieldSetter.set(SYNCHRO_ENABLED, input.readBoolean());
      fieldSetter.set(USER_CREATED, false);
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      String url = input.readUtf8String();
      fieldSetter.set(URL, url);
      fieldSetter.set(DOWNLOAD_URL, url);
      fieldSetter.set(SYNCHRO_ENABLED, input.readBoolean());
      fieldSetter.set(USER_CREATED, false);
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(URL, input.readUtf8String());
      fieldSetter.set(USER_CREATED, false);
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, JavaStrings.read(input));
      fieldSetter.set(URL, JavaStrings.read(input));
      fieldSetter.set(USER_CREATED, false);
    }
  }

}
