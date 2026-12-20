package com.budgetview.io.importer.analyzer;

import com.budgetview.model.Month;
import com.budgetview.model.Transaction;
import com.budgetview.model.TransactionType;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.FieldValue;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.utils.Log;
import org.globsframework.core.utils.Utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Pattern;

import static org.globsframework.core.model.FieldValue.value;

public abstract class AbstractTransactionTypeFinalizer implements TransactionTypeFinalizer {
  static Pattern ALL = Pattern.compile(".*");

  String replace(Glob transaction, String newLabel, final StringField field,
                 Pattern labelRegexp, final Pattern placementRegexp) {
    String fileContentValue = transaction.get(field);
    if (fileContentValue != null) {
      if (labelRegexp == null) {
        labelRegexp = ALL;
      }
      try {
        return replace(labelRegexp, placementRegexp, fileContentValue.replace("$", "\\$"), newLabel);
      }
      catch (RuntimeException e) {
        Log.write("[Import] Label error: " + labelRegexp + " - place:" + placementRegexp + " - file content: " + fileContentValue
                  + "  - newlabel: " + newLabel, e);
        return fileContentValue;
      }
    }
    else if (labelRegexp != null) {
      return null;
    }
    return newLabel;
  }

  protected void setTransactionType(Glob transaction,
                                    GlobRepository repository,
                                    TransactionType transactionType,
                                    String date,
                                    SimpleDateFormat format, StringField field, String label) {
    Key key = transaction.getKey();
    int transactionTypeId = transactionType.getId();
    if (date == null) {
      repository.update(key, FieldValue.value(Transaction.TRANSACTION_TYPE, transactionTypeId),
                        value(field, label));
      return;
    }
    try {
      Date parsedDate = getDate(transaction, format, date);
      repository.update(key,
                        value(Transaction.TRANSACTION_TYPE, transactionTypeId),
                        value(field, label),
                        value(Transaction.MONTH, Month.getMonthId(parsedDate)),
                        value(Transaction.DAY, Month.getDay(parsedDate)),
                        value(Transaction.BUDGET_MONTH, Month.getMonthId(parsedDate)),
                        value(Transaction.BUDGET_DAY, Month.getDay(parsedDate)));
    }
    catch (ParseException e) {
      repository.update(key,
                        value(Transaction.TRANSACTION_TYPE, transactionTypeId),
                        value(field, label));
    }
  }

  private Date getDate(Glob transaction, SimpleDateFormat format, String dateString) throws ParseException {
    Date date = format.parse(dateString);
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    if (calendar.get(Calendar.YEAR) == 1970) {
      int bankMonthId = transaction.get(Transaction.BANK_MONTH);
      Calendar bankCalendar = Calendar.getInstance();
      bankCalendar.set(Month.toYear(bankMonthId),
                       Month.toMonth(bankMonthId) - 1,
                       transaction.get(Transaction.BANK_DAY));
      calendar.set(Calendar.YEAR, Month.toYear(bankMonthId));
      if (calendar.after(bankCalendar)) {
        calendar.set(Calendar.YEAR, Month.toYear(bankMonthId) - 1);
      }
      date = calendar.getTime();
    }
    return date;
  }


  // Repris de l'ancien Utils.replace de Globs, absent du Globs public
  static String replace(Pattern sourcePattern, Pattern placementRegexp, String sourceString, String targetString) {
    java.util.regex.Matcher groupMatcher = sourcePattern.matcher(sourceString);
    if (!groupMatcher.matches()) {
      return null;
    }
    StringBuffer buffer = new StringBuffer();
    java.util.regex.Matcher matcher = placementRegexp.matcher(targetString);
    while (matcher.find()) {
      int group;
      try {
        group = Integer.parseInt(matcher.group(1));
        try {
          matcher.appendReplacement(buffer, groupMatcher.group(group));
        }
        catch (IndexOutOfBoundsException e) {
          Log.write("[Globs] Missing group '" + group + "' on " + targetString + " for pattern " +
                    placementRegexp.toString() + " and " + groupMatcher.pattern().toString());
          return null;
        }
      }
      catch (IndexOutOfBoundsException e) {
        Log.write("[Globs] Pattern error: " + matcher.pattern().toString() + " on " + targetString);
        return null;
      }
    }
    matcher.appendTail(buffer);
    return buffer.toString();
  }
}
