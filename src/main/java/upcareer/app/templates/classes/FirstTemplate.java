package upcareer.app.templates.classes;

import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import upcareer.app.model.*;
import upcareer.app.payment.service.PaymentService;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.CoverLetterDataResponse;
import upcareer.app.response.CoverLetterResponse;
import upcareer.app.response.PdfResponse;
import upcareer.app.service.UserDetailsService;
import upcareer.app.templates.interfaces.Template;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service("cvTemplate")
public class FirstTemplate implements Template {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private UserDetailsService userDetailsService;

    private boolean isProductPurchased = false;

    private static final String CV_TEMPLATE_PATH = "templates/";

    @Override
    public PdfResponse generateCV(String userId, GenerateCvRequest generateCvRequest,
                                  CoverLetterResponse coverLetterResponse, String type) throws IOException {

            checkProductPurchased(userId, type);

        // Generate Cover Letter Data
        byte[] coverLetterData = generateCoverLetterData(coverLetterResponse);

        // --- Programmatic CV Generation for Professional Layout ---
        byte[] cvDataDocx;
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Set Page Margins
            CTSectPr sectPr = doc.getDocument().getBody().addNewSectPr();
            CTPageMar pageMar = sectPr.addNewPgMar();
            pageMar.setLeft(BigInteger.valueOf(720L)); // 0.5 inch
            pageMar.setRight(BigInteger.valueOf(720L));
            pageMar.setTop(BigInteger.valueOf(720L));
            pageMar.setBottom(BigInteger.valueOf(720L));

            // Build each section of the CV sequentially
            createHeader(doc, generateCvRequest);
            createSummarySection(doc, generateCvRequest);
            createCoreCompetenciesSection(doc, generateCvRequest);
            createAchievementsSection(doc, generateCvRequest);
            createExperienceSection(doc, generateCvRequest);
            createProjectsSection(doc, generateCvRequest);
            createEducationSection(doc, generateCvRequest);
            createCertificationsSection(doc, generateCvRequest);


            doc.write(out);
            cvDataDocx = out.toByteArray();
        }

        // --- Handle PDF Conversion and Final Output ---
        byte[] finalCvData;
        if ("pdf".equals(type) && isProductPurchased) {
            try (XWPFDocument docToConvert = new XWPFDocument(new ByteArrayInputStream(cvDataDocx))) {
                finalCvData = convertDocxToPdf(docToConvert);
            }
        } else if (!isProductPurchased) { // Free tier always gets a processed (watermarked/imaged) PDF
            try (XWPFDocument docToConvert = new XWPFDocument(new ByteArrayInputStream(cvDataDocx))) {
                byte[] pdfBytes = convertDocxToPdf(docToConvert);
                finalCvData = processPdf(pdfBytes);
            }
        } else { // Purchased tier requesting DOCX
            finalCvData = cvDataDocx;
        }

