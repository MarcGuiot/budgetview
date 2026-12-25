package com.budgetview.desktop.importer.csv;

import com.budgetview.io.importer.csv.CsvReader;
import com.budgetview.io.importer.csv.CsvType;
import com.budgetview.io.importer.csv.utils.InvalidCsvFileFormat;
import junit.framework.TestCase;
import org.globsframework.utils.TestUtils;

/**
 * Lecteur CSV : choix du séparateur, découpage des lignes, type de chaque colonne.
 * Le type d'une colonne (date, nombre, texte), déduit de ses deux premières valeurs par le dialogue d'import,
 * filtre les choix proposés dans sa liste déroulante (CsvType.getMappers) : une date lue comme du texte ne peut
 * pas être déclarée « Date banque ».
 */
public class CsvReaderTest extends TestCase {

  public void testName() throws Exception {
    check(";az;RE", CsvSeparator.SEMICOLON, "", "az", "RE");
    check("az;RE", CsvSeparator.SEMICOLON, "az", "RE");
    check("az;RE;", CsvSeparator.SEMICOLON, "az", "RE", "");
    check("az;\"k;F\";RE;", CsvSeparator.SEMICOLON, "az", "k;F", "RE", "");
    check("az;\"k;F\"", CsvSeparator.SEMICOLON, "az", "k;F");
    check("\"k;F\"", CsvSeparator.SEMICOLON, "k;F");
    check("aa\"k;F", CsvSeparator.SEMICOLON, "aa\"k", "F");
    check("aa\"k\";F", CsvSeparator.SEMICOLON, "aa\"k\"", "F");
    check("aa\"k\";\"\";F", CsvSeparator.SEMICOLON, "aa\"k\"", "","F");
  }

  // --- Séparateur, choisi sur la première ligne (en-tête, ou ligne de préambule que le dialogue saute si elle échoue)

  public void testSeparatorIsTheMostFrequentOne() throws Exception {
    checkSeparator(CsvSeparator.SEMICOLON, "Date;Libellé;Montant");
    checkSeparator(CsvSeparator.COMMA, "Date,Libellé,Montant");
    checkSeparator(CsvSeparator.TAB, "Date\tLibellé\tMontant");
    checkSeparator(CsvSeparator.COLON, "Date:Libellé:Montant");
    checkSeparator(CsvSeparator.SEMICOLON, "Date:Bank;Label;Amount;Envelope,with:others"); // CsvImportTest.testSeparatorSelection
    checkSeparator(CsvSeparator.SEMICOLON, "Date;Écran 22\" large;Montant;Note"); // guillemet isolé : ignoré, tous les séparateurs comptent
    checkSeparator(CsvSeparator.SEMICOLON, "Extrait de compte jusqu'au: 04.04.2012 ;;;"); // préambule de CsvImportTest.testOther1
  }

  // Voulu : il faut au moins deux séparateurs, donc trois colonnes, le minimum de l'aide (date, libellé, montant,
  // faq/import/import_csv.html). Une ligne de préambule à un seul séparateur est ainsi sautée
  // (CsvImportTest.testWithNotFoundSeparator : « more,infos »).
  public void testAtLeastTwoSeparatorsAreRequired() throws Exception {
    checkNoSeparator("date;amount");
    checkNoSeparator("more,infos");
    checkNoSeparator("Blah;,:\tblah");
    checkNoSeparator("");
  }

  // À égalité, l'ordre de CsvSeparator l'emporte : virgule, tabulation, deux-points, point-virgule.
  public void testTieIsWonByTheFirstSeparatorInDeclarationOrder() throws Exception {
    checkSeparator(CsvSeparator.COMMA, "a,b,c;d;e");
    checkSeparator(CsvSeparator.COMMA, "a;b;c,d,e");
    checkSeparator(CsvSeparator.TAB, "a\tb\tc;d;e");
    checkSeparator(CsvSeparator.COLON, "a:b:c;d;e");
  }

  // Corrigé (lot D, décision de Matthieu) : les séparateurs écrits entre guillemets ne sont pas comptés. Avant, la
  // virgule était choisie ici et les colonnes affichées mêlaient plusieurs titres.
  public void testSeparatorsInsideQuotesAreNotCounted() throws Exception {
    checkSeparator(CsvSeparator.SEMICOLON, "\"Date, opération\";\"Libellé, détaillé\";\"Montant, €\"");
    checkSeparator(CsvSeparator.SEMICOLON, "\"Date\";\"Libellé \"\"court\"\", net\";\"Montant\"");
    checkSeparator(CsvSeparator.SEMICOLON, "\"Numéro de compte\";\"Nom du compte\";\"Date valeur\""); // en-tête ING
  }

  // Limite figée : une virgule dans un titre sans guillemets compte encore, et l'emporte ici (3 contre 2).
  public void testSeparatorsInsideUnquotedTitlesAreCounted() throws Exception {
    checkSeparator(CsvSeparator.COMMA, "Date valeur;Libellé;Montant (en €, net, TTC)");
  }

  // --- Découpage d'une ligne

