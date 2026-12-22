package com.budgetview.io.importer.ofx;

import com.budgetview.desktop.importer.utils.InvalidFileFormat;
import com.budgetview.io.importer.utils.TypedInputStream;
import com.budgetview.model.AccountCardType;
import com.budgetview.model.ImportedTransaction;
import com.budgetview.model.RealAccount;
import junit.framework.TestCase;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.ui.model.GlobRepositoryBuilder;
import org.globsframework.core.utils.exceptions.TruncatedFile;

import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Lecture d'un relevé OFX jusqu'aux ImportedTransaction et RealAccount (docs/tests-unitaires.md, lot F1).
 * Les fichiers sont écrits comme ceux des banques françaises : OFX 1.02 en SGML, feuilles sans balise fermante.
 */
public class OfxImporterTest extends TestCase {

  private GlobRepository repository;

  protected void setUp() throws Exception {
    super.setUp();
    repository = GlobRepositoryBuilder.createEmpty();
  }

  public void testStatementWithTransactionsAndBalance() throws Exception {
    GlobList transactions = load(ofx(bank("00012345678",
                                          trn("DEBIT", "20240110", "-20.50", "F1", "CB CARREFOUR", "PAIEMENT CB 0901") +
                                          trn("CREDIT", "20240112", "1500.00", "F2", "VIR SALAIRE", null),
                                          "1234.56", "20240131")));
    assertEquals(2, transactions.size());
    Glob first = transactions.get(0);
    assertEquals(-20.5, first.get(ImportedTransaction.AMOUNT));
    assertEquals("20240110", first.get(ImportedTransaction.BANK_DATE));
    assertEquals("CB CARREFOUR", first.get(ImportedTransaction.OFX_NAME));
    assertEquals("PAIEMENT CB 0901", first.get(ImportedTransaction.OFX_MEMO));
    assertEquals("DEBIT", first.get(ImportedTransaction.BANK_TRANSACTION_TYPE));
    assertFalse(first.isTrue(ImportedTransaction.IS_CARD));
    Glob second = transactions.get(1);
    assertEquals(1500.0, second.get(ImportedTransaction.AMOUNT));
    assertNull(second.get(ImportedTransaction.OFX_MEMO)); // pas de fuite du libellé précédent

    Glob account = singleAccount();
    assertEquals("00012345678", account.get(RealAccount.NUMBER));
    assertEquals(AccountCardType.NOT_A_CARD.getId(), account.get(RealAccount.CARD_TYPE));
    assertEquals("1234.56", account.get(RealAccount.POSITION)); // gardé en texte, lu par Amounts.extractAmount ensuite
    assertEquals("20240131", DateTimeFormatter.BASIC_ISO_DATE.format(account.get(RealAccount.POSITION_DATE)));
    assertEquals(second.get(ImportedTransaction.ID), account.get(RealAccount.TRANSACTION_ID));
    for (Glob transaction : transactions) {
      assertEquals(account.get(RealAccount.ID), transaction.get(ImportedTransaction.ACCOUNT));
    }
  }

  public void testDatesWithTimeAndTimeZone() throws Exception {
    GlobList transactions = load(ofx(bank("1", trn("DEBIT", "20240110120000[+1:CET]", "-1", "F1", "A", null),
                                          "10", "20240131235959.000[+1:CET]")));
    assertEquals("20240110", transactions.get(0).get(ImportedTransaction.BANK_DATE));
    assertEquals("20240131", DateTimeFormatter.BASIC_ISO_DATE.format(singleAccount().get(RealAccount.POSITION_DATE)));
  }

  // Limite : la norme OFX écrit une date sur 8, 14 ou 18 chiffres (plus le fuseau). Une date de solde sans les secondes
  // n'est pas coupée à 8 chiffres et fait refuser tout le fichier.
  public void testBalanceDateWithHoursAndMinutesOnlyIsRefused() throws Exception {
    try {
      load(ofx(bank("1", trn("DEBIT", "20240110", "-1", "F1", "A", null), "10", "202401311200")));
      fail();
    }
    catch (InvalidFileFormat e) {
      assertTrue(e.getDetails(), e.getDetails().startsWith("Invalid date: 202401311200"));
    }
  }

  public void testBalanceWithoutDateIsIgnored() throws Exception {
    load(ofx(bank("1", trn("DEBIT", "20240110", "-1", "F1", "A", null), "10", null)));
    assertNull(singleAccount().get(RealAccount.POSITION));
  }

  public void testDotMemoIsIgnored() throws Exception {
    GlobList transactions = load(ofx(bank("1", trn("DEBIT", "20240110", "-1", "F1", "A", "."), "10", "20240131")));
    assertNull(transactions.get(0).get(ImportedTransaction.OFX_MEMO));
  }

