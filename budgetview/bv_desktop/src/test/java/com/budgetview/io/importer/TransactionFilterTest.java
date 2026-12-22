package com.budgetview.io.importer;

import com.budgetview.model.Transaction;
import com.budgetview.model.TransactionType;
import com.budgetview.utils.PicsouTestCase;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.support.GlobConstants;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.ui.model.GlobRepositoryBuilder;
import org.globsframework.utils.TestUtils;

import java.util.Arrays;
import java.util.List;

import static org.globsframework.core.model.FieldValue.value;

/**
 * Détection des opérations déjà importées (docs/tests-unitaires.md, lot F1).
 * Le dépôt de référence tient les opérations déjà importées du compte, le dépôt cible celles du nouveau fichier ;
 * le filtre supprime du dépôt cible celles qu'il juge en double. ImportSession ignore la liste qu'il rend :
 * seul compte ce qui reste dans le dépôt cible.
 */
public class TransactionFilterTest extends PicsouTestCase {

  private static final int ACCOUNT = 1;
  private static final int MONTH = 202401;
  private GlobRepository target;
  private GlobList imported;
  private int nextId = 1;

  protected void setUp() throws Exception {
    super.setUp();
    target = GlobRepositoryBuilder.init().add(GlobConstants.globs(TransactionType.values())).get();
    imported = new GlobList();
  }

