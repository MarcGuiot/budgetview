package com.budgetview.io.importer.qif;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.io.importer.utils.ImportedTransactionIdGenerator;
import com.budgetview.io.importer.utils.TypedInputStream;
import com.budgetview.model.ImportType;
import com.budgetview.model.ImportedSeries;
import com.budgetview.model.ImportedTransaction;
import com.budgetview.model.RealAccount;
import com.budgetview.shared.utils.Amounts;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.repository.GlobIdGenerator;
import org.globsframework.core.utils.Strings;

import java.io.BufferedReader;
import java.io.IOException;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class QifParser {

  public static GlobList read(TypedInputStream inputStream, ReadOnlyGlobRepository initialRepository, GlobRepository globRepository) {
    QifParser qifParser = new QifParser(inputStream, initialRepository, globRepository);
    return qifParser.run();
  }

  private final BufferedReader reader;
  private final GlobRepository globRepository;
  private final GlobIdGenerator globIdGenerator;
  private Integer accountId = null;
  private Integer seriesId;
  GlobList result = new GlobList();
  private String date;

  String mValue = null;
  String nValue = null;
  String pValue = null;

  private QifParser(TypedInputStream inputStream, ReadOnlyGlobRepository initialRepository, GlobRepository globRepository) {
    this.globRepository = globRepository;
    this.reader = new BufferedReader(inputStream.getBestProbableReader());
    globIdGenerator = new ImportedTransactionIdGenerator(globRepository.getIdGenerator());
  }

  private GlobList run() {
    NextTransactionReader reader = new DefaultReader();
    while (reader != null) {
      reader = reader.readNext();
    }
    return result;
  }

  interface NextTransactionReader {
    NextTransactionReader readNext();
  }

  class DefaultReader implements NextTransactionReader {

    public NextTransactionReader readNext() {
      try {
        FieldValuesBuilder values =
          FieldValuesBuilder.init()
            .set(ImportedTransaction.ID, globIdGenerator.getNextId(ImportedTransaction.ID, 1));
        boolean updated = false;
        while (true) {
          int start = reader.read();
          switch (start) {
            case -1: {
              if (updated && date != null) { // dernière opération sans ^ final : complétée comme les autres
                completeDefault(values);
                Glob transaction = createTransaction(values);
                result.add(transaction);
              }
              return null;
            }
            case '!':
              reader.readLine();
              break;
            case 'D':
              date = readDate(values);
              break;
            case 'T':
              updated = true;
              values.set(ImportedTransaction.AMOUNT, Amounts.extractAmount(reader.readLine()));
              break;
            case 'P':
              pValue = reader.readLine();
              break;
            case 'M':
              mValue = reader.readLine();
              break;
            case 'N':
              nValue = reader.readLine();
              break;
            case 'L': {
              String line = reader.readLine();
              addEnveloppe(line);
              break;
            }
            case 'S': {
              if (updated && date != null) { // marquée ventilée à sa première part (voir $)
                completeDefault(values);
                Glob transaction = createTransaction(values);
                seriesId = null;
                result.add(transaction);
                return new SplitedNextTransactionReader(transaction.get(ImportedTransaction.ID), this);
              }
              // Ventilation avant le montant ou la date : ignorée, l'opération continue (ses lignes E et $ aussi
              // sont ignorées). Repartir d'une opération vide faisait perdre la date déjà lue.
              reader.readLine();
              break;
            }
            case '^':
              if (updated && date != null) {
                completeDefault(values);
                Glob transaction = createTransaction(values);
                result.add(transaction);
              }
              reader.readLine();
              endTransaction();
              return this;
            case '\n':
              break;
            default:
              reader.readLine();
          }
        }
      }
      catch (IOException e) {
        return null;
      }
    }

    private void completeDefault(FieldValuesBuilder values) {
      if (accountId == null) {
        accountId = globRepository.create(RealAccount.TYPE).get(RealAccount.ID);
      }
      if (Strings.isNotEmpty(mValue)) {
        values.set(ImportedTransaction.QIF_M, mValue);
      }
      if (Strings.isNotEmpty(pValue)) {
        values.set(ImportedTransaction.QIF_P, pValue);
      }
      values.set(ImportedTransaction.BANK_TRANSACTION_TYPE, nValue != null ? nValue.trim() : null);
      values.set(ImportedTransaction.IMPORT_TYPE, ImportType.QIF.getId());
      values.set(ImportedTransaction.ACCOUNT, accountId);
      values.set(ImportedTransaction.SERIES, seriesId);
    }

    private class SplitedNextTransactionReader implements NextTransactionReader {
      private Integer parentId;
      private NextTransactionReader normal;

      public SplitedNextTransactionReader(Integer parentId, NextTransactionReader normal) {
        this.parentId = parentId;
        this.normal = normal;
      }

      public NextTransactionReader readNext() {
        try {
          FieldValuesBuilder values =
            FieldValuesBuilder.init()
              .set(ImportedTransaction.ID, globIdGenerator.getNextId(ImportedTransaction.ID, 1));

          seriesId = null;
          String enveloppe = reader.readLine();
          if (Strings.isNotEmpty(enveloppe)) {
            addEnveloppe(enveloppe);
          }
          values.set(ImportedTransaction.BANK_DATE, date);

          while (true) {
            int start = reader.read();
            switch (start) {
              case -1: // ventilation tronquée : fin de la lecture (renvoyer this bouclait sans fin)
                return null;
              case 'E':
                values.set(ImportedTransaction.NOTE, reader.readLine());
                break;
              case 'S': // part précédente sans montant : ignorée, une nouvelle part commence
                return this;
              case '$':
                double amount = Amounts.extractAmount(reader.readLine());
                values.set(ImportedTransaction.AMOUNT, amount);
                Glob glob = globRepository.get(KeyBuilder.create(ImportedTransaction.TYPE, parentId));
                globRepository.update(glob.getKey(), ImportedTransaction.AMOUNT,
                                      glob.get(ImportedTransaction.AMOUNT) - amount);
                globRepository.update(glob.getKey(), ImportedTransaction.SPLIT, Boolean.TRUE);
                completeValues(values);
                seriesId = null;
                Glob transaction = createTransaction(values);
                result.add(transaction);
                return new NextTransactionReader() {
                  public NextTransactionReader readNext() {
                    try {
                      while (true) {
                        reader.mark(1);
                        int i = reader.read();
                        switch (i) {
                          case -1:
                            return null;
                          case '^':
                            reader.readLine();
                            endTransaction();
                            return normal;
                          case 'S':
                            return SplitedNextTransactionReader.this;
                          case '%': // pourcentage de la ventilation, sans usage ici
                            reader.readLine();
                            break;
                          case 'E': { // mémo écrit après le montant : rattaché à cette ventilation
                            String note = reader.readLine();
                            Key key = transaction.getKey();
                            if (Strings.isNullOrEmpty(globRepository.get(key).get(ImportedTransaction.NOTE))) {
                              globRepository.update(key, ImportedTransaction.NOTE, note);
                            }
                            break;
                          }
                          case 'D':
                          case 'T': // ^ oublié : la ligne commence l'opération suivante
                            reader.reset();
                            endTransaction();
                            return normal;
                          case '\n':
                          case '\r':
                            break;
                          default:
                            reader.readLine();
                        }
                      }
                    }
                    catch (IOException e) {
                      return null;
                    }
                  }
                };
              case '^':
                reader.readLine();
                endTransaction();
                return normal;
              case '\n':
                break;
              default:
                reader.readLine();
            }
          }
        }
        catch (IOException e) {
          return null;
        }
      }

      private void completeValues(FieldValuesBuilder values) {
        completeDefault(values);
        values.set(ImportedTransaction.SPLIT_SOURCE, parentId);
      }
    }
  }

  /** Fin d'une opération, ventilée ou non : rien de ses valeurs ne doit passer à la suivante. */
  private void endTransaction() {
    seriesId = null;
    date = null;
    mValue = null;
    pValue = null;
    nValue = null;
  }

  private void addEnveloppe(String line) {
    String seriesName = line.trim();
    Glob series = GlobList.of(globRepository.getAll(ImportedSeries.TYPE, fieldEquals(ImportedSeries.NAME, seriesName))).getFirst();
    if (series == null) {
      series = globRepository.create(ImportedSeries.TYPE, value(ImportedSeries.NAME, seriesName));
    }
    seriesId = series.get(ImportedSeries.ID);
  }

  private Glob createTransaction(FieldValuesBuilder values) {
    return globRepository.create(ImportedTransaction.TYPE, values.get().toArray());
  }

  private String readDate(FieldValuesBuilder values) throws IOException {
    String value = reader.readLine().trim();
    String date = value.replaceAll("[^0-9]+", "/");
    values.set(ImportedTransaction.BANK_DATE, date);
    return date;
  }
}
