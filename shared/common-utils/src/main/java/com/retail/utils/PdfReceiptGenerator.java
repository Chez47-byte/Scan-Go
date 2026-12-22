package com.retail.utils;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.retail.common.domain.dto.ReceiptDto;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class PdfReceiptGenerator {
  private static final DateTimeFormatter IST = DateTimeFormatter.ofPattern("dd-MM-yyyy  hh:mm a")
      .withZone(ZoneId.of("Asia/Kolkata"));
  private static final NumberFormat INR = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));

  public byte[] generateReceipt(ReceiptDto receipt) {
    try {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      PdfDocument pdf = new PdfDocument(new PdfWriter(out));
      Document doc = new Document(pdf, PageSize.A5);
      doc.setMargins(42.5f, 42.5f, 42.5f, 42.5f);
      doc.add(new Paragraph("TRENDS / ZUDIO").setBold().setFontSize(16).setTextAlignment(TextAlignment.CENTER));
      divider(doc, 0.7f);
      doc.add(new Paragraph("Date: " + IST.format(receipt.paidAt()) + "    Order ID: " + receipt.shortOrderId()));
      doc.add(new Paragraph("Customer: " + receipt.shortCustomerId()));
      divider(doc, 0.7f);

      Table table = new Table(UnitValue.createPercentArray(new float[] {35, 18, 22, 25})).useAllAvailableWidth();
      header(table, "Item Name"); header(table, "Orig. Price"); header(table, "Discount"); header(table, "Final Price");
      int index = 0;
      for (var row : receipt.bill().items()) {
        DeviceRgb bg = index++ % 2 == 0 ? new DeviceRgb(255, 255, 255) : new DeviceRgb(250, 250, 250);
        table.addCell(cell(truncate(row.productName()), bg));
        table.addCell(cell(INR.format(row.originalPrice()), bg));
        table.addCell(cell(INR.format(row.discountAmount()) + " (" + row.discountPercent() + "%)", bg));
        table.addCell(cell(INR.format(row.finalPrice()), bg));
      }
      doc.add(table);
      divider(doc, 0.7f);
      doc.add(new Paragraph("TOTAL ITEMS: " + receipt.bill().totalItems()).setTextAlignment(TextAlignment.RIGHT));
      doc.add(new Paragraph("Gross Cart Total : " + INR.format(receipt.bill().grossCartTotal())).setTextAlignment(TextAlignment.RIGHT));
      doc.add(new Paragraph("Total Promo Savings : - " + INR.format(receipt.bill().totalPromoSavings())).setTextAlignment(TextAlignment.RIGHT));
      doc.add(new Paragraph("GST (18%) : " + INR.format(receipt.bill().gst())).setTextAlignment(TextAlignment.RIGHT));
      divider(doc, 1.4f);
      doc.add(new Paragraph("GRAND FINAL TOTAL : " + INR.format(receipt.bill().grandFinalTotal()))
          .setBold().setFontSize(12).setBackgroundColor(new DeviceRgb(255, 253, 231)).setTextAlignment(TextAlignment.RIGHT));
      doc.add(new Paragraph("\nEXIT SECURITY QR CODE").setTextAlignment(TextAlignment.CENTER).setBold());
      Image qr = new Image(ImageDataFactory.create(QrCodeUtil.generateQrPng(receipt.exitQrPayload(), 400)));
      qr.setWidth(300).setHeight(300).setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.CENTER);
      doc.add(qr);
      doc.add(new Paragraph("Present to store staff at exit").setItalic().setFontSize(9).setTextAlignment(TextAlignment.CENTER));
      doc.add(new Paragraph("Thank you for shopping at Trends/Zudio!").setItalic().setFontSize(8).setTextAlignment(TextAlignment.CENTER));
      doc.close();
      return out.toByteArray();
    } catch (Exception ex) {
      throw new IllegalStateException("Unable to generate PDF receipt", ex);
    }
  }

  private void divider(Document doc, float width) {
    doc.add(new Paragraph("").setBorderBottom(new SolidBorder(ColorConstants.GRAY, width)).setMarginBottom(8));
  }

  private void header(Table table, String value) {
    table.addHeaderCell(new Cell().add(new Paragraph(value).setBold().setFontSize(10)).setBackgroundColor(new DeviceRgb(245, 245, 245)));
  }

  private Cell cell(String value, DeviceRgb bg) {
    return new Cell().add(new Paragraph(value).setFontSize(10)).setBackgroundColor(bg);
  }

  private String truncate(String name) {
    return name == null || name.length() <= 25 ? name : name.substring(0, 22) + "...";
  }
}
