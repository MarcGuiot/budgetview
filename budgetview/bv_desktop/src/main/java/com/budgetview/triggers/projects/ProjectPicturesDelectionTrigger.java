package com.budgetview.triggers.projects;

import org.globsframework.model.GlobList;
import com.budgetview.model.Picture;
import com.budgetview.model.Project;
import com.budgetview.model.ProjectItem;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.ChangeSet;
import org.globsframework.core.model.ChangeSetListener;
import org.globsframework.core.model.GlobRepository;

import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.fieldIn;
import static org.globsframework.core.model.utils.GlobMatchers.not;

public class ProjectPicturesDelectionTrigger implements ChangeSetListener {
  public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
    if (changeSet.containsDeletions(Project.TYPE) || changeSet.containsDeletions(ProjectItem.TYPE)) {
      deleteUnusedPictures(repository);
    }
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(Project.TYPE) || changedTypes.contains(ProjectItem.TYPE)) {
      deleteUnusedPictures(repository);
    }
  }

  private void deleteUnusedPictures(GlobRepository repository) {
    Set<Integer> usedPictureIds = new HashSet<Integer>();
    usedPictureIds.addAll(GlobList.of(repository.getAll(Project.TYPE)).getValueSet(Project.PICTURE));
    usedPictureIds.addAll(GlobList.of(repository.getAll(ProjectItem.TYPE)).getValueSet(ProjectItem.PICTURE));
    usedPictureIds.remove(null);
    repository.delete(Picture.TYPE, not(fieldIn(Picture.ID, usedPictureIds)));
  }
}