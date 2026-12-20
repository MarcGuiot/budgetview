package com.budgetview.session.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.JavaStrings;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BytesField;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.utils.GlobBuilder;
import org.globsframework.core.utils.exceptions.InvalidData;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class User {

  public static GlobType TYPE;

  public static StringField NAME;
  public static BooleanField AUTO_LOG;
  public static BytesField ENCRYPTED_PASSWORD;   // Chiffrement PBE a partir du mot de passe de l'utilisateur.
  public static BytesField LINK_INFO;  // information generee sur lequel on applique un PBE specific
  public static BooleanField IS_REGISTERED_USER;
  public final static byte LASTEST_VERSION = 4;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("user");
    NAME = builder.declareStringField("name", KeyField.ZERO);
    AUTO_LOG = builder.declareBooleanField("autoLog");
    ENCRYPTED_PASSWORD = builder.declareBytesField("encryptedPassword");
    LINK_INFO = builder.declareBytesField("linkInfo");
    IS_REGISTERED_USER = builder.declareBooleanField("isRegisteredUser");
    TYPE = builder.build();
  }

  public static Glob read(SerializedInput input) {
    byte version = input.readByte();
    switch (version) {
      case 1:
        return readV1(input);
      case 2:
        return readV2(input);
      case 3:
        return readV3(input);
      case 4:
        return readV4(input);
      default:
        throw new InvalidData("Reading version '" + version + "' not managed");
    }
  }

  public static void write(SerializedOutput output, Glob glob) {
    output.writeByte(LASTEST_VERSION);
    output.writeUtf8String(glob.get(NAME));
    output.writeBoolean(glob.get(AUTO_LOG));
    output.writeBytes(glob.get(ENCRYPTED_PASSWORD));
    output.writeBytes(glob.get(LINK_INFO));
    output.writeBoolean(glob.get(IS_REGISTERED_USER));
  }


  private static Glob readV1(SerializedInput input) {
    GlobBuilder builder = GlobBuilder.init(TYPE);
    builder.set(NAME, JavaStrings.read(input));
    builder.set(ENCRYPTED_PASSWORD, input.readBytes());
    builder.set(LINK_INFO, input.readBytes());
    builder.set(IS_REGISTERED_USER, input.readBoolean());
    builder.set(AUTO_LOG, false);
    return builder.get();
  }

  private static Glob readV2(SerializedInput input) {
    GlobBuilder builder = GlobBuilder.init(TYPE);
    builder.set(NAME, JavaStrings.read(input));
    builder.set(ENCRYPTED_PASSWORD, input.readBytes());
    builder.set(LINK_INFO, input.readBytes());
    builder.set(IS_REGISTERED_USER, input.readBoolean());
    Boolean hasPassword = input.readBoolean();
    builder.set(AUTO_LOG, false);
    return builder.get();
  }

  private static Glob readV3(SerializedInput input) {
    GlobBuilder builder = GlobBuilder.init(TYPE);
    builder.set(NAME, JavaStrings.read(input));
    builder.set(AUTO_LOG, input.readBoolean());
    builder.set(ENCRYPTED_PASSWORD, input.readBytes());
    builder.set(LINK_INFO, input.readBytes());
    builder.set(IS_REGISTERED_USER, input.readBoolean());
    return builder.get();
  }

  private static Glob readV4(SerializedInput input) {
    GlobBuilder builder = GlobBuilder.init(TYPE);
    builder.set(NAME, input.readUtf8String());
    builder.set(AUTO_LOG, input.readBoolean());
    builder.set(ENCRYPTED_PASSWORD, input.readBytes());
    builder.set(LINK_INFO, input.readBytes());
    builder.set(IS_REGISTERED_USER, input.readBoolean());
    return builder.get();
  }
}