  public void testQuotedFields() throws Exception {
    check("a;\"\";b", CsvSeparator.SEMICOLON, "a", "", "b");
    check("a;;b", CsvSeparator.SEMICOLON, "a", "", "b");
    check(";", CsvSeparator.SEMICOLON, "", "");
    check("", CsvSeparator.SEMICOLON, "");
    check("2024/01/02,\"IKEA, Paris\",\"-1,234.50\"", CsvSeparator.COMMA, "2024/01/02", "IKEA, Paris", "-1,234.50");
    check("a\t\"b\tc\"\td", CsvSeparator.TAB, "a", "b\tc", "d");
    check("a;\"k;F\" ;b", CsvSeparator.SEMICOLON, "a", "k;F ", "b");
    check("a;\"k\"x;b", CsvSeparator.SEMICOLON, "a", "kx", "b");
    assertNull(CsvReader.parseLine(null, CsvSeparator.SEMICOLON));
  }

  // Un guillemet jamais refermé protège tout le reste de la ligne.
  public void testUnclosedQuoteKeepsTheRestOfTheLine() throws Exception {
    check("a;\"non fermé;b", CsvSeparator.SEMICOLON, "a", "non fermé;b");
  }

  // Corrigé (lot D, décision de Matthieu) : le CSV standard (Excel, LibreOffice) écrit un guillemet dans un champ entre
  // guillemets en le doublant. Avant, seul le premier de la paire était retiré, et un séparateur placé après coupait le
  // champ : libellé tronqué, montant lu dans la mauvaise colonne (0,00), sans message.
  public void testDoubledQuotes() throws Exception {
    check("2024/01/02;\"Paiement \"\"CB\"\" IKEA\";-10,00", CsvSeparator.SEMICOLON,
          "2024/01/02", "Paiement \"CB\" IKEA", "-10,00");
    check("a;\"dit \"\"bonjour\"\" ici\";b", CsvSeparator.SEMICOLON, "a", "dit \"bonjour\" ici", "b");
    check("a;\"\"\"cité\"\"\";b", CsvSeparator.SEMICOLON, "a", "\"cité\"", "b");
    check("\"a\"\"b\"", CsvSeparator.SEMICOLON, "a\"b");
    check("a;\"x \"\";\"\" y\";b", CsvSeparator.SEMICOLON, "a", "x \";\" y", "b");
    check("2024/01/08;\"Magasin \"\"Bio; Vrac\"\"\";-100;b", CsvSeparator.SEMICOLON,
          "2024/01/08", "Magasin \"Bio; Vrac\"", "-100", "b");
  }

  // Corrigé (lot D, décision de Matthieu) : les espaces avant le guillemet ouvrant sont ignorés. Avant, le guillemet
  // devenait ordinaire et le séparateur coupait le champ, décalant les colonnes suivantes.
  public void testSpacesBeforeOpeningQuoteAreIgnored() throws Exception {
    check("a; \"k;F\";b", CsvSeparator.SEMICOLON, "a", "k;F", "b");
    check("a;  \"k;F\";b", CsvSeparator.SEMICOLON, "a", "k;F", "b");
    check("a; k;b", CsvSeparator.SEMICOLON, "a", " k", "b"); // sans guillemet, les espaces restent
    check("a;  ;b", CsvSeparator.SEMICOLON, "a", "  ", "b");
    check("a; k \"x\";b", CsvSeparator.SEMICOLON, "a", " k \"x\"", "b");
  }

  // Défaut soupçonné : l'aide (derniers_changements.html, version 2.34) annonce les valeurs « encadrées de
  // guillemets ("...") ou de quotes ('...') ». Les apostrophes ne sont ni retirées ni protectrices.
  public void testSingleQuotesAreNotHandled() throws Exception {
    check("a;'k;F';b", CsvSeparator.SEMICOLON, "a", "'k", "F'", "b");
    check("'k';'F'", CsvSeparator.SEMICOLON, "'k'", "'F'");
  }

  // --- Type d'une colonne

  public void testDate() throws Exception {
    checkIsADate("30.24.1993");
    checkIsADate("30-24-1993");
    checkIsADate("30/24/1993");
    checkIsADate("30/24/93");
    checkIsADate("1000/12/01");
    checkIsADate("01/02/2024");
    checkIsADate("2024/01/02 ");
    checkIsADate("99/99/9999"); // seule la forme est vérifiée
    checkIsNotADate("1/1/1");
    checkIsNotADate("1/1");
    checkIsNotADate("DFG");
    checkIsNotADate("345");
  }

  // Corrigé (lot D, décision de Matthieu) : un jour ou un mois sans zéro initial est une date, comme pour le choix du
  // format et la lecture de la date ensuite (DateFormatAnalyzer, SimpleDateFormat). Avant, la colonne n'offrait aucun
  // choix de date, et passait même pour un montant avec des tirets ou des points.
  public void testDatesWithoutLeadingZero() throws Exception {
    checkIsADate("1/2/2024");
    checkIsADate("01/2/2024");
    checkIsADate("1/02/2024");
    checkIsADate("2024/1/2");
    checkIsADate("2024-1-2");
    checkIsADate("1.2.24");
    assertTrue(offersDateChoice("1/2/2024"));
    assertTrue(offersDateChoice("1.2.24"));
    assertTrue(offersDateChoice("01/02/2024"));
    checkIsANumber("1.234.567"); // milliers à points : partie centrale sur 3 chiffres, pas une date
    checkIsANumber("2024"); // l'année seule non plus
  }

