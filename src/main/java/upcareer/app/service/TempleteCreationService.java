package upcareer.app.service;

import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

import upcareer.app.model.Certificates;
import upcareer.app.model.Education;
import upcareer.app.model.Experience;
import upcareer.app.model.Languages;
import upcareer.app.payment.service.PaymentService;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.CoverLetterDataResponse;
import upcareer.app.response.CoverLetterResponse;
import upcareer.app.response.PdfResponse;

@SuppressWarnings("unused")
@Service
public class TempleteCreationService {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private UserDetailsService userDetailsService;

    private boolean isProductPurchased = false;

    private static final String CV_TEMPLATE_PATH = "templates/";

    public PdfResponse generateCV(String userId, GenerateCvRequest generateCvRequest,
                                  CoverLetterResponse coverLetterResponse, String type)
            throws IOException {
        byte[] cvData = null;
        byte[] coverLetterData = null;
        checkProductPurchased(userId, type);
        String cvTemplateFile = CV_TEMPLATE_PATH + generateCvRequest.getCvTempleteFile() + ".docx";
        String clTemplateFile = CV_TEMPLATE_PATH + "clTemplate.docx";
        
        try (
            InputStream fis = getClass().getClassLoader().getResourceAsStream(cvTemplateFile);
            XWPFDocument document = new XWPFDocument(fis);
            InputStream fis2 = getClass().getClassLoader().getResourceAsStream(clTemplateFile);
            XWPFDocument document2 = new XWPFDocument(fis2)) {

            fillTemplate(document2, "name", coverLetterResponse.getName());
            fillTemplate(document2, "title", coverLetterResponse.getTitle());
            fillTemplate(document2, "city", coverLetterResponse.getCity());
            fillTemplate(document2, "phone", coverLetterResponse.getPhone());
            fillTemplate(document2, "country", coverLetterResponse.getCountry());
            fillTemplate(document2, "description", coverLetterResponse.getDescription());
            fillTemplate(document2, "email", coverLetterResponse.getEmail());
            fillTemplate(document2, "LinkedIn", coverLetterResponse.getLinkedIn());

            fillTemplate(document, "name", generateCvRequest.getName());
            fillEducationsTemplate(document, "education", generateCvRequest.getEducation());
            fillTemplate(document, "city", generateCvRequest.getCity());
            fillTemplate(document, "phone", generateCvRequest.getPhone());
            if (generateCvRequest.getCvTempleteFile().equalsIgnoreCase("cvTemplate8"))
                fillTemplate(document, "skill", generateCvRequest.getSkill().toArray(new String[0]),
                        generateCvRequest.getCvTempleteFile());
            else
                fillTemplate(document, "skill", generateCvRequest.getSkill().toArray(new String[0]));
            fillTemplate(document, "course", generateCvRequest.getCourse().toArray(new String[0]));
            fillTemplate(document, "project", generateCvRequest.getProject().toArray(new String[0]));
            fillTemplate(document, "LinkedIn", generateCvRequest.getLinkedIn());
            fillTemplate(document, "country", generateCvRequest.getCountry());
            fillTemplate(document, "email", generateCvRequest.getEmail());
            fillTemplate(document, "title", generateCvRequest.getTitle());
            fillTemplate(document, "summary", generateCvRequest.getSummary());
            fillExperiencesTemplate(document, "experience", generateCvRequest.getExperiences());
            fillLanguagesTemplate(document, "language", generateCvRequest.getLanguages());
            fillCertificatesTemplate(document, "certification", generateCvRequest.getCertification());

            try (ByteArrayOutputStream cvOutStream = new ByteArrayOutputStream();
                    ByteArrayOutputStream coverLetterOutStream = new ByteArrayOutputStream()) {
                document.write(cvOutStream);
                document2.write(coverLetterOutStream);
                if (!isProductPurchased) {
                    cvData = processPdf(convertDocxToPdf(document));
                    coverLetterData = processPdf(convertDocxToPdf(document2));
                } else {
                    if (type.equals("pdf")) {
                        cvData = convertDocxToPdf(document);
                        coverLetterData = convertDocxToPdf(document2);
                    } else {
                        cvData = cvOutStream.toByteArray();
                        coverLetterData = coverLetterOutStream.toByteArray();
                    }
                }


            }

        } catch (IOException e) {
            System.out.println("error " + e.getMessage());
        }
        System.out.println("CV generation completed");
        
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, cvData,"cv");
        String base64= extractFirstCvPageAsImageBase64(cvData);

