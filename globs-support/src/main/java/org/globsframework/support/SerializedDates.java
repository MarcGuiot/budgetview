package org.globsframework.support;

import org.globsframework.utils.Dates;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Dates dans les flux sérialisés, au format de l'ancien SerializedOutput.writeDate (absent du Globs public, comme
 * readDate) : un long brut en millisecondes, -1 pour null. Les LocalDate sont écrites à minuit local et relues
 * dans le fuseau du système (Dates).
 */
public class SerializedDates {

  public static void writeDate(SerializedOutput output, LocalDate date) {
    writeDate(output, Dates.toDate(date));
  }

  public static void writeDateTime(SerializedOutput output, ZonedDateTime date) {
    writeDate(output, Dates.toDate(date));
  }

  public static void writeDate(SerializedOutput output, Date date) {
    output.write(date == null ? -1L : date.getTime());
  }

  public static LocalDate readDate(SerializedInput input) {
    return Dates.toLocalDate(readUtilDate(input));
  }

  public static ZonedDateTime readDateTime(SerializedInput input) {
    return Dates.toZonedDateTime(readUtilDate(input));
  }

  public static Date readUtilDate(SerializedInput input) {
    long time = input.readNotNullLong();
    return time == -1 ? null : new Date(time);
  }

  private SerializedDates() {
  }
}
