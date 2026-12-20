package com.budgetview.model;

import org.globsframework.support.ConstantGlobs;
import com.budgetview.model.util.TypeLoader;
import com.budgetview.utils.Lang;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.annotations.Key;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.utils.GlobConstantContainer;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import static org.globsframework.core.model.FieldValue.value;

public enum AnalysisViewType implements GlobConstantContainer {
  BUDGET(0),
  EVOLUTION(2),
  TABLE(1);

  public static GlobType TYPE;

  @Key
  public static IntegerField ID;

  private final int id;

  AnalysisViewType(int id) {
    this.id = id;
  }

  static {
    TypeLoader.init(AnalysisViewType.class, "analysisViewType");
  }

  public Glob getGlob() {
    return ConstantGlobs.create(AnalysisViewType.TYPE,
                            value(AnalysisViewType.ID, id));
  }

  public String getLabel() {
    return Lang.get("analysisViewType." + name().toLowerCase());
  }

  public int getId() {
    return id;
  }

  public static AnalysisViewType get(Glob glob) {
    return get(glob.get(ID));
  }

  public static AnalysisViewType get(GlobRepository repository) {
    Glob glob = repository.find(UserPreferences.KEY);
    if (glob == null) {
      return BUDGET;
    }
    Integer viewType = glob.get(UserPreferences.ANALYSIS_VIEW_TYPE);
    return get(viewType);
  }

  public static AnalysisViewType get(Integer viewType) {
    switch (viewType) {
      case 0:
        return BUDGET;
      case 1:
        return TABLE;
      case 2:
        return EVOLUTION;
      default:
        throw new InvalidParameter("Unknown value: " + viewType);
    }
  }
}