        return new PdfResponse(new byte[][]{cvData,coverLetterData},base64);
    }

    public CoverLetterDataResponse generateCoverLetter(String userId, CoverLetterResponse coverLetterResponse) throws IOException {
        String clTemplateFile = CV_TEMPLATE_PATH + "clTemplate.docx";
        byte[] coverLetterData = null;

        try (InputStream fis = getClass().getClassLoader().getResourceAsStream(clTemplateFile);
             XWPFDocument document = new XWPFDocument(fis);
             ByteArrayOutputStream outStream = new ByteArrayOutputStream()) {

            fillTemplate(document, "name", coverLetterResponse.getName());
            fillTemplate(document, "title", coverLetterResponse.getTitle());
            fillTemplate(document, "city", coverLetterResponse.getCity());
            fillTemplate(document, "phone", coverLetterResponse.getPhone());
            fillTemplate(document, "country", coverLetterResponse.getCountry());
            fillTemplate(document, "description", coverLetterResponse.getDescription());
            fillTemplate(document, "email", coverLetterResponse.getEmail());
            fillTemplate(document, "LinkedIn", coverLetterResponse.getLinkedIn());

            document.write(outStream);
            coverLetterData = outStream.toByteArray();
        } catch (IOException e) {
            System.out.println("error " + e.getMessage());
        }

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, coverLetterData, "coverletter");
        return new CoverLetterDataResponse(coverLetterData);
    }

    private void checkProductPurchased(String userId, String productKey) {
        ResponseEntity<Boolean> response = paymentService.checkProductStatus(userId, productKey);
        isProductPurchased = response.getBody();
    }

    public byte[][] createLinkedinCv(GenerateCvRequest generateCvRequest) {
        byte[] cvData = null;
        String resourcePath = CV_TEMPLATE_PATH + "linkedinTemplate2.docx";
        try (
            InputStream fis = getClass().getClassLoader().getResourceAsStream(resourcePath);
            XWPFDocument document = new XWPFDocument(fis)) {

            fillTemplate(document, "name", generateCvRequest.getName());
            fillEducationsTemplate(document, "education", generateCvRequest.getEducation());
            fillTemplate(document, "city", generateCvRequest.getCity());
            fillTemplate(document, "phone", generateCvRequest.getPhone());
            fillTemplate(document, "skill", generateCvRequest.getSkill().toArray(new String[0]));
            fillTemplate(document, "course", generateCvRequest.getCourse().toArray(new String[0]));
            fillTemplate(document, "project", generateCvRequest.getProject().toArray(new String[0]));
            fillTemplate(document, "LinkedIn", generateCvRequest.getLinkedIn());
            fillTemplate(document, "country", generateCvRequest.getCountry());
            fillTemplate(document, "email", generateCvRequest.getEmail());
            fillTemplate(document, "title", generateCvRequest.getTitle());
            fillTemplate(document, "summary", generateCvRequest.getSummary());
            fillExperiencesTemplate(document, "experience", generateCvRequest.getExperiences());
            fillLanguagesTemplate(document, "language", generateCvRequest.getLanguages());
            fillCertificatesTemplate(document, "certification", generateCvRequest.getCertification());

            try (ByteArrayOutputStream cvOutStream = new ByteArrayOutputStream();
                    ByteArrayOutputStream coverLetterOutStream = new ByteArrayOutputStream()) {
                document.write(cvOutStream);
                cvData = cvOutStream.toByteArray();
            }

        } catch (IOException e) {
            System.out.println("error " + e.getMessage());
        }
        System.out.println("CV generation completed");
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, cvData,"linkedin");
        return new byte[][] { cvData };
    }

    public byte[] convertDocxToPdf(XWPFDocument document) throws IOException {
        String tempDir = System.getProperty("java.io.tmpdir");
        String uniqueId = UUID.randomUUID().toString();
        Path docxPath = Path.of(tempDir, uniqueId + ".docx");
        Path pdfPath = Path.of(tempDir, uniqueId + ".pdf");

        try (OutputStream os = Files.newOutputStream(docxPath)) {
            document.write(os);
        }

        String os = System.getProperty("os.name").toLowerCase();
        String sofficePath;

        // Install LibreOffice and set the path to soffice executable
        if (os.contains("win")) {
            sofficePath = "C:\\Program Files\\LibreOffice\\program\\soffice.exe";
        } else {
            sofficePath = "libreoffice";
        }

        ProcessBuilder processBuilder = new ProcessBuilder(
                sofficePath,
                "--headless", "--convert-to", "pdf", "--outdir", tempDir, docxPath.toString());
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
                throw new IOException("LibreOffice conversion failed, check if LibreOffice is installed, error code: "
                        + process.exitValue());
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

    public byte[] processPdf(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes));
                ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream()) {

            List<BufferedImage> images = convertPdfToImages(document);
            createPdfFromImages(images, pdfOutputStream);

            return pdfOutputStream.toByteArray();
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
                    File tempFile = File.createTempFile("temp_image", ".png");
                    ImageIO.write(image, "png", tempFile);

                    PDImageXObject imageXObject = PDImageXObject.createFromFile(tempFile.getAbsolutePath(),
                            newDocument);

                    // --- Start of modification ---

                    // Get page dimensions
                    float pageWidth = page.getMediaBox().getWidth();
                    float pageHeight = page.getMediaBox().getHeight();

                    // Set a desired margin
                    float margin = 20;

                    // Calculate the available width and height for the image
                    float availableWidth = pageWidth - 2 * margin;
                    float availableHeight = pageHeight - 2 * margin;

                    // Calculate the scale to fit the image within the available space while maintaining aspect ratio
                    float scale = Math.min(availableWidth / imageXObject.getWidth(), availableHeight / imageXObject.getHeight());

                    // Calculate the new width and height of the scaled image
                    float scaledWidth = imageXObject.getWidth() * scale;
                    float scaledHeight = imageXObject.getHeight() * scale;

                    // Calculate the coordinates to center the image
                    float x = (pageWidth - scaledWidth) / 2;
                    float y = (pageHeight - scaledHeight) / 2;

                    contentStream.drawImage(imageXObject, x, y, scaledWidth, scaledHeight);

                    // --- End of modification ---

                    tempFile.delete();
                }
            }
            newDocument.save(outputStream);
        }
    }

    private void fillTemplate(XWPFDocument document, String placeholder, String value) {

        document.getParagraphs().forEach(paragraph -> {
            paragraph.getRuns().forEach(run -> {
                String runText = run.getText(0);

                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, value);

                    run.setText(updatedText, 0);
                }
            });
        });
    }

    private void fillTemplate(XWPFDocument document, String placeholder, String[] values) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            List<XWPFRun> runs = new ArrayList<>(paragraph.getRuns());
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);

                String runText = run.getText(0);
                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, "");
                    run.setText(updatedText, 0);
                    if (placeholder.equals("skill")) {
                        insertBulletPointsInThreeColumns(paragraph, values);
                    } else {
                        insertBulletPointsInParagraph(paragraph, document, values, i + 1);
                    }
                    break;
                }
            }
        }
    }

    private void fillTemplate(XWPFDocument document, String placeholder, String[] values, String FileName) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            List<XWPFRun> runs = new ArrayList<>(paragraph.getRuns());
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);

                String runText = run.getText(0);
                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, "");
                    run.setText(updatedText, 0);
                    if (placeholder.equals("skill")) {
                        if (FileName.equalsIgnoreCase("cvTemplate8"))
                            insertBulletPointsInParagraph2(paragraph, document, values, i + 1);
                        else
                            insertBulletPointsInThreeColumns(paragraph, values);
                    } else {
                        insertBulletPointsInParagraph(paragraph, document, values, i + 1);
                    }
                    break;
                }
            }
        }
    }

    private void insertBulletPointsInParagraph2(XWPFParagraph paragraph, XWPFDocument document, String[] values,
            int position) {
        for (String value : values) {
            XWPFRun bulletRun = paragraph.insertNewRun(position++);
            bulletRun.setText("● " + value + "  "); // Add a bullet point before each value
            bulletRun.setFontSize(10); // Set font size for consistency
        }
    }

    private void insertBulletPointsInThreeColumns(XWPFParagraph paragraph, String[] values) {
        int numRows = (int) Math.ceil(values.length / 3.0);
        for (int i = 0; i < numRows; i++) {
            XWPFRun runLeft = paragraph.createRun();
            runLeft.setText("● " + values[i]);
            runLeft.setFontSize(10);
            runLeft.addTab();
            runLeft.addTab();
            runLeft.addTab();
            runLeft.addTab();

            if (i + numRows < values.length) {
                XWPFRun runMiddle = paragraph.createRun();
                runMiddle.setText("● " + values[i + numRows]);
                runMiddle.setFontSize(10);
                runMiddle.addTab();
                runMiddle.addTab();
                runMiddle.addTab();
                runMiddle.addTab();
            }
            if (i + 2 * numRows < values.length) {
                XWPFRun runRight = paragraph.createRun();
                runRight.setText("● " + values[i + 2 * numRows]);
                runRight.setFontSize(10);
            }
            if (i < numRows - 1) {
                paragraph.createRun().addBreak();
            }
        }
    }

    private void insertBulletPointsInParagraph(XWPFParagraph paragraph, XWPFDocument document, String[] values,
            int insertPosition) {
        // XWPFNumbering numbering = document.getNumbering();
        // if (numbering == null) {
        // numbering = document.createNumbering();
        // }

        // BigInteger abstractNumID = createBulletAbstractNum(document, numbering);
        // BigInteger numId = numbering.addNum(abstractNumID);

        for (String value : values) {
            XWPFRun bulletRun = paragraph.insertNewRun(insertPosition++);
            bulletRun.setBold(false);
            bulletRun.setFontSize(10);
            bulletRun.setText("● " + value);
            bulletRun.addBreak();
        }
    }

    // private BigInteger createBulletAbstractNum(XWPFDocument document,
    // XWPFNumbering numbering) {
    // CTAbstractNum abstractNum = CTAbstractNum.Factory.newInstance();
    // abstractNum.setAbstractNumId(BigInteger.valueOf(0)); // Use 0 as the ID

    // CTLvl level = abstractNum.addNewLvl();
    // level.setIlvl(BigInteger.valueOf(0)); // Level 0 for bullet points
    // level.addNewNumFmt().setVal(STNumberFormat.BULLET); // Define bullet format
    // level.addNewLvlText().setVal("•"); // Use bullet symbol
    // level.addNewStart().setVal(BigInteger.valueOf(1)); // Start at 1

    // XWPFAbstractNum xwpfAbstractNum = new XWPFAbstractNum(abstractNum);
    // return numbering.addAbstractNum(xwpfAbstractNum); // Return the abstract
    // numbering ID
    // }
    private void fillEducationsTemplate(XWPFDocument document, String placeholder,
            List<Education> educations) {

        for (XWPFParagraph paragraph : document.getParagraphs()) {
            List<XWPFRun> runs = new ArrayList<>(paragraph.getRuns());
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);

                String runText = run.getText(0);
                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, "");
                    run.setText(updatedText, 0);
                    insertEducationsInParagraph(paragraph, educations, i + 1);
                    break;
                }
            }
        }
    }

    private void insertEducationsInParagraph(XWPFParagraph paragraph, List<Education> educations,
            int insertPosition) {
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBetween(1.5);

        CTTabStop tabStop = paragraph.getCTP().getPPr().addNewTabs().addNewTab();
        tabStop.setVal(STTabJc.RIGHT);
        tabStop.setPos(BigInteger.valueOf(9000));

        for (Education education : educations) {
            XWPFRun titleRun = paragraph.insertNewRun(insertPosition++);

            titleRun.setFontSize(10);
            titleRun.setBold(true);
            titleRun.setText(
                    education.getDegree() + "'s Degree in " + education.getMajor() + " " + education.getGrade());

            titleRun.addTab();

            XWPFRun dateRun = paragraph.insertNewRun(insertPosition++);
            dateRun.setFontSize(10);

            dateRun.setText(education.getStartDate());
            titleRun.addBreak();

            XWPFRun universityRun = paragraph.insertNewRun(insertPosition++);

            universityRun.setFontSize(10);
            universityRun.setItalic(true);
            universityRun.setText(education.getUniversity());
            universityRun.addBreak();
        }
    }

    private void fillExperiencesTemplate(XWPFDocument document, String placeholder,
            List<Experience> experiences) {

        for (XWPFParagraph paragraph : document.getParagraphs()) {
            List<XWPFRun> runs = new ArrayList<>(paragraph.getRuns());
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);

                String runText = run.getText(0);
                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, "");
                    run.setText(updatedText, 0);
                    insertExperiencesInParagraph(paragraph, experiences, i + 1);
                    break;
                }
            }
        }
    }

    private void insertExperiencesInParagraph(XWPFParagraph paragraph, List<Experience> experiences,
            int insertPosition) {
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBetween(1.5);
        for (Experience experience : experiences) {
            XWPFRun titleRun = paragraph.insertNewRun(insertPosition++);

            titleRun.setFontSize(11);
            titleRun.setBold(true);
            titleRun.setText(experience.getTitle() + "\t");

            CTTabStop tabStop = paragraph.getCTP().getPPr().addNewTabs().addNewTab();
            tabStop.setVal(STTabJc.RIGHT);
            tabStop.setPos(BigInteger.valueOf(10500));

            XWPFRun durationRun = paragraph.insertNewRun(insertPosition++);

            durationRun.setFontSize(8);
            durationRun.setBold(true);
            durationRun.setText(experience.getStartDate() + " - " + experience.getEndDate());
            durationRun.addBreak();

            XWPFRun companyRun = paragraph.insertNewRun(insertPosition++);

            companyRun.setFontSize(10);
            companyRun.setItalic(true);
            companyRun.setText(experience.getCompany());
            companyRun.addBreak();

            XWPFRun descriptionRun = paragraph.insertNewRun(insertPosition++);

            descriptionRun.setFontSize(9);
            descriptionRun.setText("● " + experience.getObjective());
            descriptionRun.addBreak();
        }
    }

    private void fillLanguagesTemplate(XWPFDocument document, String placeholder, List<Languages> languages) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            List<XWPFRun> runs = new ArrayList<>(paragraph.getRuns());
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);

                String runText = run.getText(0);
                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, "");
                    run.setText(updatedText, 0);
                    insertLanguagesInParagraph(paragraph, languages, i + 1);
                    break;
                }
            }
        }
    }

    private void insertLanguagesInParagraph(XWPFParagraph paragraph, List<Languages> languages,
            int insertPosition) {
        for (Languages language : languages) {
            paragraph.setSpacingBetween(1.3);
            XWPFRun languageNameRun = paragraph.insertNewRun(insertPosition++);

            languageNameRun.setFontSize(10);
            languageNameRun.setBold(true);
            languageNameRun.setText("● " + language.getName() + ": ");
            XWPFRun languageLevelRun = paragraph.insertNewRun(insertPosition++);

            languageLevelRun.setFontSize(10);
            languageLevelRun.setBold(false);
            languageLevelRun.setText(language.getLevel());
            languageLevelRun.addBreak();

        }
    }

    private void fillCertificatesTemplate(XWPFDocument document, String placeholder,
            List<Certificates> certificates) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            List<XWPFRun> runs = new ArrayList<>(paragraph.getRuns());
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);

                String runText = run.getText(0);
                if (runText != null && runText.contains(placeholder)) {
                    String updatedText = runText.replace(placeholder, "");
                    run.setText(updatedText, 0);
                    insertCertificatesInParagraph(paragraph, certificates, i + 1);
                    break;
                }
            }
        }
    }

    private void insertCertificatesInParagraph(XWPFParagraph paragraph, List<Certificates> certificates,
            int insertPosition) {
        for (Certificates certificate : certificates) {
            paragraph.setSpacingBetween(1.3);
            XWPFRun certificatesRun = paragraph.insertNewRun(insertPosition++);

            certificatesRun.setFontSize(10);
            certificatesRun.setBold(true);
            certificatesRun.setFontFamily("Arial");
            certificatesRun.setText("● " + certificate.getName() + " | " + certificate.getOrganization() + " | "
                    + certificate.getDate());
            certificatesRun.addBreak();

        }
    }

    public String extractFirstCvPageAsImageBase64(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            PDFRenderer pdfRenderer = new PDFRenderer(document);
            if (document.getNumberOfPages() > 0) {
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(0, 300, ImageType.RGB);
                ImageIO.write(bufferedImage, "png", baos);
            }

            byte[] imageBytes = baos.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes); // <-- encode to Base64 string
        }
    }
}