package upcareer.app.service;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class PdfConversionService {

    public byte[] convertDocxToPdf(XWPFDocument document) throws IOException {
        String tempDir = System.getProperty("java.io.tmpdir");
        String uniqueId = UUID.randomUUID().toString();
        Path docxPath = Path.of(tempDir, uniqueId + ".docx");
        Path pdfPath = Path.of(tempDir, uniqueId + ".pdf");

        try (OutputStream os = Files.newOutputStream(docxPath)) {
            document.write(os);
        }

        String osName = System.getProperty("os.name").toLowerCase();
        String sofficePath = osName.contains("win") ? "C:\\Program Files\\LibreOffice\\program\\soffice.exe" : "libreoffice";

        ProcessBuilder processBuilder = new ProcessBuilder(
                sofficePath, "--headless", "--convert-to", "pdf", "--outdir", tempDir, docxPath.toString());
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        try {
            if (process.waitFor() != 0) {
                throw new IOException("LibreOffice conversion failed, error code: " + process.exitValue());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Conversion process was interrupted", e);
        }

        byte[] pdfBytes = Files.readAllBytes(pdfPath);
        Files.deleteIfExists(docxPath);
        Files.deleteIfExists(pdfPath);
        return pdfBytes;
    }

    public byte[] processPdfForWatermark(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes));
             ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream()) {
            List<BufferedImage> images = convertPdfToImages(document);
            createPdfFromImages(images, pdfOutputStream);
            return pdfOutputStream.toByteArray();
        }
    }

    public String extractFirstPageAsImageBase64(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            if (document.getNumberOfPages() > 0) {
                PDFRenderer pdfRenderer = new PDFRenderer(document);
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(0, 300, ImageType.RGB);
                ImageIO.write(bufferedImage, "png", baos);
            }
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }

    private List<BufferedImage> convertPdfToImages(PDDocument document) throws IOException {
        List<BufferedImage> imageList = new ArrayList<>();
        PDFRenderer pdfRenderer = new PDFRenderer(document);
        for (int i = 0; i < document.getNumberOfPages(); i++) {
            BufferedImage image = pdfRenderer.renderImageWithDPI(i, 300, ImageType.RGB);
            imageList.add(image);
        }
        return imageList;
    }

    private void createPdfFromImages(List<BufferedImage> images, OutputStream outputStream) throws IOException {
        try (PDDocument newDocument = new PDDocument()) {
            for (BufferedImage image : images) {
                PDPage page = new PDPage();
                newDocument.addPage(page);

                try (PDPageContentStream contentStream = new PDPageContentStream(newDocument, page)) {
                    // This temp file approach is necessary for some versions of PDFBox
                    File tempFile = File.createTempFile("temp_image", ".png");
                    ImageIO.write(image, "png", tempFile);
                    PDImageXObject imageXObject = PDImageXObject.createFromFile(tempFile.getAbsolutePath(), newDocument);

                    float pageWidth = page.getMediaBox().getWidth();
                    float pageHeight = page.getMediaBox().getHeight();
                    float margin = 20;
                    float availableWidth = pageWidth - 2 * margin;
                    float availableHeight = pageHeight - 2 * margin;

                    float scale = Math.min(availableWidth / imageXObject.getWidth(), availableHeight / imageXObject.getHeight());
                    float scaledWidth = imageXObject.getWidth() * scale;
                    float scaledHeight = imageXObject.getHeight() * scale;

                    float x = (pageWidth - scaledWidth) / 2;
                    float y = (pageHeight - scaledHeight) / 2;

                    contentStream.drawImage(imageXObject, x, y, scaledWidth, scaledHeight);
                    tempFile.delete();
                }
            }
            newDocument.save(outputStream);
        }
    }
}