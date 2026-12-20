package com.budgetview.desktop.help.actions;

import com.budgetview.desktop.browsing.BrowsingAction;
import com.budgetview.utils.Lang;
import org.globsframework.core.directory.Directory;

public class GotoSupportAction extends BrowsingAction {

  public GotoSupportAction(Directory directory) {
    super(Lang.get("gotoSupport"), directory);
  }

  protected String getUrl() {
    return Lang.get("site.support.url");
  }
}
