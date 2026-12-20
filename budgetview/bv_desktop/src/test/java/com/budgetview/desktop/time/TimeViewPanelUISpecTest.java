package com.budgetview.desktop.time;

import com.budgetview.desktop.time.TimeGraph;
import com.budgetview.desktop.time.TimeService;
import com.budgetview.desktop.time.TimeViewPanel;
import com.budgetview.desktop.time.selectable.Selectable;
import com.budgetview.desktop.utils.ApplicationColors;
import com.budgetview.model.UserPreferences;
import com.budgetview.model.Month;
import org.globsframework.gui.GlobSelection;
import org.globsframework.gui.GlobSelectionListener;
import org.globsframework.gui.SelectionService;
import org.globsframework.gui.splits.color.ColorService;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.GlobRepositoryBuilder;
import org.globsframework.core.model.utils.GlobBuilder;
import org.globsframework.core.directory.DefaultDirectory;
import org.globsframework.core.directory.Directory;
import org.globsframework.utils.Dates;
import org.uispec4j.*;
import org.uispec4j.assertion.UISpecAssert;
import org.uispec4j.assertion.Assertion;
import org.uispec4j.interception.WindowInterceptor;
import org.uispec4j.utils.DummyRepaintManager;

import javax.swing.*;
import java.util.*;

public class TimeViewPanelUISpecTest extends UISpecTestCase {
  private TimeViewPanel timeViewPanel;
  private JFrame frame;

  protected void tearDown() throws Exception {
    super.tearDown();
    timeViewPanel = null;
    frame = null;
  }

  public void DISABLED_testMouseMove() throws Exception {
    DefaultDirectory defaultDirectory = new DefaultDirectory();
    defaultDirectory.add(new TimeService());
    GlobRepository repository = GlobRepositoryBuilder.init().get();
    final JFrame jFrame = initPanel(defaultDirectory, repository, 270, 12);

    SelectionService service = defaultDirectory.get(SelectionService.class);
    final DummySelectionListener listener = new DummySelectionListener();
    service.addListener(listener, Month.TYPE);
    setAdapter(new UISpecAdapter() {
      public Window getMainWindow() {
        return WindowInterceptor.run(new Trigger() {
          public void run() throws Exception {
            jFrame.setVisible(true);
          }
        });
      }
    });
    Window mainWindow = getMainWindow();
    Panel panel = mainWindow.getPanel("MonthSelector");
    paintAndWait();
    Mouse.pressed(panel, 200, 5);
    Mouse.released(panel, 200, 5);
    GlobList list = listener.getReceived();
    GlobList allMonth = GlobList.of(repository.getAll(Month.TYPE)).sort(Month.ID);
    int i = allMonth.indexOf(list.get(0));
    assertTrue(i != -1);
    final GlobList expected = allMonth.subList(i, allMonth.size());
    Mouse.pressed(panel, 200, 5);
    timeViewPanel.savePaintCount();
    Mouse.drag(panel, 400, 5);
    timeViewPanel.waitRepaint();
    Mouse.released(panel, 400, 5);
    timeViewPanel.waitRepaint();
    GlobList received = listener.getReceived();
    org.globsframework.utils.TestUtils.assertEquals(expected, received);
  }

  private void paintAndWait() {
    timeViewPanel.savePaintCount();
    timeViewPanel.selectLastMonth();
    timeViewPanel.repaint();
    timeViewPanel.waitRepaint();
  }

  public void testScrollToVisibleDoNotScrollTooMuch_2() throws Exception {
    if (DummyRepaintManager.isInstalled()) {
      return;
    }
    init(170, 12);
    checkSelectedIsVisible();
    assertNotNull(timeViewPanel.getSelectable(1, 20));
  }

  private void checkSelectedIsVisible() {
    UISpecAssert.assertThat(new Assertion() {
      public void check() {
        Selectable selectable = getLastSelected();
        assertTrue(selectable.getVisibility() == Selectable.Visibility.FULLY);
      }
    });
  }

  private void checkSelectedIsNoInvisible() {
    UISpecAssert.assertThat(new Assertion() {
      public void check() {
        Selectable selectable = getLastSelected();
        assertTrue(selectable.getVisibility() != Selectable.Visibility.NOT_VISIBLE);
      }
    });
  }


