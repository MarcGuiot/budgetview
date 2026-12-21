package org.globsframework.support.xml;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.links.DirectSingleLink;
import org.globsframework.support.FieldLinks;
import org.globsframework.core.metamodel.utils.GlobTypeUtils;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.utils.exceptions.ResourceAccessFailed;
import org.saxstack.utils.XmlUtils;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.List;

public class XmlGlobWriter {
  private FieldConverter fieldConverter = new FieldConverter();
  private GlobList globsToWrite;
  private GlobList writtenGlobs = new GlobList();
  private GlobRepository repository;
  private Writer writer;

  public static void write(List<Glob> globs, GlobRepository repository, Writer writer) throws ResourceAccessFailed {
    XmlGlobWriter xmlWriter = new XmlGlobWriter(globs, repository, writer);
    xmlWriter.doWrite();
  }

  public static void write(List<Glob> globs, GlobRepository repository, OutputStream stream) throws ResourceAccessFailed {
    OutputStreamWriter outputStreamWriter = new OutputStreamWriter(stream);
    write(globs, repository, outputStreamWriter);
    try {
      outputStreamWriter.flush();
    }
    catch (IOException e) {
      throw new ResourceAccessFailed(e);
    }
  }

  private XmlGlobWriter(List<Glob> globs, GlobRepository repository, Writer writer) {
    this.globsToWrite = new GlobList(globs);
    this.repository = repository;
    this.writer = writer;
  }

  private void doWrite() {
    try {
      writer.write("<globs>");
      for (Glob glob : globsToWrite) {
        writeGlob(glob);
      }
      writer.write("</globs>");
    }
    catch (IOException e) {
      throw new ResourceAccessFailed(e);
    }
  }

  private void writeGlob(Glob glob) throws IOException {
    if (writtenGlobs.contains(glob)) {
      return;
    }
    writtenGlobs.add(glob);
    writer.write("<");
    writer.write(glob.getType().getName());
    writeFields(glob, writer);
    writeLinks(glob, repository, writer);
    List<Glob> children = getChildren(glob, repository);
    if (children.isEmpty()) {
      writer.write("/>");
    }
    else {
      writer.write(">");
      for (Glob child : children) {
        writeGlob(child);
      }
      writer.write("</");
      writer.write(glob.getType().getName());
      writer.write(">");
    }
    writer.write(Strings.LINE_SEPARATOR);
  }

  private static List<Glob> getChildren(final Glob target, final GlobRepository repository) {
    Link[] inLinks = FieldLinks.getInboundLinks(target.getType());
    GlobList children = new GlobList();
    for (Link link : inLinks) {
      if (link.isContainment()) {
        GlobList list = GlobList.of(repository.findLinkedTo(target, link));
        children.addAll(list);
      }
    }
    return children;
  }

  private void writeFields(Glob glob, Writer writer) throws IOException {
    for (Field field : glob.getType().getFields()) {
      Object value = glob.getValue(field);
      if (value == null) {
        continue;
      }
      writeFieldValue(writer, field, value);
    }
  }

  private void writeFieldValue(Writer writer, Field field, Object value) throws IOException {
    writeAttribute(writer, field.getName(), fieldConverter.toString(field, value));
  }

  private static void writeAttribute(Writer writer,
                                     String attributeName,
                                     Object attributeValue) throws IOException {
    writer.write(" ");
    writer.write(attributeName);
    writer.write("=\"");
    writer.write(XmlUtils.convertEntities(Strings.toString(attributeValue)));
    writer.write("\"");
  }

  private static void writeLinks(final Glob glob, final GlobRepository repository, final Writer writer) throws IOException {
    for (Link link : FieldLinks.getOutboundLinks(glob.getType())) {
      Glob target = repository.findLinkTarget(glob, link);
      if (target != null) {
        Field namingField = GlobTypeUtils.findNamingField(link.getTargetType());
        if (namingField == null) {
          return;
        }

        Object value = target.getValue(namingField);
        if (value == null) {
          return;
        }
        try {
          writeAttribute(writer, getLinkName(link, namingField), value);
        }
        catch (IOException e) {
          throw new ResourceAccessFailed(e);
        }
      }
    }
  }

  private static String getLinkName(Link link, Field targetNamingField) {
    if (link instanceof DirectSingleLink) {
      return ((DirectSingleLink)link).getSourceField().getName() + Strings.capitalize(targetNamingField.getName());
    }
    return link.getName();
  }
}
