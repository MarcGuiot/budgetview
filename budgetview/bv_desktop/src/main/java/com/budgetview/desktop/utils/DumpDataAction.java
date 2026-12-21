package com.budgetview.desktop.utils;

import org.globsframework.ui.model.format.GlobRepositoryPrinter;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.model.format.GlobPrinter;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class DumpDataAction extends AbstractAction {
  public static final String LABEL = "Dump data";
  private final GlobRepository repository;

  public DumpDataAction(GlobRepository repository) {
    super(LABEL);
    this.repository = repository;
  }

  public void actionPerformed(ActionEvent e) {

    try {
      File file = File.createTempFile("dump", ".txt");
      GlobRepositoryPrinter.init(repository).run(new FileWriter(file));
      System.out.println("Dump in : " + file.getAbsolutePath());
    }
    catch (IOException e1) {
    }
  }
}
