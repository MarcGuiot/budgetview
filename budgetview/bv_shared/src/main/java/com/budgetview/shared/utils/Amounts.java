package com.budgetview.shared.utils;

import org.globsframework.core.utils.Strings;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Amounts {

  public static Double add(Double value1, Double value2) {
    if ((value1 == null) && (value2 == null)) {
      return null;
    }
    if (value1 == null) {
      return value2;
    }
    if (value2 == null) {
      return value1;
    }
    return value1 + value2;
  }

  /** Vrai si les signes concordent, zéro (ou presque, voir isNearZero) concordant avec tout. */
  public static boolean sameSignOrZero(double value1, double value2) {
    return Math.signum(value1) == Math.signum(value2) || Amounts.isNearZero(value1) || Amounts.isNearZero(value2);
  }

  public static boolean isNullOrZero(Double value) {
    return value == null || isNearZero(value);
  }

  public static boolean isNearZero(double value) {
    return value > -1E-6 && value < 1E-6;
  }

  public static double zeroIfNull(Double value) {
    return Utils.zeroIfNull(value);
  }

  public static boolean isNotZero(Double value) {
    return !isNullOrZero(value);
  }

  public static boolean isUnset(Double value) {
    return value == null;
  }

  public static double normalize(double value) {
    return isNearZero(value) ? 0 : value;
  }

  /** Signes avant et après la partie chiffrée, une fois retirés le texte, la devise et les parenthèses. */
  private static final Pattern SIGNED_NUMBER = Pattern.compile("([-+]*)([0-9.,]*)([-+]*)");

  /**
   * Lit un montant écrit par une banque ou un logiciel : séparateurs de milliers et décimal quelconques, devise
   * et espaces ignorés. Négatif quand un "-" précède ou suit le nombre ("-12,50", "12,50-") ou qu'il est entre
   * parenthèses, notation comptable ("(12,50)") ; des parenthèses autour de texte ("12,50 (EUR)") ne comptent pas. Sans chiffre ("", "-"), vaut 0.
   * Un "-" au milieu des chiffres ("12-34") lève une NumberFormatException.
   */
  public static double extractAmount(String amount) {
    String text = amount.replaceAll("[^0-9-+,.()]", "");
    boolean negative = isInParentheses(text);
    text = text.replaceAll("[()]", "");

    Matcher matcher = SIGNED_NUMBER.matcher(text);
    if (!matcher.matches()) {
      throw new NumberFormatException("For input string: \"" + amount + "\"");
    }
    negative |= matcher.group(1).contains("-") || matcher.group(3).contains("-");
    String number = matcher.group(2);

    String digits = number.replaceAll("[^0-9]", "");
    if (Strings.isNullOrEmpty(digits)) {
      return 0.0;
    }
    double value = Double.parseDouble(digits) / getCoef(number);
    return negative ? -value : value;
  }

  /** Vrai si une parenthèse ouvrante précède le premier chiffre et une fermante suit le dernier : "(12,50)", pas "12,50 (EUR)". */
  private static boolean isInParentheses(String text) {
    int first = -1;
    int last = -1;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c >= '0' && c <= '9') {
        if (first < 0) {
          first = i;
        }
        last = i;
      }
    }
    if (first < 0) {
      return false;
    }
    return text.lastIndexOf('(', first) >= 0 && text.indexOf(')', last) >= 0;
  }

  private static double getCoef(String amount) {
    int index = -1;
    double coef = 1.;
    for (int i = amount.length() - 1; i >= 0; i--) {
      if (amount.charAt(i) == '.' || amount.charAt(i) == ',') {
        index = amount.length() - i - 1;
        break;
      }
    }
    if (index != -1) {
      coef = Math.pow(10, index);
    }
    return coef;
  }

  public static boolean equal(Double val1, Double val2) {
    return Math.abs(val1 - val2) < 0.0001;
  }

  public static double diff(Double val1, Double val2) {
    if ((val1 == null) && (val2 == null)) {
      return 0.0;
    }
    if (val1 == null) {
      return -val2;
    }
    if (val2 == null) {
      return val1;
    }
    return val1 - val2;
  }

  public static double max(Double val1, Double planned, boolean isIncome) {
    if (val1 == null) {
      return planned;
    }
    if (planned == null) {
      return val1;
    }
    if (isIncome) {
      return Math.max(val1, planned);
    }
    else {
      if (planned > 0) {
        return Math.max(val1, planned);
      }
      if (planned < 0) {
        return Math.min(val1, planned);
      }
    }
    return val1;
  }

  public static double upperOrder(double value) {
    int power = (int)Math.log10(value);
    return Math.pow(10, power + 1);
  }

  /** Vrai si les deux valeurs sont non nulles et de même signe ; un presque zéro compte selon son signe. */
  public static boolean strictlySameSign(double first, double second) {
    return Math.signum(first) * Math.signum(second) > 0;
  }

  public static double[] split(Double totalAmount, int length) {
    if (length < 0) {
      throw new InvalidParameter("Length should be >0 but is: " + length);
    }
    double[] result = new double[length];
    double remaining = totalAmount;
    for (int i = 0; i < length - 1; i++) {
      result[i] = Math.floor(totalAmount / length);
      remaining -= result[i];
    }
    if (length > 0) {
      result[length - 1] = remaining;
    }
    return result;
  }

  public static double[] adjustTotal(Double[] values, double newTotal) {
    double[] result = new double[values.length];
    double total = 0.00;
    for (Double value : values) {
      total += value;
    }
    if (isNearZero(total)) {
      double[] split = split(newTotal, result.length);
      for (int i = 0; i < values.length; i++) {
        result[i] = values[i] + split[i];
      }
    }
    else {
      double ratio = newTotal / total;
      double remaining = newTotal;
      for (int i = 0; i < values.length - 1; i++) {
        result[i] = values[i] * ratio;
        remaining -= result[i];
      }
      if (values.length > 0) {
        result[values.length - 1] = remaining;
      }
    }
    return result;
  }
}
