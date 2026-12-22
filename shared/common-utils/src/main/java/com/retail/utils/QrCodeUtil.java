package com.retail.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;

public final class QrCodeUtil {
  private QrCodeUtil() {}

  public static byte[] generateQrPng(String payload, int size) {
    try {
      QRCodeWriter writer = new QRCodeWriter();
      BitMatrix matrix = writer.encode(payload, BarcodeFormat.QR_CODE, size, size);
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      MatrixToImageWriter.writeToStream(matrix, "PNG", out);
      return out.toByteArray();
    } catch (Exception ex) {
      throw new IllegalStateException("Unable to generate QR code", ex);
    }
  }
}
