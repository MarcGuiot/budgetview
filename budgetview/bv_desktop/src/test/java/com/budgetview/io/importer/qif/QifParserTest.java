package com.budgetview.io.importer.qif;

import com.budgetview.io.importer.utils.TypedInputStream;
import com.budgetview.model.ImportType;
import com.budgetview.model.ImportedSeries;
import com.budgetview.model.ImportedTransaction;
import com.budgetview.model.RealAccount;
import junit.framework.TestCase;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.ui.model.GlobRepositoryBuilder;
import org.globsframework.core.model.KeyBuilder;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Lecture d'un fichier QIF jusqu'aux ImportedTransaction (docs/tests-unitaires.md, lot B).
 * Chaque lecture tourne dans un thread démon avec un délai : un fichier mal formé ne doit jamais bloquer la suite.
 */
public class QifParserTest extends TestCase {

  private static final int TIMEOUT_SECONDS = 5;

  private GlobRepository repository;

  protected void setUp() throws Exception {
    super.setUp();
    repository = GlobRepositoryBuilder.createEmpty();
  }

  public void testTransactionWithAllFields() throws Exception {
    GlobList transactions = read("!Type:Bank\n" +
                                 "D20/04/2006\n" +
                                 "T-17.65\n" +
                                 "PCARTE 06348905\n" +
                                 "MSTATION BP PARIS\n" +
                                 "N CB \n" +
                                 "LTransport:Carburant\n" +
                                 "^\n");
    assertEquals(1, transactions.size());
    Glob transaction = transactions.get(0);
    assertEquals("20/04/2006", transaction.get(ImportedTransaction.BANK_DATE));
    assertNull(transaction.get(ImportedTransaction.DATE));
    assertEquals(-17.65, transaction.get(ImportedTransaction.AMOUNT));
    assertEquals("CARTE 06348905", transaction.get(ImportedTransaction.QIF_P));
    assertEquals("STATION BP PARIS", transaction.get(ImportedTransaction.QIF_M));
    assertEquals("CB", transaction.get(ImportedTransaction.BANK_TRANSACTION_TYPE));
    assertEquals((Integer)ImportType.QIF.getId(), transaction.get(ImportedTransaction.IMPORT_TYPE));
    assertFalse(transaction.isTrue(ImportedTransaction.SPLIT));
    assertEquals(singleAccount().get(RealAccount.ID), transaction.get(ImportedTransaction.ACCOUNT));
    assertEquals("Transport:Carburant", seriesName(transaction));
  }

  public void testSeveralTransactionsShareOneAccountAndDoNotLeakValues() throws Exception {
    GlobList transactions = read("!Type:Bank\n" +
                                 "D01/02/2024\n" +
                                 "T-10.00\n" +
                                 "PBOULANGERIE\n" +
                                 "MPAIEMENT CB\n" +
                                 "NCB\n" +
                                 "LAlimentation\n" +
                                 "^\n" +
                                 "D02/02/2024\n" +
                                 "T1500.00\n" +
                                 "PVIR SALAIRE\n" +
                                 "^\n" +
                                 "D03/02/2024\n" +
                                 "T-5.00\n" +
                                 "PBOULANGERIE\n" +
                                 "LAlimentation\n" +
                                 "^\n");
    assertEquals(3, transactions.size());
    Integer accountId = singleAccount().get(RealAccount.ID);
    for (Glob transaction : transactions) {
      assertEquals(accountId, transaction.get(ImportedTransaction.ACCOUNT));
    }
    Glob salary = transactions.get(1);
    assertEquals("VIR SALAIRE", salary.get(ImportedTransaction.QIF_P));
    assertNull(salary.get(ImportedTransaction.QIF_M));
    assertNull(salary.get(ImportedTransaction.BANK_TRANSACTION_TYPE));
    assertNull(salary.get(ImportedTransaction.SERIES));
    // Même enveloppe importée une seule fois
    assertEquals(1, repository.getAll(ImportedSeries.TYPE).size());
    assertEquals(transactions.get(0).get(ImportedTransaction.SERIES), transactions.get(2).get(ImportedTransaction.SERIES));
  }

