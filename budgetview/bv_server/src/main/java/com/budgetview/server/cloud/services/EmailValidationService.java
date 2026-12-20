package com.budgetview.server.cloud.services;

import org.globsframework.utils.Dates;
import com.budgetview.server.cloud.model.CloudEmailValidation;
import com.budgetview.server.cloud.model.CloudUser;
import com.budgetview.server.cloud.utils.RandomStrings;
import com.budgetview.server.cloud.utils.ValidationFailed;
import com.budgetview.server.license.mail.Mailer;
import com.budgetview.shared.cloud.CloudConstants;
import com.budgetview.shared.cloud.CloudValidationStatus;
import org.apache.log4j.Logger;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.sqlstreams.GlobsDatabase;
import org.globsframework.sqlstreams.SqlConnection;
import org.globsframework.sqlstreams.constraints.Where;
import org.globsframework.sqlstreams.exceptions.GlobsSqlException;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.directory.Directory;
import org.globsframework.utils.exceptions.ItemAlreadyUsed;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.utils.exceptions.TimeExpired;
import org.globsframework.core.utils.exceptions.TooManyItems;

import javax.mail.MessagingException;
import java.util.Date;

import static org.globsframework.utils.Dates.hoursLater;
import static org.globsframework.utils.Dates.now;

public class EmailValidationService {

  private static Logger logger = Logger.getLogger("EmailValidationService");

  private final GlobsDatabase database;
  private final Mailer mailer;
  private final RandomStrings sessionIds = new RandomStrings();

  public static Date forcedTokenExpirationDate;

  public EmailValidationService(Directory directory) {
    this.database = directory.get(GlobsDatabase.class);
    this.mailer = directory.get(Mailer.class);
  }

  public boolean sendDeviceValidationTempCode(Integer userId, String email, String lang) throws GlobsSqlException, MessagingException {
    return mailer.sendCloudDeviceVerificationEmail(email, lang, createCode(userId, email, 8));
  }

  public boolean sendSubscriptionEmailValidationLink(Integer userId, String email, String lang) throws GlobsSqlException, MessagingException {
    String code = createCode(userId, email, 24);
    String url = CloudConstants.getSubscriptionValidationUrl(code);
    return mailer.sendSubscriptionEmailValidationLink(email, lang, url);
  }

  public boolean setNewEmailValidationCode(Integer userId, String newEmail, String lang) {
    String code = createCode(userId, newEmail, 24);
    return mailer.sendEmailModificationValidationLink(newEmail, lang, code);
  }

  public String createCode(Integer userId, String email, int length) {
    String validationCode = sessionIds.next(length);
    SqlConnection connection = database.connect();
    try {
      connection
        .startDelete(CloudEmailValidation.TYPE, Where.fieldEquals(CloudEmailValidation.CODE, validationCode))
        .execute();

      connection
        .startCreate(CloudEmailValidation.TYPE)
        .set(CloudEmailValidation.CODE, validationCode)
        .set(CloudEmailValidation.EMAIL, email)
        .set(CloudEmailValidation.USER, userId)
        .set(CloudEmailValidation.CREATION_DATE, Dates.toZonedDateTime(now()))
        .set(CloudEmailValidation.EXPIRATION_DATE, Dates.toZonedDateTime(getTokenExpirationDate()))
        .run();
    }
    finally {
      try {
        connection.commitAndClose();
      }
      catch (GlobsSqlException e) {
        logger.error("Commit failed when sending temp code for user: " + userId + " with email: " + email, e);
      }
    }

    logger.debug("Temp code is " + validationCode);
    return validationCode;
  }

  public void checkTempCode(Integer userId, String validationCode) throws ValidationFailed {
    if (Strings.isNullOrEmpty(validationCode)) {
      throw new ValidationFailed(CloudValidationStatus.UNKNOWN_VALIDATION_CODE);
    }

    SqlConnection connection = database.connect();
    try {
      GlobList entries = connection.selectAll(CloudEmailValidation.TYPE, Where.fieldEquals(CloudEmailValidation.CODE, validationCode));
      if (entries.isEmpty()) {
        logger.debug("No user found for validation code " + validationCode);
        throw new ValidationFailed(CloudValidationStatus.UNKNOWN_VALIDATION_CODE);
      }
      Glob entry = entries.getFirst();
      Date referenceCodeDate = Dates.toDate(entry.get(CloudEmailValidation.EXPIRATION_DATE));
      if (referenceCodeDate == null || now().after(referenceCodeDate)) {
        logger.debug("Temp token expired since " + referenceCodeDate);
        throw new ValidationFailed(CloudValidationStatus.TEMP_VALIDATION_CODE_EXPIRED);
      }
    }
    catch (ItemNotFound itemNotFound) {
      logger.info("No user found with id " + userId);
      throw new ValidationFailed(CloudValidationStatus.UNKNOWN_VALIDATION_CODE);
    }
    catch (TooManyItems tooManyItems) {
      logger.info("Several users found with id " + userId);
      throw new ValidationFailed(CloudValidationStatus.UNKNOWN_VALIDATION_CODE);
    }
    finally {
      try {
        connection.commitAndClose();
      }
      catch (GlobsSqlException e) {
        logger.error("Commit failed when checking temp code for: " + userId, e);
      }
    }
  }

  public static void forceTokenExpirationDate(Date date) {
    forcedTokenExpirationDate = date;
  }

  public Date getTokenExpirationDate() {
    Date result;
    if (forcedTokenExpirationDate != null) {
      result = forcedTokenExpirationDate;
      forcedTokenExpirationDate = null;
    }
    else {
      result = hoursLater(1);
    }
    logger.debug("Created expiration date: " + result);
    return result;
  }

  public Glob getUser(String code) throws ItemNotFound, ItemAlreadyUsed, TimeExpired {
    SqlConnection connection = database.connect();
    try {
      GlobList items =
        connection.selectAll(CloudEmailValidation.TYPE, Where.fieldEquals(CloudEmailValidation.CODE, code));
      if (items.isEmpty()) {
        throw new ItemNotFound();
      }
      Glob item = items.getFirst();
      if (item.isTrue(CloudEmailValidation.VALIDATED)) {
        throw new ItemAlreadyUsed();
      }
      Date expirationDate = Dates.toDate(item.get(CloudEmailValidation.EXPIRATION_DATE));
      if (now().after(expirationDate)) {
        throw new TimeExpired();
      }

      Integer userId = item.get(CloudEmailValidation.USER);
      return connection.selectUnique(CloudUser.TYPE, Where.fieldEquals(CloudUser.ID, userId));
    }
    finally {
      try {
        connection.commitAndClose();
      }
      catch (GlobsSqlException e) {
        logger.error("Commit failed when finding user id for code: " + code, e);
      }
    }
  }

  public void setCodeValidated(String code, SqlConnection connection) {
    connection.startUpdate(CloudEmailValidation.TYPE, Where.fieldEquals(CloudEmailValidation.CODE, code))
      .set(CloudEmailValidation.VALIDATED, true)
      .run();
  }
}