  public void testScrollToVisibleDoNotScrollTooMuch_1() throws Exception {
    if (DummyRepaintManager.isInstalled()) {
      return;
    }
    init(270, 12);
    checkSelectedIsVisible();
    assertNotNull(timeViewPanel.getSelectable(1, 20));
  }

  public void testScrollToVisibleDoNotScrollTooMuch_3() throws Exception {
    if (DummyRepaintManager.isInstalled()) {
      return;
    }
    init(470, 12);
    Selectable selectable = getLastSelected();
    assertTrue(selectable.getVisibility() == Selectable.Visibility.FULLY);
    assertNotNull(timeViewPanel.getSelectable(1, 20));
  }

  public void testReduceSizeLetSelectedVisible() throws Exception {
    if (DummyRepaintManager.isInstalled()) {
      return;
    }
    init(170, 12);
    // Au moins deux mois de large (MonthGraph : 46 px mini depuis 2015), sinon le panneau ne
    // defile pas pour garder le mois selectionne visible.
    timeViewPanel.setSize(100, 90);
    checkSelectedIsVisible();
    timeViewPanel.setSize(30, 90);
    checkSelectedIsNoInvisible();
    timeViewPanel.setSize(20, 90);
    checkSelectedIsNoInvisible();
    timeViewPanel.setSize(10, 90);
    checkSelectedIsNoInvisible();
    timeViewPanel.setSize(50, 90);
  }

  private Selectable getLastSelected() {
    Set<Selectable> selected = timeViewPanel.getCurrentlySelectedToUpdate();
    assertFalse(selected.isEmpty());
    Selectable selectable;
    Iterator<Selectable> selectableIterator = selected.iterator();
    selectable = selectableIterator.next();
    while (selectable != null) {
      if (!selectableIterator.hasNext()) {
        break;
      }
      selectable = selectableIterator.next();
    }
    return selectable;
  }

  private void init(int width, final int monthCount) {
    DefaultDirectory defaultDirectory = new DefaultDirectory();
    defaultDirectory.add(new TimeService(Dates.parse("2008/01/01")));
    GlobRepository repository = GlobRepositoryBuilder.init().get();
    repository.create(UserPreferences.KEY);
    frame = initPanel(defaultDirectory, repository, width, monthCount);

    SelectionService service = defaultDirectory.get(SelectionService.class);
    DummySelectionListener listener = new DummySelectionListener();
    service.addListener(listener, Month.TYPE);
    setAdapter(new UISpecAdapter() {
      public Window getMainWindow() {
        return WindowInterceptor.run(new Trigger() {
          public void run() throws Exception {
            frame.setVisible(true);
          }
        });
      }
    });
    Window mainWindow = getMainWindow();
    TimeGraph timeGraph = timeViewPanel.getTimeGraph();
    int monthWidth = timeGraph.getMonthWidth();
    paintAndWait();
  }

  private JFrame initPanel(Directory directory, GlobRepository repository, int width, final int monthCount) {
    final JFrame jFrame = new JFrame();
    jFrame.setBounds(0, 0, width, 70);
    directory.add(SelectionService.class, new SelectionService());
    directory.add(ColorService.class, ApplicationColors.createColorService());
    GlobList months = new GlobList();
    int monthId = Month.toYyyyMm(2007, 1);
    for (int i = 0; i < monthCount; i++) {
      months.add(GlobBuilder.init(Month.TYPE).set(Month.ID, monthId).get());
      monthId = Month.next(monthId);
    }
    repository.reset(months, Month.TYPE);
    timeViewPanel = new TimeViewPanel(repository, directory);
    jFrame.add(timeViewPanel);
    return jFrame;
  }

  private static class DummySelectionListener implements GlobSelectionListener {
    private GlobList received;

    public void selectionUpdated(GlobSelection selection) {
      synchronized (this) {
        received = selection.getAll(Month.TYPE);
        notify();
      }
    }

    public GlobList getReceived() throws InterruptedException {
      synchronized (this) {
        if (received == null) {
          wait(500);
        }
        try {
          return received;
        }
        finally {
          received = null;
        }
      }
    }
  }

}