        // --- Save and Create Response ---
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, finalCvData, "cv");
        String base64 = extractFirstCvPageAsImageBase64(finalCvData);

        return new PdfResponse(new byte[][]{finalCvData, coverLetterData}, base64);
    }

    private byte[] generateCoverLetterData(CoverLetterResponse coverLetterResponse) throws IOException {
        String clTemplateFile = CV_TEMPLATE_PATH + "clTemplate.docx";
        try (InputStream fis = getClass().getClassLoader().getResourceAsStream(clTemplateFile);
             XWPFDocument document = (fis != null) ? new XWPFDocument(fis) : new XWPFDocument();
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
            return outStream.toByteArray();
        }
    }

    @Override
    public CoverLetterDataResponse generateCoverLetter(String userId, CoverLetterResponse coverLetterResponse) throws IOException {
        byte[] coverLetterData = generateCoverLetterData(coverLetterResponse);
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, coverLetterData, "coverletter");
        return new CoverLetterDataResponse(coverLetterData);
    }

    @Override
    public void checkProductPurchased(String userId, String productKey) {
        ResponseEntity<Boolean> response = paymentService.checkProductStatus(userId, productKey);
        isProductPurchased = response.getBody() != null && response.getBody();
    }

    @Override
    public byte[][] createLinkedinCv(GenerateCvRequest generateCvRequest) throws IOException {
        byte[] cvData;
        String resourcePath = CV_TEMPLATE_PATH + "linkedinTemplate2.docx";
        try (
                InputStream fis = getClass().getClassLoader().getResourceAsStream(resourcePath);
                XWPFDocument document = (fis != null) ? new XWPFDocument(fis) : new XWPFDocument()) {

            fillTemplate(document, "name", generateCvRequest.getName());
            fillTemplate(document, "title", generateCvRequest.getTitle());
            fillTemplate(document, "city", generateCvRequest.getCity());
            // This method continues to use the placeholder strategy
            // ... add other fillTemplate calls as needed for this specific template

            try (ByteArrayOutputStream cvOutStream = new ByteArrayOutputStream()) {
                document.write(cvOutStream);
                cvData = cvOutStream.toByteArray();
            }
        }
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, cvData, "linkedin");
        return new byte[][]{cvData};
    }

    // --- Helper Methods to Build the Professional CV Layout ---

    private void createHeader(XWPFDocument doc, GenerateCvRequest request) {
        XWPFParagraph nameParagraph = doc.createParagraph();
        nameParagraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun nameRun = nameParagraph.createRun();
        nameRun.setText(request.getName().toUpperCase());
        nameRun.setBold(true);
        nameRun.setFontSize(22);
        nameRun.setColor("2E75B5");
        nameRun.setFontFamily("Calibri");

        XWPFParagraph titleParagraph = doc.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(request.getTitle());
        titleRun.setFontSize(12);
        titleRun.setColor("000000");
        titleRun.setFontFamily("Calibri");

        XWPFParagraph contactParagraph = doc.createParagraph();
        contactParagraph.setAlignment(ParagraphAlignment.CENTER);
        String contactInfo = String.join(" | ",
                request.getCity() + ", " + request.getCountry(),
                request.getEmail(),
                request.getPhone(),
                request.getLinkedIn());
        XWPFRun contactRun = contactParagraph.createRun();
        contactRun.setText(contactInfo);
        contactRun.setFontSize(10);
        contactRun.setColor("000000");
        contactRun.setFontFamily("Calibri");

        // --- Horizontal Line Separator (with corrected method) ---
        XWPFParagraph separatorParagraph = doc.createParagraph();
        CTP ctp = separatorParagraph.getCTP();
        CTPPr ppr = ctp.isSetPPr() ? ctp.getPPr() : ctp.addNewPPr();
        CTPBdr border = ppr.isSetPBdr() ? ppr.getPBdr() : ppr.addNewPBdr();

        border.addNewBottom().setVal(STBorder.SINGLE);
        // CORRECTED LINE: Used setSz instead of setSize
        border.getBottom().setSz(BigInteger.valueOf(6));
        border.getBottom().setSpace(BigInteger.valueOf(1));
        border.getBottom().setColor("000000");
    }
    public void createSummarySection(XWPFDocument doc, GenerateCvRequest request) {
        // Use the helper method to create the styled "SUMMARY" title
        createSectionTitle(doc, "SUMMARY");

        // Check if the summary text exists before creating the paragraph
        if (request.getSummary() != null && !request.getSummary().isEmpty()) {
            // Create the main content paragraph for the summary
            XWPFParagraph summaryParagraph = doc.createParagraph();
            // Justified alignment gives a clean, block-like appearance for text
            summaryParagraph.setAlignment(ParagraphAlignment.BOTH);

            XWPFRun summaryRun = summaryParagraph.createRun();
            summaryRun.setText(request.getSummary());
            summaryRun.setFontFamily("Calibri");
            summaryRun.setFontSize(11);
            summaryRun.setColor("000000"); // Black text
        }
    }
    public void createCoreCompetenciesSection(XWPFDocument doc, GenerateCvRequest request) {
        // 1. Create the styled section title
        createSectionTitle(doc, "CORE COMPETENCIES");

        List<String> skills = request.getSkill();
        if (skills == null || skills.isEmpty()) {
            return; // Don't create the section if there are no skills
        }

        // 2. Create a numbering style for the bullet points.
        // This only needs to be done once per document.
        BigInteger bulletNumberingId = createBulletNumbering(doc);

        // 3. Create a 1-row, 3-column table to hold the skills
        XWPFTable table = doc.createTable(1, 3);
        // Make the table span the full width of the page
        table.setWidth("100%");
        // Remove all borders to make the table invisible
        table.getCTTbl().getTblPr().unsetTblBorders();

        // 4. Distribute the skills into three columns
        int totalSkills = skills.size();
        int skillsPerColumn = (int) Math.ceil((double) totalSkills / 3.0);

        XWPFTableRow row = table.getRow(0);
        XWPFTableCell cell1 = row.getCell(0);
        XWPFTableCell cell2 = row.getCell(1);
        XWPFTableCell cell3 = row.getCell(2);

        // Populate each cell with its portion of the skills
        populateCellWithBulletedList(cell1, skills.subList(0, Math.min(skillsPerColumn, totalSkills)), bulletNumberingId);
        if (totalSkills > skillsPerColumn) {
            populateCellWithBulletedList(cell2, skills.subList(skillsPerColumn, Math.min(skillsPerColumn * 2, totalSkills)), bulletNumberingId);
        }
        if (totalSkills > skillsPerColumn * 2) {
            populateCellWithBulletedList(cell3, skills.subList(skillsPerColumn * 2, totalSkills), bulletNumberingId);
        }

        // Add a blank paragraph after the table for spacing
        doc.createParagraph();
    }
    private void populateCellWithBulletedList(XWPFTableCell cell, List<String> items, BigInteger bulletNumId) {
        // Remove the default empty paragraph that comes with a new cell
        cell.removeParagraph(0);

        for (String item : items) {
            XWPFParagraph p = cell.addParagraph();
            p.setNumID(bulletNumId); // Apply the bullet point style

            XWPFRun run = p.createRun();
            run.setText(item);
            run.setFontFamily("Calibri");
            run.setFontSize(11);
            run.setColor("000000");
        }
    }
    private BigInteger createBulletNumbering(XWPFDocument doc) {
        // A unique ID for our abstract numbering style
        BigInteger abstractNumId = BigInteger.valueOf(10);

        XWPFNumbering numbering = doc.getNumbering();
        if (numbering == null) {
            numbering = doc.createNumbering();
        }

        // Check if this abstract numbering style has already been defined
        if (numbering.getAbstractNum(abstractNumId) == null) {
            // Create the low-level CTAbstractNum object (the style definition)
            CTAbstractNum cTAbstractNum = CTAbstractNum.Factory.newInstance();
            cTAbstractNum.setAbstractNumId(abstractNumId);

            CTLvl cTLvl = cTAbstractNum.addNewLvl();
            cTLvl.setIlvl(BigInteger.ZERO);
            cTLvl.addNewNumFmt().setVal(STNumberFormat.BULLET);
            cTLvl.addNewLvlText().setVal("•");

            // CORRECTED PART: Wrap the CTAbstractNum in an XWPFAbstractNum object
            XWPFAbstractNum xwpfAbstractNum = new XWPFAbstractNum(cTAbstractNum, numbering);

            // Add the new abstract numbering style to the document
            numbering.addAbstractNum(xwpfAbstractNum);
        }

        // Create a concrete number that uses our abstract style and return its ID
        return numbering.addNum(abstractNumId);
    }

    public void createAchievementsSection(XWPFDocument doc, GenerateCvRequest request) {
        // 1. Reuse the helper to create the "ACHIEVEMENTS" title
        createSectionTitle(doc, "ACHIEVEMENTS");

        List<Target> achievements = request.getTarget();
        if (achievements == null || achievements.isEmpty()) {
            return; // Skip if there are no achievements
        }

        // 2. Reuse the helper to get the ID for our bullet point style
        BigInteger bulletNumberingId = createBulletNumbering(doc);

        // 3. Iterate through each achievement
        for (Target achievement : achievements) {
            // Create a single paragraph for the entire bullet point
            XWPFParagraph achievementParagraph = doc.createParagraph();
            achievementParagraph.setNumID(bulletNumberingId);

            // Create the first run for the bolded part (the achievement title)
            XWPFRun titleRun = achievementParagraph.createRun();
            titleRun.setText(achievement.getName() + ": "); // Add colon and space
            titleRun.setBold(true);
            titleRun.setFontFamily("Calibri");
            titleRun.setFontSize(11);
            titleRun.setColor("000000"); // Black

            // Create the second run for the regular text part (the description)
            XWPFRun descriptionRun = achievementParagraph.createRun();
            descriptionRun.setText(achievement.getDescription());
            descriptionRun.setFontFamily("Calibri");
            descriptionRun.setFontSize(11);
            descriptionRun.setColor("000000"); // Black
        }

        // Add a blank paragraph after the list for spacing
        doc.createParagraph();
    }

    public void createExperienceSection(XWPFDocument doc, GenerateCvRequest request) {
        // 1. Create the styled section title
        createSectionTitle(doc, "EXPERIENCE");

        List<Experience> experiences = request.getExperiences();
        if (experiences == null || experiences.isEmpty()) {
            return;
        }

        BigInteger bulletNumberingId = createBulletNumbering(doc);

        // 3. Loop through each experience entry from the request
        for (Experience exp : experiences) {
            // -- Job Title and Date Range (using a borderless table) --
            XWPFTable table = doc.createTable(1, 2);
            table.setWidth("100%");
            table.getCTTbl().getTblPr().unsetTblBorders();

            XWPFTableRow titleRow = table.getRow(0);

            // Left Cell: Job Title from exp.getTitle()
            XWPFTableCell leftCell = titleRow.getCell(0);
            leftCell.removeParagraph(0);
            XWPFParagraph titleP = leftCell.addParagraph();
            titleP.setSpacingAfter(0);
            XWPFRun titleRun = titleP.createRun();
            titleRun.setText(exp.getTitle());
            titleRun.setBold(true);
            titleRun.setFontFamily("Calibri");
            titleRun.setFontSize(12);

            // Right Cell: Date Range, using isCurrent for "Present" logic
            XWPFTableCell rightCell = titleRow.getCell(1);
            rightCell.removeParagraph(0);
            XWPFParagraph dateP = rightCell.addParagraph();
            dateP.setAlignment(ParagraphAlignment.RIGHT);
            dateP.setSpacingAfter(0);

            String endDate = (exp.getIsCurrent() != null && exp.getIsCurrent()) ? "Present" : exp.getEndDate();
            String dateRange = exp.getStartDate() + " – " + endDate;

            XWPFRun dateRun = dateP.createRun();
            dateRun.setText(dateRange);
            dateRun.setFontFamily("Calibri");
            dateRun.setFontSize(11);

            // -- Company Name from exp.getCompany() --
            XWPFParagraph companyP = doc.createParagraph();
            companyP.setSpacingBefore(0);
            companyP.setSpacingAfter(120);
            XWPFRun companyRun = companyP.createRun();
            companyRun.setText(exp.getCompany());
            companyRun.setItalic(true);
            companyRun.setFontFamily("Calibri");
            companyRun.setFontSize(11);

            // -- Bullet Points parsed from exp.getObjective() --
            String objective = exp.getObjective();
            if (objective != null && !objective.trim().isEmpty()) {
                // Split the objective string by newlines to create list items
                String[] tasks = objective.split("\\n");
                for (String task : tasks) {
                    if (!task.trim().isEmpty()) { // Ensure we don't create empty bullets
                        XWPFParagraph taskP = doc.createParagraph();
                        taskP.setNumID(bulletNumberingId);
                        XWPFRun taskRun = taskP.createRun();
                        taskRun.setText(task.trim());
                        taskRun.setFontFamily("Calibri");
                        taskRun.setFontSize(11);
                    }
                }
            }
            // Add spacing between experience entries
            doc.createParagraph();
        }
    }
    public void createEducationSection(XWPFDocument doc, GenerateCvRequest request) {
        createSectionTitle(doc, "EDUCATION");

        List<Education> educations = request.getEducation();
        if (educations == null || educations.isEmpty()) {
            return;
        }

        for (Education edu : educations) {
            // Line 1: Degree (Bold) and Major
            XWPFParagraph degreeMajorP = doc.createParagraph();
            degreeMajorP.setSpacingAfter(0); // Reduce space between lines

            XWPFRun degreeRun = degreeMajorP.createRun();
            degreeRun.setText(edu.getDegree());
            degreeRun.setBold(true);
            degreeRun.setFontFamily("Calibri");
            degreeRun.setFontSize(11);

            XWPFRun majorRun = degreeMajorP.createRun();
            majorRun.setText(" in " + edu.getMajor());
            majorRun.setFontFamily("Calibri");
            majorRun.setFontSize(11);

            // Line 2: University (Italic)
            XWPFParagraph universityP = doc.createParagraph();
            universityP.setSpacingAfter(0);
            XWPFRun universityRun = universityP.createRun();
            universityRun.setText(edu.getUniversity());
            universityRun.setItalic(true);
            universityRun.setFontFamily("Calibri");
            universityRun.setFontSize(11);

            // Line 3: Date and Grade
            XWPFParagraph detailsP = doc.createParagraph();
            XWPFRun detailsRun = detailsP.createRun();
            // Assuming 'startDate' represents the graduation date for this context
            detailsRun.setText("Graduated: " + edu.getStartDate() + " | Grade: " + edu.getGrade());
            detailsRun.setFontFamily("Calibri");
            detailsRun.setFontSize(10);
            detailsRun.setColor("595959"); // Use grey for less critical details

            // Add spacing between education entries
            doc.createParagraph();
        }
    }
    public void createCertificationsSection(XWPFDocument doc, GenerateCvRequest request) {
        createSectionTitle(doc, "CERTIFICATIONS");

        List<Certificates> certifications = request.getCertification();
        if (certifications == null || certifications.isEmpty()) {
            return;
        }

        BigInteger bulletNumberingId = createBulletNumbering(doc);

        for (Certificates cert : certifications) {
            XWPFParagraph certP = doc.createParagraph();
            certP.setNumID(bulletNumberingId); // Apply bullet point style

            // Run 1: Certificate Name (Bold)
            XWPFRun nameRun = certP.createRun();
            nameRun.setText(cert.getName());
            nameRun.setBold(true);
            nameRun.setFontFamily("Calibri");
            nameRun.setFontSize(11);

            // Add a comma separator
            certP.createRun().setText(", ");

            // Run 2: Organization (Italic)
            XWPFRun orgRun = certP.createRun();
            orgRun.setText(cert.getOrganization());
            orgRun.setItalic(true);
            orgRun.setFontFamily("Calibri");
            orgRun.setFontSize(11);

            // Add a dash separator
            certP.createRun().setText(" – ");

            // Run 3: Date (Regular)
            XWPFRun dateRun = certP.createRun();
            dateRun.setText(cert.getDate());
            dateRun.setFontFamily("Calibri");
            dateRun.setFontSize(11);
        }

        doc.createParagraph();
    }
    public void createProjectsSection(XWPFDocument doc, GenerateCvRequest request) {
        // 1. Create the styled section title using the helper method
        createSectionTitle(doc, "PROJECTS");

        List<String> projects = request.getProject();
        if (projects == null || projects.isEmpty()) {
            return; // Don't create the section if there are no projects
        }

        // 2. Get the bullet point style ID from our helper method
        BigInteger bulletNumberingId = createBulletNumbering(doc);

        // 3. Loop through the list of projects and create a bullet point for each
        for (String projectDescription : projects) {
            // Ensure the project string is not null or just whitespace
            if (projectDescription != null && !projectDescription.trim().isEmpty()) {
                // Create a new paragraph for the list item
                XWPFParagraph projectP = doc.createParagraph();
                projectP.setNumID(bulletNumberingId); // Apply the bullet point format

                // Create a run to hold the text
                XWPFRun projectRun = projectP.createRun();
                projectRun.setText(projectDescription.trim());
                projectRun.setFontFamily("Calibri");
                projectRun.setFontSize(11);
                projectRun.setColor("000000");
            }
        }

        // Add a blank paragraph for spacing after the section
        doc.createParagraph();
    }

    private void createSectionTitle(XWPFDocument doc, String title) {
        XWPFParagraph titleParagraph = doc.createParagraph();
        // Add some vertical space before the title to separate it from previous content
        titleParagraph.setSpacingBefore(240); // 12 points of space

        // --- Title Text Styling ---
        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(title.toUpperCase());
        titleRun.setBold(true);
        titleRun.setColor("2E75B5"); // Blue text color
        titleRun.setFontFamily("Calibri");
        titleRun.setFontSize(14);

        // --- Paragraph Border (Horizontal Line) ---
        // Access the paragraph's properties to add a black bottom border
        CTP ctp = titleParagraph.getCTP();
        CTPPr ppr = ctp.isSetPPr() ? ctp.getPPr() : ctp.addNewPPr();
        CTPBdr border = ppr.isSetPBdr() ? ppr.getPBdr() : ppr.addNewPBdr();

        border.addNewBottom().setVal(STBorder.SINGLE); // Single solid line
        border.getBottom().setSz(BigInteger.valueOf(6));      // Line thickness (6 = 0.75 pt)
        border.getBottom().setSpace(BigInteger.valueOf(1));     // Space between text and line
        border.getBottom().setColor("000000");                  // Black color for the line

        // Add some space after the title/line before the content begins
        titleParagraph.setSpacingAfter(120); // 6 points of space
    }




    // --- Utility and Placeholder-based Methods ---

    @Override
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
        ProcessBuilder processBuilder = new ProcessBuilder(sofficePath, "--headless", "--convert-to", "pdf", "--outdir", tempDir, docxPath.toString());
        Process process = processBuilder.start();
        try {
            if (process.waitFor() != 0) throw new IOException("LibreOffice conversion failed.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Conversion process interrupted.", e);
        }
        byte[] pdfBytes = Files.readAllBytes(pdfPath);
        Files.deleteIfExists(docxPath);
        Files.deleteIfExists(pdfPath);
        return pdfBytes;
    }

    @Override
    public byte[] processPdf(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes));
             ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream()) {
            List<BufferedImage> images = convertPdfToImages(document);
            createPdfFromImages(images, pdfOutputStream);
            return pdfOutputStream.toByteArray();
        }
    }

    @Override
    public List<BufferedImage> convertPdfToImages(PDDocument document) throws IOException {
        List<BufferedImage> imageList = new ArrayList<>();
        PDFRenderer pdfRenderer = new PDFRenderer(document);
        for (int i = 0; i < document.getNumberOfPages(); i++) {
            imageList.add(pdfRenderer.renderImageWithDPI(i, 300, ImageType.RGB));
        }
        return imageList;
    }

    @Override
    public void createPdfFromImages(List<BufferedImage> images, OutputStream outputStream) throws IOException {
        try (PDDocument newDocument = new PDDocument()) {
            for (BufferedImage image : images) {
                PDPage page = new PDPage(new org.apache.pdfbox.pdmodel.common.PDRectangle(image.getWidth(), image.getHeight()));
                newDocument.addPage(page);
                PDImageXObject imageXObject = org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(newDocument, image);
                try (PDPageContentStream contentStream = new PDPageContentStream(newDocument, page)) {
                    contentStream.drawImage(imageXObject, 0, 0, image.getWidth(), image.getHeight());
                }
            }
            newDocument.save(outputStream);
        }
    }

    @Override
    public String extractFirstCvPageAsImageBase64(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            if (document.getNumberOfPages() > 0) {
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(0, 300, ImageType.RGB);
                ImageIO.write(bufferedImage, "png", baos);
            }
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }

    @Override
    public void fillTemplate(XWPFDocument document, String placeholder, String value) {
        if (value == null) return;
        for (XWPFParagraph p : document.getParagraphs()) {
            replaceInParagraph(p, placeholder, value);
        }
        for (XWPFTable tbl : document.getTables()) {
            for (XWPFTableRow row : tbl.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph p : cell.getParagraphs()) {
                        replaceInParagraph(p, placeholder, value);
                    }
                }
            }
        }
    }

    private void replaceInParagraph(XWPFParagraph p, String placeholder, String value) {
        for (XWPFRun run : p.getRuns()) {
            String runText = run.getText(0);
            if (runText != null && runText.contains(placeholder)) {
                run.setText(runText.replace(placeholder, value), 0);
            }
        }
    }
}