  // Limites, hors des formats de l'aide (AAAA/MM/JJ, MM/JJ/AAAA, JJ/MM/AAAA) : date collée, date avec heure.
  public void testCompactDatesAndDatesWithTime() throws Exception {
    checkType(CsvReader.TextType.NUMBER, "20240102");
    checkType(CsvReader.TextType.TEXT, "01.02.24 10:30");
    checkType(CsvReader.TextType.TEXT, "2024-01-02T10:30");
  }

  public void testNumber() throws Exception {
    checkIsANumber("34.3");
    checkIsANumber("4.3");
    checkIsANumber("4.3");
    checkIsANumber("+ 4,3");
    checkIsANumber("3 4345");
    checkIsANumber("1 234,56");
    checkIsANumber("12,50-");
    checkIsANumber("+12");
    checkIsNotANumber("3sT r");
    checkIsNotANumber("sT 34r");
    checkIsNotANumber("sT34");
    checkIsNotANumber("CB 12");
    assertNull(CsvReader.getTextType(""));
    assertNull(CsvReader.getTextType(null));
  }

  // Seuls des chiffres et . , - + font un nombre : « - », « , » ou « 1.2.3 » en sont.
  public void testPunctuationAloneIsANumber() throws Exception {
    checkIsANumber("-");
    checkIsANumber(",");
    checkIsANumber("1.2.3");
  }

  // Corrigé (lot D, décision de Matthieu) : un montant avec sa devise (€, EUR, CHF, USD, en tête ou en fin), en
  // notation comptable ou avec l'apostrophe suisse des milliers est un nombre, comme le lit Amounts.extractAmount.
  // Avant, la colonne n'offrait pas le choix « Montant ».
  public void testAmountsWithCurrencyParenthesesOrApostrophe() throws Exception {
    checkAmount("12,50 €", 12.5);
    checkAmount("12,50€", 12.5);
    checkAmount("€12.50", 12.5);
    checkAmount("-12,50 EUR", -12.5);
    checkAmount("EUR -12,50", -12.5);
    checkAmount("12.50 eur", 12.5);
    checkAmount("CHF 13'745.40", 13745.4);
    checkAmount("-1,234.50 USD", -1234.5);
    checkAmount("(12,50)", -12.5);
    checkAmount("(12,50) €", -12.5);
    checkAmount("13'745.40", 13745.4);
  }

  // Reste strict : Amounts.extractAmount lirait 12 dans « CB 12 », seul ce contrôle l'en empêche.
  public void testTextIsNotTakenForAnAmount() throws Exception {
    checkIsNotANumber("CB 12");
    checkIsNotANumber("12 CB");
    checkIsNotANumber("EUR");
    checkIsNotANumber("€");
    checkIsNotANumber("'");
    checkIsNotANumber("()");
    checkIsNotANumber("EUROPE 12");
    checkIsNotANumber("12 GBP");
    checkIsNotANumber("L'AN 2024");
  }

  private void checkAmount(String value, double expected) {
    checkIsANumber(value);
    assertEquals(value, expected, com.budgetview.shared.utils.Amounts.extractAmount(value), 0.0001);
  }

  private void check(final String line, CsvSeparator separator, String ...expected) {
    TestUtils.assertEquals(CsvReader.parseLine(line, separator), expected);
  }

  private void checkSeparator(CsvSeparator expected, String firstLine) throws Exception {
    assertEquals(firstLine, expected, CsvReader.findSeparator(firstLine));
  }

  private void checkNoSeparator(String firstLine) {
    try {
      CsvReader.findSeparator(firstLine);
      fail(firstLine);
    }
    catch (InvalidCsvFileFormat e) {
      // attendu
    }
  }

  private boolean offersDateChoice(String value) {
    for (CsvType.Mapper mapper : CsvType.getMappers(CsvReader.getTextType(value))) {
      if (mapper.field == CsvType.BANK_DATE) {
        return true;
      }
    }
    return false;
  }

  private void checkType(CsvReader.TextType expected, String value) {
    assertEquals(value, expected, CsvReader.getTextType(value));
  }

  private void checkIsADate(final String fgd) {
    assertTrue(fgd, CsvReader.getTextType(fgd) == CsvReader.TextType.DATE);
  }

  private void checkIsNotADate(final String fgd) {
    assertTrue(fgd, CsvReader.getTextType(fgd) != CsvReader.TextType.DATE);
  }

  private void checkIsANumber(final String fgd) {
    assertTrue(fgd, CsvReader.getTextType(fgd) == CsvReader.TextType.NUMBER);
  }

  private void checkIsNotANumber(final String fgd) {
    assertTrue(fgd, CsvReader.getTextType(fgd) != CsvReader.TextType.NUMBER);
  }
}
