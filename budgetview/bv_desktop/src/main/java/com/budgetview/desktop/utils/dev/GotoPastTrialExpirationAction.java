package com.budgetview.desktop.utils.dev;

import com.budgetview.desktop.time.TimeService;
import com.budgetview.model.CurrentMonth;
import com.budgetview.model.Month;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.Date;

import static org.globsframework.core.model.FieldValue.value;

public class GotoPastTrialExpirationAction extends AbstractAction {

  public static final String LABEL = "Goto past trial expiration";
  private GlobRepository repository;

  public GotoPastTrialExpirationAction(GlobRepository repository) {
    super(LABEL);
    this.repository = repository;
  }

  public void actionPerformed(ActionEvent e) {
    Glob currentMonth = repository.get(CurrentMonth.KEY);
    Integer currentMonthId = Month.next(currentMonth.get(CurrentMonth.CURRENT_MONTH));
    repository.update(CurrentMonth.KEY,
                      value(CurrentMonth.CURRENT_MONTH, currentMonthId),
                      value(CurrentMonth.CURRENT_DAY, 10));
    Date date = Month.toDate(currentMonth.get(CurrentMonth.CURRENT_MONTH),
                             currentMonth.get(CurrentMonth.CURRENT_DAY));
    TimeService.setCurrentDate(date);
  }
}
