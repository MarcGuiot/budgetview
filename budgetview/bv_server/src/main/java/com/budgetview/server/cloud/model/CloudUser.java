package com.budgetview.server.cloud.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.AutoIncrement;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.model.Provider;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.*;

public class CloudUser {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LANG;

  public static StringField EMAIL;

  public static DateTimeField CREATION_DATE;

  public static BooleanField EMAIL_VERIFIED;

  public static IntegerField PROVIDER;
  public static DirectLink PROVIDER_LINK;

  public static IntegerField PROVIDER_USER_ID;

  public static StringField PROVIDER_ACCESS_TOKEN;

  public static StringField STRIPE_CUSTOMER_ID;

  public static StringField STRIPE_TOKEN;

  public static StringField STRIPE_SUBSCRIPTION_ID;

  public static StringField LAST_STRIPE_INVOICE_EVENT_ID;

  public static DateField SUBSCRIPTION_END_DATE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("cloudUser");
    ID = builder.declareIntegerField("id", KeyField.ZERO, AutoIncrement.INSTANCE);
    LANG = builder.declareStringField("lang");
    EMAIL = builder.declareStringField("email");
    CREATION_DATE = builder.declareDateTimeField("creationDate");
    EMAIL_VERIFIED = builder.declareBooleanField("emailVerified", DefaultBoolean.create(false));
    PROVIDER = builder.declareIntegerField("provider");
    PROVIDER_USER_ID = builder.declareIntegerField("providerUserId");
    PROVIDER_ACCESS_TOKEN = builder.declareStringField("providerAccessToken");
    STRIPE_CUSTOMER_ID = builder.declareStringField("stripeCustomerId");
    STRIPE_TOKEN = builder.declareStringField("stripeToken");
    STRIPE_SUBSCRIPTION_ID = builder.declareStringField("stripeSubscriptionId");
    LAST_STRIPE_INVOICE_EVENT_ID = builder.declareStringField("lastStripeInvoiceEventId");
    SUBSCRIPTION_END_DATE = builder.declareDateField("subscriptionEndDate");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROVIDER_LINK = Links.first(PROVIDER_LINK, linkModel.getDirectLinkBuilder(null, "provider", false).add(PROVIDER, Provider.ID).publish());
    });
    TYPE = builder.build();
  }
}