  // Voulu par l'auteur : une catégorie de virement [Compte] (Money y range le solde initial, L[nom du compte]) devient
  // une enveloppe importée comme les autres. L'écran des catégories importées la propose ; l'utilisateur en fait une
  // enveloppe ou la laisse non créée, l'opération restant alors à catégoriser (MoneyExportTest.testDefaultQifFile,
  // SignpostSequenceTest.testImportMoneyWithAllCategorised et testImportMoneyWithOneUncategorized). Gardé au lot B.
  public void testTransferCategoryBecomesImportedSeries() throws Exception {
    GlobList transactions = read("D04/08/2008\nT1000\nPSolde initial\nL[Test]\n^\n" +
                                 "D05/08/2008\nT-100\nL[Livret A]\n^\n");
    assertEquals("[Test]", seriesName(transactions.get(0)));
    assertEquals("[Livret A]", seriesName(transactions.get(1)));
  }

  public void testDateSeparatorsAreNormalized() throws Exception {
    GlobList transactions = read("D 4/ 5'2006 \nT-1\n^\n" +
                                 "D2006-05-04\nT-1\n^\n");
    assertEquals("4/5/2006", transactions.get(0).get(ImportedTransaction.BANK_DATE));
    assertEquals("2006/05/04", transactions.get(1).get(ImportedTransaction.BANK_DATE));
  }

  public void testAmounts() throws Exception {
    GlobList transactions = read("D01/02/2024\nT-1,234.56\n^\n" +
                                 "D01/02/2024\nT12,50\n^\n" +
                                 "D01/02/2024\nT12,50-\n^\n");
    assertEquals(-1234.56, transactions.get(0).get(ImportedTransaction.AMOUNT));
    assertEquals(12.5, transactions.get(1).get(ImportedTransaction.AMOUNT));
    assertEquals(-12.5, transactions.get(2).get(ImportedTransaction.AMOUNT)); // signe en fin, depuis le lot C
  }

  public void testHeadersUnknownTagsAndBlankLinesAreIgnored() throws Exception {
    GlobList transactions = read("!Account\n" +
                                 "NCompte courant\n" +
                                 "^\n" +
                                 "!Type:Bank\n" +
                                 "\n" +
                                 "D20/04/2006\n" +
                                 "ZTransfert\n" +
                                 "C*\n" +
                                 "T-17.65\n" +
                                 "^\n" +
                                 "\n" +
                                 "^\n");
    assertEquals(1, transactions.size());
    assertEquals(-17.65, transactions.get(0).get(ImportedTransaction.AMOUNT));
  }

  public void testCrLfLineEndings() throws Exception {
    GlobList transactions = read("!Type:Bank\r\nD20/04/2006\r\nT-17.65\r\nPA\r\n^\r\n\r\nD21/04/2006\r\nT-1\r\n^\r\n");
    assertEquals(2, transactions.size());
    assertEquals("A", transactions.get(0).get(ImportedTransaction.QIF_P));
    assertEquals("21/04/2006", transactions.get(1).get(ImportedTransaction.BANK_DATE));
  }

  // Comme QifImportTest.testPartialInvalidFormat : une opération sans montant ou sans date est ignorée sans message.
  public void testTransactionWithoutAmountOrDateIsIgnored() throws Exception {
    GlobList transactions = read("D20/04/2006\n^\n" +
                                 "T-17.65\n^\n" +
                                 "D21/04/2006\nT-3\n^\n");
    assertEquals(1, transactions.size());
    assertEquals("21/04/2006", transactions.get(0).get(ImportedTransaction.BANK_DATE));
  }