  public void testAmounts() throws Exception {
    GlobList transactions = load(ofx(bank("1",
                                          trn("DEBIT", "20240110", "-12,50", "F1", "A", null) +
                                          trn("DEBIT", "20240111", "12.50-", "F2", "B", null) +
                                          trn("DEBIT", "20240112", "+3", "F3", "C", null),
                                          "10", "20240131")));
    assertEquals(-12.5, transactions.get(0).get(ImportedTransaction.AMOUNT));
    assertEquals(-12.5, transactions.get(1).get(ImportedTransaction.AMOUNT));
    assertEquals(3.0, transactions.get(2).get(ImportedTransaction.AMOUNT));
  }

  public void testTransactionWithoutAmount() throws Exception {
    GlobList transactions = load(ofx(bank("1", "<STMTTRN>\n<TRNTYPE>DEBIT\n<DTPOSTED>20240110\n<FITID>F1\n<NAME>A\n</STMTTRN>\n",
                                          "10", "20240131")));
    assertEquals(0.0, transactions.get(0).get(ImportedTransaction.AMOUNT));
  }

  public void testCreditCardStatement() throws Exception {
    GlobList transactions = load(ofx(card("4970XXXXXXXX1234", trn("DEBIT", "20240110", "-20", "F1", "CB FNAC", null))));
    assertTrue(transactions.get(0).isTrue(ImportedTransaction.IS_CARD));
    assertEquals(AccountCardType.UNDEFINED.getId(), singleAccount().get(RealAccount.CARD_TYPE));
  }

  public void testSeveralAccountsInOneFile() throws Exception {
    GlobList transactions = load(ofx(bank("111", trn("DEBIT", "20240110", "-1", "F1", "A", null), "10", "20240131") +
                                     bank("222", trn("DEBIT", "20240111", "-2", "F2", "B", null), "20", "20240131")));
    List<Glob> accounts = repository.getAll(RealAccount.TYPE).stream().sorted(Comparator.comparing(g -> g.get(RealAccount.NUMBER))).toList();
    assertEquals(2, accounts.size());
    assertEquals(accounts.get(0).get(RealAccount.ID), transactions.get(0).get(ImportedTransaction.ACCOUNT));
    assertEquals(accounts.get(1).get(RealAccount.ID), transactions.get(1).get(ImportedTransaction.ACCOUNT));
    assertEquals("10", accounts.get(0).get(RealAccount.POSITION));
    assertEquals("20", accounts.get(1).get(RealAccount.POSITION));
  }

  public void testSplitTransactionsWithParentBeforeOrAfter() throws Exception {
    GlobList transactions = load(ofx(bank("1",
                                          trn("DEBIT", "20240110", "-100", "P1", "PARENT 1", null) +
                                          "<STMTTRN>\n<TRNTYPE>DEBIT\n<DTPOSTED>20240110\n<TRNAMT>-40\n<FITID>C1\n<PARENT>P1\n<NAME>PART 1\n</STMTTRN>\n" +
                                          "<STMTTRN>\n<TRNTYPE>DEBIT\n<DTPOSTED>20240111\n<TRNAMT>-30\n<FITID>C2\n<PARENT>P2\n<NAME>PART 2\n</STMTTRN>\n" +
                                          trn("DEBIT", "20240111", "-90", "P2", "PARENT 2", null),
                                          "10", "20240131")));
    Glob parent1 = transactions.get(0);
    Glob part1 = transactions.get(1);
    Glob part2 = transactions.get(2);
    Glob parent2 = transactions.get(3);
    assertTrue(parent1.isTrue(ImportedTransaction.SPLIT));
    assertEquals(parent1.get(ImportedTransaction.ID), part1.get(ImportedTransaction.SPLIT_SOURCE));
    assertTrue(parent2.isTrue(ImportedTransaction.SPLIT));
    assertEquals(parent2.get(ImportedTransaction.ID), part2.get(ImportedTransaction.SPLIT_SOURCE));
  }

  public void testWindows1252Labels() throws Exception {
    GlobList transactions = load(ofx(bank("1", trn("DEBIT", "20240110", "-3", "F1", "CB CAFÉ DE LA GARE", "ÉCHÉANCE"),
                                          "10", "20240131")),
                                 Charset.forName("windows-1252"));
    assertEquals("CB CAFÉ DE LA GARE", transactions.get(0).get(ImportedTransaction.OFX_NAME));
    assertEquals("ÉCHÉANCE", transactions.get(0).get(ImportedTransaction.OFX_MEMO));
  }

  public void testUtf8LabelsDespiteHeader() throws Exception {
    GlobList transactions = load(ofx(bank("1", trn("DEBIT", "20240110", "-3", "F1", "CB CAFÉ", null), "10", "20240131")),
                                 StandardCharsets.UTF_8);
    assertEquals("CB CAFÉ", transactions.get(0).get(ImportedTransaction.OFX_NAME));
  }

