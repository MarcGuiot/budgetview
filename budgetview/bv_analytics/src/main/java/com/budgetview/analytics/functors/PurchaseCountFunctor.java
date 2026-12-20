package com.budgetview.analytics.functors;

import org.globsframework.utils.Dates;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.analytics.model.User;
import com.budgetview.analytics.model.WeekStats;
import com.budgetview.analytics.utils.Weeks;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.GlobFunctor;

import java.util.Date;

public class PurchaseCountFunctor implements GlobFunctor {

  public void run(Glob user, GlobRepository repository) throws Exception {

    Date purchaseDate = Dates.toDate(user.get(User.PURCHASE_DATE));
    if (purchaseDate == null) {
      return;
    }

    int purchaseWeek = Weeks.getWeekId(purchaseDate);

    Glob weekStat =
      repository.findOrCreate(KeyBuilder.create(WeekStats.TYPE, purchaseWeek));
    repository.update(weekStat, WeekStats.NEW_PURCHASES, weekStat.get(WeekStats.NEW_PURCHASES) + 1);
  }
}
