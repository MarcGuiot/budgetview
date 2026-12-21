package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.FieldLinks;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BytesField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.exceptions.InvalidFormat;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.core.utils.exceptions.OperationFailed;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public class Picture {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static BytesField IMAGE_DATA;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("picture");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    IMAGE_DATA = builder.declareBytesField("imageData", Required.UNIQUE_GLOB);
    TYPE = builder.build();
  }

  public static void setIcon(org.globsframework.core.model.Key key, IntegerField link, GlobRepository repository, Image image, Dimension maxSize) throws InvalidFormat {
    byte[] bytes = getScaledImageAsBytes(image, maxSize);
    doSetLink(key, link, repository, bytes);
  }

  public static void setIcon(org.globsframework.core.model.Key key, IntegerField link, GlobRepository repository, String path, Dimension maxSize) throws InvalidFormat {
    byte[] bytes = getScaledImageAsBytes(path, maxSize);
    doSetLink(key, link, repository, bytes);
  }

  public static ImageIcon toGrayscale(ImageIcon imageIcon) {

    BufferedImage bufferedImage = new BufferedImage(imageIcon.getIconWidth(),
                                                    imageIcon.getIconHeight(),
                                                    BufferedImage.TYPE_INT_RGB);
    Graphics g = bufferedImage.createGraphics();
    g.drawImage(imageIcon.getImage(), 0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), Color.WHITE, null);
    g.dispose();
    ColorConvertOp grayscale =
      new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null);
    grayscale.filter(bufferedImage, bufferedImage);
    return new ImageIcon(bufferedImage);
  }

  private static void doSetLink(org.globsframework.core.model.Key key, IntegerField link, GlobRepository repository, byte[] bytes) {
    repository.startChangeSet();
    try {
      Glob picture = repository.create(Picture.TYPE, FieldValue.value(Picture.IMAGE_DATA, bytes));
      repository.update(key, link, picture.get(Picture.ID));
    }
    finally {
      repository.completeChangeSet();
    }
  }

  public static ImageIcon getIcon(Glob glob, IntegerField link, GlobRepository repository, Dimension maxSize) {
    if ((glob == null) || (maxSize.width == 0) || (maxSize.height == 0)) {
      return null;
    }
    Glob picture = repository.findLinkTarget(glob, FieldLinks.find(link));
    if (picture == null) {
      Integer pictureId = glob.get(link);
      if (pictureId != null) {
        throw new ItemNotFound("Could not find picture '" + pictureId + "' for: " + glob);
      }
      return null;
    }

    byte[] imageData = picture.get(IMAGE_DATA);
    if (imageData == null) {
      Integer pictureId = glob.get(link);
      throw new ItemNotFound("No image data found for picture '" + pictureId + "' for: " + glob);
    }
    ImageIcon imageIcon = new ImageIcon(imageData);
    return new ImageIcon(resize(imageIcon.getImage(), maxSize));
  }

  private static byte[] getScaledImageAsBytes(String path, Dimension maxSize) throws InvalidFormat {
    ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
    try {
      BufferedImage bufferedImage = ImageIO.read(new File(path));
      ImageIcon resized = new ImageIcon(resize(bufferedImage, maxSize));

      BufferedImage resizedBufferedImage = toBufferedImage(resized);

      ImageIO.write(resizedBufferedImage, "png", byteArrayOut);
    }
    catch (IOException e) {
      throw new OperationFailed(e);
    }
    catch (Exception e) {
      throw new InvalidFormat(e);
    }
    return byteArrayOut.toByteArray();
  }

  private static byte[] getScaledImageAsBytes(Image image, Dimension maxSize) throws InvalidFormat {
    ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
    try {
      ImageIcon resized = new ImageIcon(resize(image, maxSize));

      BufferedImage resizedBufferedImage = toBufferedImage(resized);

      ImageIO.write(resizedBufferedImage, "png", byteArrayOut);
    }
    catch (IOException e) {
      throw new OperationFailed(e);
    }
    catch (Exception e) {
      throw new InvalidFormat(e);
    }
    return byteArrayOut.toByteArray();
  }

  public static BufferedImage toBufferedImage(ImageIcon icon) {
    BufferedImage bufferedImage = new BufferedImage(icon.getIconWidth(),
                                                    icon.getIconHeight(),
                                                    BufferedImage.TYPE_INT_RGB);
    Graphics g = bufferedImage.createGraphics();
    g.drawImage(icon.getImage(), 0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), Color.WHITE, null);
    g.dispose();

    return bufferedImage;
  }

  public static ImageIcon toImageIcon(Icon icon) {
    if (icon instanceof ImageIcon) {
      return (ImageIcon)icon;
    }
    else {
      int w = icon.getIconWidth();
      int h = icon.getIconHeight();
      GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
      GraphicsDevice gd = ge.getDefaultScreenDevice();
      GraphicsConfiguration gc = gd.getDefaultConfiguration();
      BufferedImage image = gc.createCompatibleImage(w, h);
      Graphics2D g = image.createGraphics();
      icon.paintIcon(null, g, 0, 0);
      g.dispose();
      return new ImageIcon(image);
    }
  }

  private static Image resize(Image image, Dimension maxSize) {
    if ((maxSize.width == 0) || (maxSize.height == 0)) {
      return new ImageIcon().getImage();
    }
    float xScale = (float)maxSize.width / (float)image.getWidth(null);
    float yScale = (float)maxSize.height / (float)image.getHeight(null);
    float minScale = Math.min(xScale, yScale);
    if (minScale < 1.0) {
      return image.getScaledInstance((int)(image.getWidth(null) * minScale),
                                     (int)(image.getHeight(null) * minScale),
                                     Image.SCALE_SMOOTH);
    }
    return image;
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeBytes(values.get(IMAGE_DATA));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(IMAGE_DATA, input.readBytes());
    }
  }
}
