package com.budgetview.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

public class User {

  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;
  public static StringField EMAIL;
  public static StringField ACTIVATION_CODE;
  public static BytesField SIGNATURE;

  public static IntegerField LICENSE_ACTIVATION_STATE;
  public static DirectLink LICENSE_ACTIVATION_STATE_LINK;

  public static BooleanField CONNECTED;

  public static BooleanField IS_REGISTERED_USER;

  public static BooleanField IS_DEMO_USER;

  public static BooleanField AUTO_LOGIN;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("user");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name");
    EMAIL = builder.declareStringField("email");
    ACTIVATION_CODE = builder.declareStringField("activationCode");
    SIGNATURE = builder.declareBytesField("signature");
    LICENSE_ACTIVATION_STATE = builder.declareIntegerField("licenseActivationState");
    CONNECTED = builder.declareBooleanField("connected", DefaultBoolean.create(false));
    IS_REGISTERED_USER = builder.declareBooleanField("isRegisteredUser");
    IS_DEMO_USER = builder.declareBooleanField("isDemoUser", DefaultBoolean.create(false));
    AUTO_LOGIN = builder.declareBooleanField("autoLogin", DefaultBoolean.create(false));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        LICENSE_ACTIVATION_STATE_LINK = Links.first(LICENSE_ACTIVATION_STATE_LINK, linkModel.getDirectLinkBuilder(null, "licenseActivationState", false).add(LICENSE_ACTIVATION_STATE, LicenseActivationState.ID).publish());
    });
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }

  public static boolean isDemoUser(Glob user) {
    return user.isTrue(User.IS_DEMO_USER);
  }

  public static boolean isRegistered(GlobRepository repository) {
    Glob user = repository.get(KEY);
    return user != null && user.isTrue(IS_REGISTERED_USER);
  }
}
