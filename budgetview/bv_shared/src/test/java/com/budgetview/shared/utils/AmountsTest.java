package com.budgetview.shared.utils;

import junit.framework.TestCase;
import org.globsframework.utils.TestUtils;
import org.globsframework.core.utils.exceptions.InvalidParameter;

public class AmountsTest extends TestCase {

  public void testExtractAmount() throws Exception {
    checkExtract(0.2, "0.2");
    checkExtract(0.2, "0,20");
    checkExtract(0.20, "0.2");
    checkExtract(0.02, "0.02");
    checkExtract(6, "6");
    checkExtract(33, "33");
    checkExtract(100, "100");
    checkExtract(100.2, "100,2");
    checkExtract(100.23, "100,23");
    checkExtract(2223.9, "2,223.9");
    checkExtract(2223.9, "2,223.90");
    checkExtract(2223.9, "2223,9");
    checkExtract(2223.9, "2223,90");
    checkExtract(2223.9, "2.223,90");
    checkExtract(2223.9, "2.223,9");
    checkExtract(2223.9, "2 223,9");
    checkExtract(2223.9, "2 223.9");
    checkExtract(2223.9, "2 223.90");
    checkExtract(2223.9, "2 223,90");
    checkExtract(2223, "2223");
    checkExtract(2.223, "2,223");
    checkExtract(2.223, "2.223");
    checkExtract(2223, "2 223");
    checkExtract(-2223, "-2 223");
    checkExtract(-2223, "--2 223");
    checkExtract(2223, "2" + '\u00A0' + "223,00 ");
    checkExtract(2223, "2" + '\u00A0' + "223,00" + '\u00A0');

    checkExtract(1222.223, "1,222.223");
    checkExtract(1222.2, "1,222.2");
    checkExtract(1222., "1,222.");

    checkExtract(13745.40, "13'745.40"); // en suisse
  }

  public void testExtractAmountIgnoresTextAndCurrency() throws Exception {
    checkExtract(0.0, "");
    checkExtract(0.0, " ");
    checkExtract(0.0, "abc");
    checkExtract(0.0, "+");
    checkExtract(12.5, "+12,50");
    checkExtract(-12.5, "- 12,50");
    checkExtract(12.5, "12,50 EUR");
    checkExtract(12.5, "12,50 €");
    checkExtract(-12.5, "-12,50 €");
    checkExtract(13.0, "1e3"); // les lettres sont retirées, l'exposant n'est pas lu
  }

  // Signe en fin et notation comptable acceptés comme négatifs (décision du 2026-11-21).
  public void testExtractAmountWithSignAfterOrParentheses() throws Exception {
    checkExtract(0.0, "-");          // CsvReader.getTextType classe "-" comme nombre : cellule vide
    checkExtract(-12.5, "12,50-");
    checkExtract(-12.5, "12.50 -");
    checkExtract(-12.5, "12,50- €");
    checkExtract(-1234.5, "1 234,50-");
    checkExtract(12.5, "12,50+");    // le "+" final n'est plus compté comme une décimale
    checkExtract(-12.5, "(12,50)");
    checkExtract(-1234.5, "(1 234,50)");
    checkExtract(-12.5, "( 12,50 € )");
    checkExtract(-12.5, "(-12,50)"); // un seul signe moins, quelle que soit la façon de l'écrire
    checkExtract(-12.5, "-(12,50)");
    checkExtract(12.5, "(12,50");
    checkExtract(12.5, "12,50 (EUR)");    // parenthèses autour de texte : pas la notation comptable
    checkExtract(12.5, "(EUR) 12,50");
    checkExtract(1234.56, "1 234,56 (débit)");
    checkExtract(-1234.56, "( 1 234,56 )");    // parenthèse seule : ignorée
    checkExtractFails("12-34");
    checkExtractFails("1-2-");
  }

  public void testExtractAmountOfNull() throws Exception {
    try {
      Amounts.extractAmount(null);
      fail();
    }
    catch (NullPointerException e) {
      // les appelants testent null avant (RealAccount)
    }
  }

  private void checkExtract(double expected, String input) {
    assertEquals(expected, Amounts.extractAmount(input));
  }

  private void checkExtractFails(String input) {
    try {
      fail(input + " -> " + Amounts.extractAmount(input));
    }
    catch (NumberFormatException e) {
      // attendu
    }
  }

  public void testSigns() throws Exception {
    assertTrue(Amounts.sameSignOrZero(1, 2));
    assertTrue(Amounts.sameSignOrZero(-1, -2));
    assertFalse(Amounts.sameSignOrZero(-1, 1));
    assertTrue(Amounts.sameSignOrZero(0, 1));      // zéro est du signe de tout le monde
    assertTrue(Amounts.sameSignOrZero(1e-7, -5));  // y compris presque zéro
    assertTrue(Amounts.strictlySameSign(1, 2));
    assertTrue(Amounts.strictlySameSign(-1, -2));
    assertFalse(Amounts.strictlySameSign(-1, 1));
    assertFalse(Amounts.strictlySameSign(0, 1));   // zéro n'est du signe de personne
    assertTrue(Amounts.strictlySameSign(1e-7, 5)); // mais presque zéro compte selon son signe
  }

