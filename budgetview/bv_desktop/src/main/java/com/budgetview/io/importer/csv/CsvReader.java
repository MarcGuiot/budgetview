package com.budgetview.io.importer.csv;

import com.budgetview.desktop.importer.csv.CsvSeparator;
import com.budgetview.io.importer.csv.utils.InvalidCsvFileFormat;
import org.globsframework.core.utils.Strings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class CsvReader {
  // Année sur 2 ou 4 chiffres, en tête ou en fin ; jour et mois sur 1 ou 2 chiffres (5/1/2024, 2024/1/5).
  private static final String YEAR = "([0-9]{2}|[0-9]{4})";
  private static final String DAY_OR_MONTH = "[0-9]{1,2}";
  private static final String SEP = "[\\.\\-/]";
  private static final Pattern DATE_PATTERN =
    Pattern.compile(YEAR + SEP + DAY_OR_MONTH + SEP + DAY_OR_MONTH + "|" + DAY_OR_MONTH + SEP + DAY_OR_MONTH + SEP + YEAR);
  private static final Pattern CURRENCY_PATTERN = Pattern.compile("^(\u20AC|EUR|CHF|USD)|(\u20AC|EUR|CHF|USD)$", Pattern.CASE_INSENSITIVE);

  public static CsvSeparator findSeparator(String firstLine) throws InvalidCsvFileFormat {
    List<CsvSeparatorCounter> counters = new ArrayList<CsvSeparatorCounter>();
    for (CsvSeparator separator : CsvSeparator.values()) {
      counters.add(new CsvSeparatorCounter(separator));
    }

    // Un guillemet isolé (22" dans un libellé non cité) ne délimite rien : on compte alors tous les séparateurs.
    boolean quotesBalanced = firstLine.chars().filter(c -> c == '\"').count() % 2 == 0;
    boolean inQuotes = false;
    for (int i = 0; i < firstLine.length(); i++) {
      char c = firstLine.charAt(i);
      if (c == '\"' && quotesBalanced) {
        inQuotes = !inQuotes; // un guillemet doublé bascule deux fois
        continue;
      }
      if (inQuotes) {
        continue; // séparateurs écrits dans un titre entre guillemets
      }
      for (CsvSeparatorCounter counter : counters) {
        if (c == counter.separator.getSeparator()) {
          counter.increment();
        }
      }
    }

    Collections.sort(counters);

    List<CsvSeparator> separators = new ArrayList<CsvSeparator>();
    for (CsvSeparatorCounter counter : counters) {
      if (counter.count > 1) {
        separators.add(counter.separator);
      }
    }

    if (separators.isEmpty()) {
      throw new InvalidCsvFileFormat("Could not find separator for line: " + firstLine);
    }

    return separators.get(0);
  }

  public static List<String> parseLine(String line, CsvSeparator separator) {
    if (line == null) {
      return null;
    }
    List<String> elements = new ArrayList<String>();
    StringBuilder name = new StringBuilder();
    boolean inQuotes = false;
    boolean first = true;
    for (int i = 0; i < line.length(); ++i) {
      char c = line.charAt(i);
      if (inQuotes) {
        if (c != '\"') {
          name.append(c);
        }
        else if (i + 1 < line.length() && line.charAt(i + 1) == '\"') {
          name.append('\"'); // guillemet doublé du CSV standard
          i++;
        }
        else {
          inQuotes = false;
        }
      }
      else if (c == '\"' && first) {
        name.setLength(0); // espaces avant le guillemet ouvrant ignorés
        inQuotes = true;
        first = false;
      }
      else if (c == separator.getSeparator()) {
        elements.add(name.toString());
        name.setLength(0);
        first = true;
      }
      else if (c == ' ' && first) {
        name.append(c); // gardés si aucun guillemet ne suit
      }
      else {
        name.append(c);
        first = false;
      }
    }
    elements.add(name.toString());
    return elements;
  }

  public static TextType getTextType(String str) {
    if (Strings.isNullOrEmpty(str)) {
      return null;
    }
    str = str.replaceAll("\\s", "");
    if (DATE_PATTERN.matcher(str).matches()) {
      return TextType.DATE;
    }
    return isNumber(str) ? TextType.NUMBER : TextType.TEXT;
  }

  // Chiffres et . , - + ; avec au moins un chiffre, aussi la notation comptable (12,50), l'apostrophe suisse des
  // milliers (13'745.40) et une devise en tête ou en fin (12,50€, EUR-12,50), comme les lit Amounts.extractAmount.
  private static boolean isNumber(String str) {
    String core = CURRENCY_PATTERN.matcher(str).replaceAll("");
    boolean extended = core.length() != str.length();
    boolean digit = false;
    for (int i = 0; i < core.length(); i++) {
      char c = core.charAt(i);
      if (c >= '0' && c <= '9') {
        digit = true;
      }
      else if (c == '(' || c == ')' || c == '\'') {
        extended = true;
      }
      else if (c != '.' && c != ',' && c != '-' && c != '+') {
        return false;
      }
    }
    return digit || (!extended && core.length() > 0);
  }

  private static class CsvSeparatorCounter implements Comparable<CsvSeparatorCounter> {
    private final CsvSeparator separator;
    private int count;

    private CsvSeparatorCounter(CsvSeparator separator) {
      this.separator = separator;
    }

    public void increment() {
      count++;
    }

    public int compareTo(CsvSeparatorCounter other) {
      return Integer.signum(other.count - count);
    }
  }

  public enum TextType {
    DATE,
    NUMBER,
    TEXT
  }
}