  public void testReimportingTheSameFileAddsNothing() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(12, 1500.0, "VIR SALAIRE");
    existing(15, -3.0, "CB CAFE");
    imported(10, -20.0, "CB CARREFOUR");
    imported(12, 1500.0, "VIR SALAIRE");
    imported(15, -3.0, "CB CAFE");
    checkKept();
  }

  public void testOverlappingFileKeepsOnlyLaterTransactions() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(12, 1500.0, "VIR SALAIRE");
    existing(15, -3.0, "CB CAFE");
    imported(12, 1500.0, "VIR SALAIRE");
    imported(15, -3.0, "CB CAFE");
    Glob t20 = imported(20, -45.0, "CB FNAC");
    Glob t25 = imported(25, -60.0, "PRLV EDF");
    checkKept(t20, t25);
  }

  public void testFileEntirelyBeforeOrAfterIsKeptWhole() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(12, 1500.0, "VIR SALAIRE");
    Glob t1 = imported(2, -20.0, "CB CARREFOUR");
    Glob t2 = imported(5, -8.0, "CB BOULANGERIE");
    checkKept(t1, t2);
  }

  public void testTransactionAddedLateByTheBankInsideTheOverlapIsKept() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -3.0, "CB CAFE");
    imported(10, -20.0, "CB CARREFOUR");
    Glob late = imported(12, -9.0, "CB PHARMACIE");
    imported(15, -3.0, "CB CAFE");
    checkKept(late);
  }

  public void testOlderTransactionBeforeTheOverlapIsKept() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -3.0, "CB CAFE");
    Glob older = imported(5, -7.0, "CB TABAC");
    imported(10, -20.0, "CB CARREFOUR");
    imported(15, -3.0, "CB CAFE");
    checkKept(older);
  }

  public void testTwoIdenticalTransactionsOnTheSameDay() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -3.0, "CB CAFE");
    imported(10, -20.0, "CB CARREFOUR");
    imported(15, -3.0, "CB CAFE");
    Glob secondCoffee = imported(15, -3.0, "CB CAFE");
    checkKept(secondCoffee);
  }

  public void testSameLabelAndDayWithAnotherAmountIsKept() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    imported(10, -20.0, "CB CARREFOUR");
    Glob other = imported(10, -35.0, "CB CARREFOUR");
    checkKept(other);
  }

  public void testLabelSlightlyChangedByTheBankIsRecognized() throws Exception {
    existing(10, -20.0, "CB CARREFOUR 09/01");
    existing(15, -3.0, "CB CAFE");
    imported(10, -20.0, "CB CARREFOUR MARKET 09/01");
    imported(15, -3.0, "CB CAFE");
    checkKept();
  }

  public void testTransactionSplitByTheUserIsRecognized() throws Exception {
    Glob source = existing(10, -60.0, "CB CARREFOUR");
    Glob part = existing(10, -40.0, "CB CARREFOUR");
    repository.update(source.getKey(), Transaction.SPLIT, true);
    repository.update(part.getKey(), Transaction.SPLIT_SOURCE, source.get(Transaction.ID));
    existing(15, -3.0, "CB CAFE");
    imported(10, -100.0, "CB CARREFOUR");
    imported(15, -3.0, "CB CAFE");
    checkKept();
  }

  public void testTransactionsOfAnotherAccountAreIgnored() throws Exception {
    Glob other = existing(10, -20.0, "CB CARREFOUR");
    repository.update(other.getKey(), Transaction.ORIGINAL_ACCOUNT, ACCOUNT + 1);
    existing(15, -3.0, "CB CAFE");
    Glob t10 = imported(10, -20.0, "CB CARREFOUR");
    imported(15, -3.0, "CB CAFE");
    checkKept(t10);
  }

  public void testBankDateShiftedByOneDay() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(14, -50.0, "CB DECATHLON");
    existing(15, -3.0, "CB CAFE");
    imported(10, -20.0, "CB CARREFOUR");
    Glob shifted = imported(15, -50.0, "CB DECATHLON");
    imported(15, -3.0, "CB CAFE");
    checkKept(shifted); // limite : la date bancaire fait partie de l'identité d'une opération
  }

  // Limite : une opération déjà importée absente du nouveau fichier est rapprochée d'une nouvelle du même jour et du
  // même montant au libellé voisin (lettres communes), pour suivre les libellés que la banque retouche. Ici, la
  // boucherie est prise pour la boulangerie et n'est pas importée.
  public void testDifferentShopWithSameAmountOnTheSameDayIsTakenForTheMissingOne() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -5.0, "CB BOULANGERIE");
    imported(10, -20.0, "CB CARREFOUR");
    imported(15, -5.0, "CB BOUCHERIE");
    checkKept();
  }

  public void testDifferentShopWithSameAmountWhenBothAreInTheNewFile() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -5.0, "CB BOULANGERIE");
    imported(10, -20.0, "CB CARREFOUR");
    imported(15, -5.0, "CB BOULANGERIE");
    Glob butcher = imported(15, -5.0, "CB BOUCHERIE");
    checkKept(butcher);
  }

  public void testUnrelatedLabelWithSameAmountOnTheSameDay() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -5.0, "PRLV FREE MOBILE");
    imported(10, -20.0, "CB CARREFOUR");
    Glob amazon = imported(15, -5.0, "CB AMAZON");
    checkKept(amazon);
  }

  public void testSameAmountAndCardPrefixOnly() throws Exception {
    existing(10, -20.0, "CB CARREFOUR");
    existing(15, -5.0, "CB TABAC");
    imported(10, -20.0, "CB CARREFOUR");
    Glob kiosk = imported(15, -5.0, "CB KIOSQUE");
    checkKept(kiosk);
  }

  private Glob existing(int day, double amount, String label) {
    Glob transaction = create(repository, day, amount, label);
    repository.update(transaction.getKey(), Transaction.IMPORT, 1);
    return transaction;
  }

  private Glob imported(int day, double amount, String label) {
    Glob transaction = create(target, day, amount, label);
    imported.add(transaction);
    return transaction;
  }

  private Glob create(GlobRepository repo, int day, double amount, String label) {
    return repo.create(Transaction.TYPE,
                       value(Transaction.ID, nextId++),
                       value(Transaction.ACCOUNT, ACCOUNT),
                       value(Transaction.ORIGINAL_ACCOUNT, ACCOUNT),
                       value(Transaction.AMOUNT, amount),
                       value(Transaction.LABEL, label),
                       value(Transaction.ORIGINAL_LABEL, label),
                       value(Transaction.OFX_NAME, label),
                       value(Transaction.TRANSACTION_TYPE, TransactionType.CREDIT_CARD.getId()),
                       value(Transaction.MONTH, MONTH),
                       value(Transaction.DAY, day),
                       value(Transaction.BANK_MONTH, MONTH),
                       value(Transaction.BANK_DAY, day),
                       value(Transaction.POSITION_MONTH, MONTH),
                       value(Transaction.POSITION_DAY, day),
                       value(Transaction.BUDGET_MONTH, MONTH),
                       value(Transaction.BUDGET_DAY, day),
                       value(Transaction.PLANNED, false));
  }

  private void checkKept(Glob... expected) {
    new TransactionFilter().loadTransactions(repository, target, imported, ACCOUNT);
    List<Glob> kept = target.getAll(Transaction.TYPE);
    TestUtils.assertSetEquals(kept, Arrays.asList(expected));
  }
}
