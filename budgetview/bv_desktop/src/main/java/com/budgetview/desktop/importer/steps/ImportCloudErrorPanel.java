package com.budgetview.desktop.importer.steps;

import com.budgetview.desktop.cloud.InvalidCloudAPIVersion;
import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.desktop.help.HyperlinkHandler;
import com.budgetview.desktop.importer.ImportController;
import com.budgetview.utils.Lang;
import org.globsframework.gui.GlobsPanelBuilder;
import org.globsframework.gui.splits.utils.GuiUtils;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.Utils;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.net.UnknownHostException;

public class ImportCloudErrorPanel extends AbstractImportStepPanel {

  private JEditorPane errorMessage = GuiUtils.createReadOnlyHtmlComponent();
  private final GlobRepository repository;
  private JLabel detailsTitle = new JLabel();
  private JEditorPane detailsText = GuiUtils.createReadOnlyHtmlComponent();

  public ImportCloudErrorPanel(PicsouDialog dialog, ImportController controller, GlobRepository repository, Directory localDirectory) {
    super(dialog, controller, localDirectory);
    this.repository = repository;
  }

  protected GlobsPanelBuilder createPanelBuilder() {
    GlobsPanelBuilder builder = new GlobsPanelBuilder(getClass(), "/layout/importexport/importsteps/importCloudErrorPanel.splits", repository, localDirectory);

    builder.add("errorMessage", errorMessage);

    builder.add("close", new AbstractAction(getCloseLabel()) {
      public void actionPerformed(ActionEvent e) {
        controller.complete();
        controller.closeDialog();
      }
    });

    builder.add("detailsTitle", detailsTitle);
    builder.add("detailsText", detailsText);

    builder.add("hyperlinkHandler", new HyperlinkHandler(localDirectory));

    return builder;
  }

  public void showException(Exception e) {

    if (e == null) {
      errorMessage.setText(Lang.get("import.cloud.error.message.default"));
      detailsTitle.setVisible(false);
      detailsText.setVisible(false);
      return;
    }

    if (e instanceof UnknownHostException || e instanceof org.apache.http.conn.HttpHostConnectException) {
      errorMessage.setText(Lang.get("import.cloud.error.message.unknownHost"));
      detailsTitle.setVisible(false);
      detailsText.setVisible(false);
      return;
    }

    if (e instanceof InvalidCloudAPIVersion) {
      errorMessage.setText(Lang.get("import.cloud.error.message.apiVersion"));
      detailsTitle.setVisible(false);
      detailsText.setVisible(false);
      return;
    }

    errorMessage.setText(Lang.get("import.cloud.error.message.default"));
    detailsTitle.setVisible(true);
    detailsText.setVisible(true);
    java.io.StringWriter stackTrace = new java.io.StringWriter();
    e.printStackTrace(new java.io.PrintWriter(stackTrace));
    detailsText.setText(stackTrace.toString());
    GuiUtils.scrollToTop(detailsText);
  }

  public void prepareForDisplay() {
  }
}
