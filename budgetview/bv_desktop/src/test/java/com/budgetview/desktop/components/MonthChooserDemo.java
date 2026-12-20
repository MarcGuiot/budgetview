package com.budgetview.desktop.components;

import com.budgetview.desktop.components.dialogs.MonthChooserDialog;
import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.client.DataAccess;
import com.budgetview.desktop.Application;
import com.budgetview.desktop.PicsouInit;
import com.budgetview.model.Month;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.util.Arrays;

public class MonthChooserDemo {

  public static void main(String[] args) throws Exception {

    Directory directory = Application.createDirectory();
    JFrame frame = new JFrame();
    directory.add(JFrame.class, frame);
    GlobRepository repository = PicsouInit.init(DataAccess.NULL, directory).getRepository();
    for (int monthId = 200701; monthId < 200809; monthId = Month.next(monthId)) {
      repository.findOrCreate(KeyBuilder.create(Month.TYPE, monthId));
    }

    PicsouDialog.FORCE_NONMODAL = true;
    MonthChooserDialog chooser = new MonthChooserDialog("Choose month", frame, directory);
    chooser.show(200806, 200701, 200909, Arrays.asList(200904, 200704), new MonthChooserDialog.Callback() {
      public void processSelection(int monthId) {
        System.out.println("MonthChooserDemo.processSelection: " + monthId);
      }

      public void processNoneSelected() {
        System.out.println("MonthChooserDemo.processNoneSelected");
      }

      public void processCancel() {
        System.out.println("MonthChooserDemo.processCancel");
      }
    });
  }
}