  public void testEmptyFile() throws Exception {
    assertEquals(0, read("").size());
    assertEquals(0, read("!Type:Bank\n").size());
    assertEquals(0, repository.getAll(RealAccount.TYPE).size());
  }

  public void testSplitTransaction() throws Exception {
    GlobList transactions = read("!Type:Bank\n" +
                                 "D02/01/2008\n" +
                                 "T-100.00\n" +
                                 "PSPLIT\n" +
                                 "MCourses\n" +
                                 "LAlimentation:Epicerie\n" +
                                 "SAlimentation:Epicerie\n" +
                                 "ECourses quelconques\n" +
                                 "$-30.00\n" +
                                 "SLoisirs:Journaux\n" +
                                 "EMotomag\n" +
                                 "$-20.00\n" +
                                 "^\n" +
                                 "D03/01/2008\n" +
                                 "T-5.00\n" +
                                 "PPAIN\n" +
                                 "^\n");
    assertEquals(4, transactions.size());
    Glob parent = current(transactions.get(0));
    assertTrue(parent.isTrue(ImportedTransaction.SPLIT));
    assertEquals(-50.0, parent.get(ImportedTransaction.AMOUNT)); // diminué de chaque ventilation
    assertEquals("Alimentation:Epicerie", seriesName(parent));

    Glob first = transactions.get(1);
    assertEquals(parent.get(ImportedTransaction.ID), first.get(ImportedTransaction.SPLIT_SOURCE));
    assertEquals(-30.0, first.get(ImportedTransaction.AMOUNT));
    assertEquals("Courses quelconques", first.get(ImportedTransaction.NOTE));
    assertEquals("02/01/2008", first.get(ImportedTransaction.BANK_DATE));
    assertEquals("Alimentation:Epicerie", seriesName(first));
    assertEquals("SPLIT", first.get(ImportedTransaction.QIF_P)); // libellés de l'opération mère repris
    assertEquals("Courses", first.get(ImportedTransaction.QIF_M));
    assertEquals(parent.get(ImportedTransaction.ACCOUNT), first.get(ImportedTransaction.ACCOUNT));

    Glob second = transactions.get(2);
    assertEquals(parent.get(ImportedTransaction.ID), second.get(ImportedTransaction.SPLIT_SOURCE));
    assertEquals(-20.0, second.get(ImportedTransaction.AMOUNT));
    assertEquals("Motomag", second.get(ImportedTransaction.NOTE));
    assertEquals("Loisirs:Journaux", seriesName(second));

    Glob next = transactions.get(3);
    assertEquals("03/01/2008", next.get(ImportedTransaction.BANK_DATE));
    assertEquals(-5.0, next.get(ImportedTransaction.AMOUNT));
    assertNull(next.get(ImportedTransaction.SPLIT_SOURCE));
    assertNull(next.get(ImportedTransaction.SERIES));
  }

  public void testSplitsCoveringTheWholeAmountLeaveZeroOnParent() throws Exception {
    GlobList transactions = read("D02/01/2008\nT-50.00\nPSPLIT\n" +
                                 "SA\n$-30.00\n" +
                                 "SB\n$-20.00\n" +
                                 "^\n");
    assertEquals(3, transactions.size());
    assertEquals(0.0, current(transactions.get(0)).get(ImportedTransaction.AMOUNT));
  }

  // Ventilation tronquée (ligne S puis fin de fichier) : la lecture s'arrête, l'opération mère est gardée.
  // Elle bouclait sans fin avant le lot B.
  public void testTruncatedSplitEndsTheFile() throws Exception {
    GlobList transactions = read("D02/01/2008\nT-50.00\nSA\n");
    assertEquals(1, transactions.size());
    assertEquals(-50.0, current(transactions.get(0)).get(ImportedTransaction.AMOUNT));

    transactions = read("D02/01/2008\nT-50.00\nSA\n$-20\nSB\nEnote\n");
    assertEquals(2, transactions.size());
    assertEquals(-30.0, current(transactions.get(0)).get(ImportedTransaction.AMOUNT));
    assertTrue(current(transactions.get(0)).isTrue(ImportedTransaction.SPLIT));
  }

