package org.globsframework.remote;

import org.globsframework.model.*;
import org.globsframework.support.SerializedDates;
import org.globsframework.utils.Dates;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.*;
import org.globsframework.core.model.utils.ChangeVisitor;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.util.Date;

public class SerializedRemoteAccess {

  public byte[] apply(ChangeSet changeSet) {
    SerializedByteArrayOutput output = new SerializedByteArrayOutput();
    GlobChangeVisitorSerializer globChangeVisitorSerializer = new GlobChangeVisitorSerializer(output.getOutput());
    changeSet.safeAccept(globChangeVisitorSerializer);
    globChangeVisitorSerializer.complete();
    return output.toByteArray();
  }

  public static ChangeVisitor getChangeVisitor(SerializedOutput outputStream) {
    return new GlobChangeVisitorSerializer(outputStream);
  }

  private static class GlobChangeVisitorSerializer implements ChangeVisitor, FieldVisitor {
    private final SerializedOutput output;
    private Object value;

    public GlobChangeVisitorSerializer(SerializedOutput output) {
      this.output = output;
    }

    public void visitCreation(Key key, FieldValues values) throws Exception {
      output.writeByte(RemoteExecutor.TAG.CREATE.getId());
      output.writeUtf8String(key.getGlobType().getName());
      writeKey(key);
      for (Field field : key.getGlobType().getFields()) {
        value = null;
        if (values.contains(field)) {
          value = values.getValue(field);
        }
        if (!key.contains(field)) {
          field.safeVisit(GlobChangeVisitorSerializer.this);
        }
      }
    }

    public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
      output.writeByte(RemoteExecutor.TAG.UPDATE.getId());
      output.writeUtf8String(key.getGlobType().getName());
      writeKey(key);
      output.write(values.size());
      values.apply(new FieldValues.Functor() {
        public void process(Field field, Object value) throws Exception {
          output.write(field.getIndex());
          GlobChangeVisitorSerializer.this.value = value;
          field.safeVisit(GlobChangeVisitorSerializer.this);
        }
      });
    }

    public void visitDeletion(Key key, FieldValues values) throws Exception {
      output.writeByte(RemoteExecutor.TAG.DELETE.getId());
      output.writeUtf8String(key.getGlobType().getName());
      writeKey(key);
    }

    private void writeKey(Key key) {
      Field[] list = key.getGlobType().getKeyFields();
      output.write(list.length);
      for (Field field : list) {
        output.write(field.getIndex());
        value = key.getValue(field);
        field.safeVisit(this);
      }
    }

    public void visitInteger(IntegerField field) throws Exception {
      output.writeInteger((Integer)value);
    }

    public void visitDouble(DoubleField field) throws Exception {
      output.writeDouble((Double)value);
    }

    public void visitString(StringField field) throws Exception {
      output.writeUtf8String((String)value);
    }

    public void visitDate(DateField field) throws Exception {
      SerializedDates.writeDate(output, Dates.toDate((java.time.LocalDate)value));
    }

    public void visitBoolean(BooleanField field) throws Exception {
      output.writeBoolean((Boolean)value);
    }

    public void visitDateTime(DateTimeField field) throws Exception {
      SerializedDates.writeDate(output, Dates.toDate((java.time.ZonedDateTime)value));
    }

    public void visitBytes(BytesField field) throws Exception {
      output.writeBytes((byte[])value);
    }

    public void visitLong(LongField field) throws Exception {
      output.writeLong((Long)value);
    }

    public void visitLink(LinkField field) throws Exception {
      visitInteger(field);
    }

    public void complete() {
      output.writeByte(RemoteExecutor.TAG.NO_MORE.getId());
    }
  }
}