  public void testZeroAndNull() throws Exception {
    assertTrue(Amounts.isNearZero(0));
    assertTrue(Amounts.isNearZero(-9e-7));
    assertFalse(Amounts.isNearZero(1e-6));
    assertTrue(Amounts.isNullOrZero(null));
    assertTrue(Amounts.isNullOrZero(1e-7));
    assertFalse(Amounts.isNullOrZero(0.01));
    assertTrue(Amounts.isNotZero(0.01));
    assertFalse(Amounts.isNotZero(null));
    assertTrue(Amounts.isUnset(null));
    assertFalse(Amounts.isUnset(0.0));
    assertEquals(0.0, Amounts.zeroIfNull(null));
    assertEquals(2.5, Amounts.zeroIfNull(2.5));
    assertEquals(0.0, Amounts.normalize(1e-7));
    assertEquals(-0.5, Amounts.normalize(-0.5));
  }

  public void testAddAndDiff() throws Exception {
    assertNull(Amounts.add(null, null));
    assertEquals(2.0, Amounts.add(null, 2.0));
    assertEquals(2.0, Amounts.add(2.0, null));
    assertEquals(5.0, Amounts.add(2.0, 3.0));
    assertEquals(0.0, Amounts.diff(null, null));
    assertEquals(-2.0, Amounts.diff(null, 2.0));
    assertEquals(2.0, Amounts.diff(2.0, null));
    assertEquals(-1.0, Amounts.diff(2.0, 3.0));
  }

  public void testEqual() throws Exception {
    assertTrue(Amounts.equal(1.0, 1.00001));
    assertFalse(Amounts.equal(1.0, 1.001));
    try {
      Amounts.equal(null, 1.0);
      fail();
    }
    catch (NullPointerException e) {
      // aucun appelant ne passe null
    }
  }

  public void testMax() throws Exception {
    assertEquals(10.0, Amounts.max(null, 10.0, false));
    assertEquals(5.0, Amounts.max(5.0, null, false));
    assertEquals(10.0, Amounts.max(5.0, 10.0, true));
    assertEquals(-5.0, Amounts.max(-5.0, -10.0, true));
    assertEquals(10.0, Amounts.max(5.0, 10.0, false));   // dépense prévue positive : le plus grand
    assertEquals(-20.0, Amounts.max(-10.0, -20.0, false)); // dépense prévue négative : le plus grand en valeur absolue
    assertEquals(-10.0, Amounts.max(-10.0, 0.0, false));
    try {
      Amounts.max(null, null, true);
      fail();
    }
    catch (NullPointerException e) {
      // le résultat est un double
    }
  }

  public void testUpperOrderBelowOne() throws Exception {
    assertEquals(10.0, Amounts.upperOrder(0.5));
    assertEquals(100.0, Amounts.upperOrder(10));
    assertEquals(10.0, Amounts.upperOrder(-50)); // log10 d'un négatif : NaN, converti en 0
  }

  public void testSplitAndAdjustEdgeCases() throws Exception {
    TestUtils.assertEquals(Amounts.split(10.5, 2), 5.0, 5.5);
    try {
      Amounts.split(10.0, -1);
      fail();
    }
    catch (InvalidParameter e) {
      // attendu
    }
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{0.0, 0.0}, 10.0), 5.0, 5.0);
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{}, 10.0));
    // Pas d'arrondi au centime : le dernier élément porte l'erreur de calcul
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{33.33, 33.33, 33.34}, 10.0), 3.333, 3.333, 3.3339999999999996);
  }

  public void testUpperOrder() throws Exception {
    assertEquals(0.0, Amounts.upperOrder(0));
    assertEquals(10.0, Amounts.upperOrder(9));
    assertEquals(100.0, Amounts.upperOrder(80));
    assertEquals(1000.0, Amounts.upperOrder(999));
  }

  public void testSplit() throws Exception {
    TestUtils.assertEquals(Amounts.split(500.00, 3), 166.00, 166.00, 168.00);
    TestUtils.assertEquals(Amounts.split(-160.00, 3), -54.00, -54.00, -52.00);
    TestUtils.assertEquals(Amounts.split(-160.00, 0));
    TestUtils.assertEquals(Amounts.split(-160.00, 2), -80.00, -80.00);
    TestUtils.assertEquals(Amounts.split(0.00, 2), 0, 0);
    TestUtils.assertEquals(Amounts.split(0.00, 0));
  }

  public void testReduceTotal() throws Exception {
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{500.00, 250.00, 50.00}, 400.00), 250.00, 125.00, 25.00);
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{500.00, 250.00, 50.00}, 500.00), 312.50, 156.25, 31.25);
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{500.00, 250.00, 0.00}, 1500.00), 1000.00, 500.00, 0.00);
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{-50.00, 50.00}, 200.00), 50.00, 150.00);
    TestUtils.assertEquals(Amounts.adjustTotal(new Double[]{-30.00, 80.00}, 200.00), -120.00, 320.00);
  }
}
