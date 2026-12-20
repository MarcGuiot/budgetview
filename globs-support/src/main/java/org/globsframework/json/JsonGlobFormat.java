package org.globsframework.json;

import org.globsframework.utils.Dates;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class JsonGlobFormat {

  private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

  public static String toString(Date date) {
    if (date == null) {
      return null;
    }
    synchronized (DATE_FORMAT) {
      return DATE_FORMAT.format(date);
    }
  }

  public static String toString(LocalDate date) {
    return toString(Dates.toDate(date));
  }

  public static String toString(ZonedDateTime date) {
    return toString(Dates.toDate(date));
  }

  public static Date parseDate(String date) throws ParseException {
    if (date == null) {
      return null;
    }
    synchronized (DATE_FORMAT) {
      return DATE_FORMAT.parse(date);
    }
  }
}
