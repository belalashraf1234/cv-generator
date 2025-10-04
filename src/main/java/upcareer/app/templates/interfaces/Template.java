package upcareer.app.templates.interfaces;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.pdfbox.pdmodel.PDDocument;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.CoverLetterDataResponse;
import upcareer.app.response.CoverLetterResponse;
import upcareer.app.response.PdfResponse;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public interface Template {

    // --- Core Service Methods ---
    PdfResponse generateCV(String userId, GenerateCvRequest generateCvRequest,
                           CoverLetterResponse coverLetterResponse, String type) throws IOException;

    CoverLetterDataResponse generateCoverLetter(String userId, CoverLetterResponse coverLetterResponse) throws IOException;

    byte[][] createLinkedinCv(GenerateCvRequest generateCvRequest) throws IOException;


    // --- Utility & Helper Methods ---
    void checkProductPurchased(String userId, String productKey);

    byte[] convertDocxToPdf(XWPFDocument document) throws IOException;

    byte[] processPdf(byte[] pdfBytes) throws IOException;

    List<BufferedImage> convertPdfToImages(PDDocument document) throws IOException;

    void createPdfFromImages(List<BufferedImage> images, OutputStream outputStream) throws IOException;

    String extractFirstCvPageAsImageBase64(byte[] pdfBytes) throws IOException;

    void fillTemplate(XWPFDocument document, String placeholder, String value);
}