  // Part sans montant : ignorée, la part suivante garde sa catégorie et son mémo (décision de Matthieu). Avant le
  // lot B, elle se fondait dans la suivante, qui prenait sa catégorie et son mémo.
  public void testSplitPartWithoutAmountIsIgnored() throws Exception {
    GlobList transactions = read("D02/01/2008\nT-100\n" +
                                 "SA\nEsans montant\n" +
                                 "SB\n$-20\n" +
                                 "SC\nEnote C\n" +
                                 "S\nEsans catégorie\n$-30\n" +
                                 "^\n");
    assertEquals(3, transactions.size());
    Glob b = transactions.get(1);
    assertEquals("B", seriesName(b));
    assertNull(b.get(ImportedTransaction.NOTE));
    assertEquals(-20.0, b.get(ImportedTransaction.AMOUNT));
    Glob last = transactions.get(2);
    assertNull(seriesName(last));
    assertEquals("sans catégorie", last.get(ImportedTransaction.NOTE));
    assertEquals(-50.0, current(transactions.get(0)).get(ImportedTransaction.AMOUNT));
  }

  // Ventilation sans aucune part (tronquée, ou parts sans montant) : l'opération n'est pas marquée ventilée
  // (décision de Matthieu). Elle l'était avant le lot B, sans aucune part.
  public void testSplitWithoutAnyPartIsNotMarkedAsSplit() throws Exception {
    String[] files = {"D02/01/2008\nT-50.00\nSA\n",
                      "D02/01/2008\nT-50.00\nSA\n^\n",
                      "D02/01/2008\nT-50.00\nSA\nEnote\nSB\n^\n"};
    for (String file : files) {
      setUp();
      GlobList transactions = read(file);
      assertEquals(file, 1, transactions.size());
      Glob transaction = current(transactions.get(0));
      assertFalse(file, transaction.isTrue(ImportedTransaction.SPLIT));
      assertEquals(file, -50.0, transaction.get(ImportedTransaction.AMOUNT));
      assertEquals(file, singleAccount().get(RealAccount.ID), transaction.get(ImportedTransaction.ACCOUNT));
    }
  }

  // Ligne % (pourcentage de la ventilation, champ QIF standard) ou ligne vide après $ : ignorée. Elles faisaient
  // abandonner le reste du fichier sans message avant le lot B (2 opérations lues sur 4).
  public void testPercentLineAfterSplitAmountIsIgnored() throws Exception {
    checkFourTransactions(read("D02/01/2008\nT-100.00\nPSPLIT\n" +
                               "SA\n$-30.00\n%30%\n" +
                               "SB\n$-70.00\n%70%\n" +
                               "^\n" +
                               "D03/01/2008\nT-5.00\nPPAIN\n^\n"));
  }

  public void testBlankLinesAfterSplitAmountAreIgnored() throws Exception {
    checkFourTransactions(read("D02/01/2008\nT-100.00\nPSPLIT\n" +
                               "SA\n$-30.00\n\n" +
                               "SB\n$-70.00\n\n" +
                               "^\n" +
                               "D03/01/2008\nT-5.00\nPPAIN\n^\n"));
    setUp();
    checkFourTransactions(read("D02/01/2008\r\nT-100.00\r\nPSPLIT\r\n" +
                               "SA\r\n$-30.00\r\n\r\n" +
                               "SB\r\n$-70.00\r\n\r\n" +
                               "^\r\n" +
                               "D03/01/2008\r\nT-5.00\r\nPPAIN\r\n^\r\n"));
  }