  public void testTruncatedFile() throws Exception {
    String text = ofx(bank("1", trn("DEBIT", "20240110", "-1", "F1", "A", null), "10", "20240131"));
    try {
      load(text.substring(0, text.indexOf("</OFX>")));
      fail();
    }
    catch (TruncatedFile e) {
      // attendu
    }
  }

  public void testFileWithoutOfxTag() throws Exception {
    try {
      load("OFXHEADER:100\nDATA:OFXSGML\n");
      fail();
    }
    catch (InvalidFileFormat e) {
      assertEquals("Tag <OFX> not found", e.getDetails());
    }
  }

  public void testTagBeforeOfx() throws Exception {
    try {
      load("OFXHEADER:100\n<BANKMSGSRSV1>\n<OFX>\n</OFX>\n");
      fail();
    }
    catch (InvalidFileFormat e) {
      assertEquals("Found tag <BANKMSGSRSV1> before <OFX>", e.getDetails());
    }
  }

  // Date d'opération de moins de 8 caractères (hors norme) : fichier refusé, et non plus plantage de l'import.
  public void testShortBankDateIsRefused() throws Exception {
    try {
      load(ofx(bank("1", trn("DEBIT", "202401", "-1", "F1", "A", null), "10", "20240131")));
      fail();
    }
    catch (InvalidFileFormat e) {
      assertEquals("Invalid date: 202401", e.getDetails());
    }
  }

  private Glob singleAccount() {
    List<Glob> accounts = repository.getAll(RealAccount.TYPE);
    assertEquals(1, accounts.size());
    return accounts.getFirst();
  }

  private GlobList load(String text) throws Exception {
    return load(text, Charset.forName("windows-1252"));
  }

  private GlobList load(String text, Charset charset) throws Exception {
    TypedInputStream stream = new TypedInputStream(new ByteArrayInputStream(text.getBytes(charset)), "releve.ofx");
    return new OfxImporter().loadTransactions(stream, repository, repository, null);
  }

  private static String ofx(String messages) {
    return "OFXHEADER:100\nDATA:OFXSGML\nVERSION:102\nSECURITY:NONE\nENCODING:USASCII\nCHARSET:1252\n" +
           "COMPRESSION:NONE\nOLDFILEUID:NONE\nNEWFILEUID:NONE\n" +
           "<OFX>\n<SIGNONMSGSRSV1>\n<SONRS>\n<STATUS>\n<CODE>0\n<SEVERITY>INFO\n</STATUS>\n<DTSERVER>20240201\n" +
           "<LANGUAGE>FRA\n</SONRS>\n</SIGNONMSGSRSV1>\n" + messages + "</OFX>\n";
  }

  private static String bank(String accountNumber, String transactions, String balance, String balanceDate) {
    return "<BANKMSGSRSV1>\n<STMTTRNRS>\n<TRNUID>1\n<STATUS>\n<CODE>0\n<SEVERITY>INFO\n</STATUS>\n<STMTRS>\n<CURDEF>EUR\n" +
           "<BANKACCTFROM>\n<BANKID>30004\n<BRANCHID>00001\n<ACCTID>" + accountNumber + "\n<ACCTTYPE>CHECKING\n</BANKACCTFROM>\n" +
           "<BANKTRANLIST>\n<DTSTART>20240101\n<DTEND>20240131\n" + transactions + "</BANKTRANLIST>\n" +
           "<LEDGERBAL>\n<BALAMT>" + balance + "\n" + (balanceDate != null ? "<DTASOF>" + balanceDate + "\n" : "") +
           "</LEDGERBAL>\n</STMTRS>\n</STMTTRNRS>\n</BANKMSGSRSV1>\n";
  }

  private static String card(String cardNumber, String transactions) {
    return "<CREDITCARDMSGSRSV1>\n<CCSTMTTRNRS>\n<TRNUID>1\n<STATUS>\n<CODE>0\n<SEVERITY>INFO\n</STATUS>\n<CCSTMTRS>\n" +
           "<CURDEF>EUR\n<CCACCTFROM>\n<ACCTID>" + cardNumber + "\n</CCACCTFROM>\n" +
           "<BANKTRANLIST>\n<DTSTART>20240101\n<DTEND>20240131\n" + transactions + "</BANKTRANLIST>\n" +
           "</CCSTMTRS>\n</CCSTMTTRNRS>\n</CREDITCARDMSGSRSV1>\n";
  }

  private static String trn(String type, String date, String amount, String fitId, String name, String memo) {
    return "<STMTTRN>\n<TRNTYPE>" + type + "\n<DTPOSTED>" + date + "\n<TRNAMT>" + amount + "\n<FITID>" + fitId + "\n" +
           (name != null ? "<NAME>" + name + "\n" : "") + (memo != null ? "<MEMO>" + memo + "\n" : "") + "</STMTTRN>\n";
  }
}
