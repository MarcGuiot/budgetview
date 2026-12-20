package com.budgetview.io.exporter.ofx;

import org.globsframework.utils.Dates;
import com.budgetview.desktop.transactions.utils.TransactionMatchers;
import com.budgetview.io.exporter.Exporter;
import com.budgetview.io.importer.ofx.OfxImporter;
import com.budgetview.io.importer.ofx.OfxWriter;
import com.budgetview.model.*;
import com.budgetview.utils.TransactionComparator;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.Strings;

import java.io.IOException;
import java.io.Writer;
import java.util.Collections;
import java.util.Date;

public class OfxExporter implements Exporter {

  private GlobRepository repository;
  private OfxWriter writer;
  private boolean exportCustomFields;

  public static void write(GlobRepository repository, Writer writer, boolean exportCustomFields) throws IOException {
    OfxExporter exporter = new OfxExporter(exportCustomFields);
    exporter.export(repository, writer);
  }

  public OfxExporter(boolean exportCustomFields) {
    this.exportCustomFields = exportCustomFields;
  }

  public String getType() {
    return "ofx";
  }

  public String getExtension() {
    return "ofx";
  }

  public void export(GlobRepository repository, Writer writer) throws IOException {
    this.repository = repository;
    this.writer = new OfxWriter(writer, false);
    write();
  }

  private void write() {
    writer.writeHeader();

    GlobList accounts = GlobList.of(repository.getAll(Account.TYPE)).sort(Account.ID);

    for (Glob account : accounts) {
      if (Account.SUMMARY_ACCOUNT_IDS.contains(account.get(Account.ID))) {
        continue;
      }
      if (account.get(Account.CARD_TYPE).equals(AccountCardType.NOT_A_CARD.getId())) {
        String bankEntity = account.get(Account.BANK_ENTITY_LABEL);
        if (bankEntity == null) {
          Glob bank = repository.findLinkTarget(account, Account.BANK_LINK);
          GlobList bankEntities = GlobList.of(repository.findLinkedTo(bank, BankEntity.BANK_LINK));
          if (!bankEntities.isEmpty()) {
            bankEntity = bankEntities.getFirst().get(BankEntity.LABEL);
          }
        }
        if (bankEntity == null){
          bankEntity="-1";
        }
        String number = account.get(Account.NUMBER);
        if (Strings.isNullOrEmpty(number)){
          number = account.get(Account.NAME);
        }
        writer.writeBankMsgHeader(bankEntity, account.get(Account.BRANCH_ID), number);
        Date date = writeTransactions(account);
        Date balanceDate = Dates.toDate(account.get(Account.POSITION_DATE));
        if (balanceDate == null) {
          balanceDate = date;
        }
        writer.writeBankMsgFooter(account.get(Account.POSITION_WITH_PENDING), toString(balanceDate));
      }
    }

    for (Glob account : accounts) {
      if (Account.SUMMARY_ACCOUNT_IDS.contains(account.get(Account.ID))) {
        continue;
      }
      if (!account.get(Account.CARD_TYPE).equals(AccountCardType.NOT_A_CARD.getId())) {
        writer.writeCardMsgHeader(account.get(Account.NUMBER));
        Date date = writeTransactions(account);
        Date balanceDate = Dates.toDate(account.get(Account.POSITION_DATE));
        if (balanceDate == null) {
          balanceDate = date;
        }
        writer.writeCardMsgFooter(account.get(Account.POSITION_WITH_PENDING), toString(balanceDate));
      }
    }
    writer.writeFooter();
  }

  private Date writeTransactions(Glob account) {
    GlobList transactionsToWrite = new GlobList(repository.findLinkedTo(account, Transaction.ORIGINAL_ACCOUNT_LINK));
    transactionsToWrite.filterSelf(TransactionMatchers.exportableTransactions(), repository);
    Collections.sort(transactionsToWrite, TransactionComparator.ASCENDING_SPLIT_AFTER);
    Date lastDate = new Date(0);
    for (Glob transaction : transactionsToWrite) {
      if (transaction.isTrue(Transaction.PLANNED) || Transaction.isToReconcile(transaction)
        || Transaction.isOpenCloseAccount(transaction)) {
        continue;
      }
      writeTransaction(transaction);
      Date date = Month.toDate(transaction.get(Transaction.BANK_MONTH),
                               transaction.get(Transaction.BANK_DAY));
      if (date.after(lastDate)) {
        lastDate = date;
      }
    }
    return lastDate;
  }

  private void writeTransaction(Glob transaction) {

    OfxWriter.OfxTransactionWriter writer =
      this.writer.startTransaction(Long.toString(Transaction.fullDate(transaction)),
                                   Long.toString(Transaction.fullBankDate(transaction)),
                                   transaction.get(Transaction.AMOUNT),
                                   transaction.get(Transaction.ID),
                                   transaction.get(Transaction.ORIGINAL_LABEL));

    if (exportCustomFields) {
      writer.add("note", transaction.get(Transaction.NOTE));
      if (transaction.get(Transaction.SPLIT_SOURCE) != null) {
        writer.add("PARENT", "PICSOU" + transaction.get(Transaction.SPLIT_SOURCE));
      }
    }

    writer.end();
  }

  private String toString(Date updateDate) {
    return (OfxImporter.DATE_FORMAT.format(updateDate) + "000000");
  }
}