  private void checkFourTransactions(GlobList transactions) {
    assertEquals(4, transactions.size());
    assertEquals(0.0, current(transactions.get(0)).get(ImportedTransaction.AMOUNT));
    assertEquals("B", seriesName(transactions.get(2)));
    assertEquals(-70.0, transactions.get(2).get(ImportedTransaction.AMOUNT));
    assertEquals("PAIN", transactions.get(3).get(ImportedTransaction.QIF_P));
    assertEquals("03/01/2008", transactions.get(3).get(ImportedTransaction.BANK_DATE));
  }

  // Ligne inattendue après le montant d'une ventilation : lue au mieux, décision de Matthieu. Le reste du fichier
  // était abandonné sans message avant le lot B. Un mémo E est rattaché à la ventilation qu'il suit (sauf si elle
  // en a déjà un), une ligne D ou T vaut un ^ oublié, toute autre ligne est ignorée.
  public void testMemoAfterSplitAmountIsAttachedToThatSplit() throws Exception {
    GlobList transactions = read("D02/01/2008\nT-100\n" +
                                 "SA\n$-30\nEBaguette\n" +
                                 "SB\nEJournal\n$-70\nEIgnoré\n" +
                                 "^\nD03/01/2008\nT-5\nPPAIN\n^\n");
    assertEquals(4, transactions.size());
    assertEquals("Baguette", current(transactions.get(1)).get(ImportedTransaction.NOTE));
    assertEquals("Journal", current(transactions.get(2)).get(ImportedTransaction.NOTE));
    assertEquals("PAIN", transactions.get(3).get(ImportedTransaction.QIF_P));
  }

  public void testDateOrAmountAfterSplitAmountStartsNextTransaction() throws Exception {
    GlobList transactions = read("D02/01/2008\nT-100\nPSPLIT\nSA\n$-30\n" +
                                 "D03/01/2008\nT-5\nPPAIN\n^\n");
    assertEquals(3, transactions.size());
    Glob next = transactions.get(2);
    assertEquals("03/01/2008", next.get(ImportedTransaction.BANK_DATE));
    assertEquals(-5.0, next.get(ImportedTransaction.AMOUNT));
    assertNull(next.get(ImportedTransaction.SPLIT_SOURCE));
    assertNull(next.get(ImportedTransaction.SERIES));

    setUp();
    transactions = read("D02/01/2008\nT-100\nSA\n$-30\nT-5\nD03/01/2008\nPPAIN\n^\n");
    assertEquals(3, transactions.size());
    assertEquals(-5.0, transactions.get(2).get(ImportedTransaction.AMOUNT));
    assertEquals("03/01/2008", transactions.get(2).get(ImportedTransaction.BANK_DATE));
  }

  public void testOtherLineAfterSplitAmountIsIgnored() throws Exception {
    GlobList transactions = read("D02/01/2008\nT-100\nSA\n$-30\nXinconnu\nSB\n$-70\n^\nD03/01/2008\nT-5\n^\n");
    assertEquals(4, transactions.size());
  }

  // Dernière opération sans ^ final : lue comme les autres. Elle était créée sans libellé, sans compte
  // ni type d'import avant le lot B.
  public void testLastTransactionWithoutEndMarker() throws Exception {
    GlobList transactions = read("D19/04/2006\nT-3\n^\n" +
                                 "D20/04/2006\nT-17.65\nPCARTE\nMSTATION BP\nNCB\nLTransport");
    assertEquals(2, transactions.size());
    Glob transaction = transactions.get(1);
    assertEquals(-17.65, transaction.get(ImportedTransaction.AMOUNT));
    assertEquals("20/04/2006", transaction.get(ImportedTransaction.BANK_DATE));
    assertEquals("CARTE", transaction.get(ImportedTransaction.QIF_P));
    assertEquals("STATION BP", transaction.get(ImportedTransaction.QIF_M));
    assertEquals("CB", transaction.get(ImportedTransaction.BANK_TRANSACTION_TYPE));
    assertEquals((Integer)ImportType.QIF.getId(), transaction.get(ImportedTransaction.IMPORT_TYPE));
    assertEquals(singleAccount().get(RealAccount.ID), transaction.get(ImportedTransaction.ACCOUNT));
    assertEquals("Transport", seriesName(transaction));

    setUp();
    transactions = read("D20/04/2006\nT-17.65\n");
    assertEquals(singleAccount().get(RealAccount.ID), transactions.get(0).get(ImportedTransaction.ACCOUNT));
  }

  // Après une ventilation, rien de l'opération ventilée ne passe à la suivante (décision de Matthieu). Avant le lot B,
  // l'opération suivante sans M ni N reprenait ceux de l'opération ventilée (libellé « PAIN COURSES »), et une
  // opération sans D reprenait sa date au lieu d'être ignorée.
  public void testNothingLeaksFromSplitTransactionToNextTransaction() throws Exception {
    String[] ends = {"SA\n$-30\n^\n", "SA\n$-30\nSB\n^\n", "SA\n$-30\n"};
    for (String end : ends) {
      setUp();
      GlobList transactions = read("D02/01/2008\nT-100\nPSPLIT\nMCourses\nNCB\n" + end +
                                   "D03/01/2008\nT-5\nPPAIN\n^\n" +
                                   "T-7\nPSANS DATE\n^\n");
      assertEquals(end, 3, transactions.size());
      Glob next = transactions.get(2);
      assertEquals("PAIN", next.get(ImportedTransaction.QIF_P));
      assertNull(next.get(ImportedTransaction.QIF_M));
      assertNull(next.get(ImportedTransaction.BANK_TRANSACTION_TYPE));
    }
    setUp();
    assertEquals(2, read("D02/01/2008\nT-100\nSA\n$-30\n^\nT-7\nPSANS DATE\n^\n").size());
  }

  // Ligne S avant T (ventilation annoncée avant le montant) : la ventilation est ignorée, l'opération garde sa date
  // (décision de Matthieu). Elle était créée sans date bancaire avant le lot B.
  public void testSplitLineBeforeAmountIsIgnored() throws Exception {
    GlobList transactions = read("D02/01/2008\nSA\nEnote\n$-30\nT-100\nPX\nLCat\n^\nD03/01/2008\nT-5\n^\n");
    assertEquals(2, transactions.size());
    Glob transaction = transactions.get(0);
    assertEquals("02/01/2008", transaction.get(ImportedTransaction.BANK_DATE));
    assertEquals(-100.0, transaction.get(ImportedTransaction.AMOUNT));
    assertEquals("X", transaction.get(ImportedTransaction.QIF_P));
    assertEquals("Cat", seriesName(transaction));
    assertNull(transaction.get(ImportedTransaction.NOTE));
    assertFalse(transaction.isTrue(ImportedTransaction.SPLIT));
  }

  private GlobList read(String content) throws Exception {
    final TypedInputStream stream =
      new TypedInputStream(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), "a.qif");
    ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
      Thread thread = new Thread(runnable, "QifParserTest");
      thread.setDaemon(true);
      return thread;
    });
    try {
      Future<GlobList> future = executor.submit(() -> QifParser.read(stream, repository, repository));
      try {
        return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
      }
      catch (ExecutionException e) {
        throw (Exception)e.getCause();
      }
    }
    finally {
      executor.shutdownNow(); // le thread d'une boucle infinie ne s'interrompt pas, mais il est démon
    }
  }

  private Glob singleAccount() {
    List<Glob> accounts = repository.getAll(RealAccount.TYPE);
    assertEquals(1, accounts.size());
    return accounts.get(0);
  }

  private Glob current(Glob transaction) {
    return repository.get(transaction.getKey());
  }

  private String seriesName(Glob transaction) {
    Integer seriesId = transaction.get(ImportedTransaction.SERIES);
    return seriesId == null ? null : repository.get(KeyBuilder.create(ImportedSeries.TYPE, seriesId)).get(ImportedSeries.NAME);
  }
}
