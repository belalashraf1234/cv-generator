package upcareer.app.service;

import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.stereotype.Service;
import upcareer.app.model.*;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.CoverLetterResponse;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.List;

@Service
public class DocxTemplateFillerService {

    private static final String TEMPLATE_PATH = "templates/";

    public void fillCvTemplate(XWPFDocument document, GenerateCvRequest data) {
        fillSimplePlaceholder(document, "name", data.getName());
        fillSimplePlaceholder(document, "city", data.getCity());
        fillSimplePlaceholder(document, "phone", data.getPhone());
        fillSimplePlaceholder(document, "LinkedIn", data.getLinkedIn());
        fillSimplePlaceholder(document, "country", data.getCountry());
        fillSimplePlaceholder(document, "email", data.getEmail());
        fillSimplePlaceholder(document, "title", data.getTitle());
        fillSimplePlaceholder(document, "summary", data.getSummary());

        // Handle list-based placeholders
        fillSkillsTemplate(document, data.getSkill().toArray(new String[0]), data.getCvTempleteFile());
        fillListTemplate(document, "course", data.getCourse().toArray(new String[0]));
        fillListTemplate(document, "project", data.getProject().toArray(new String[0]));

        // Handle complex object list placeholders
        fillEducationsTemplate(document, data.getEducation());
        fillExperiencesTemplate(document, data.getExperiences());
        fillLanguagesTemplate(document, data.getLanguages());
        fillCertificatesTemplate(document, data.getCertification());
    }

    public void fillCoverLetterTemplate(XWPFDocument document, CoverLetterResponse data) {
        fillSimplePlaceholder(document, "name", data.getName());
        fillSimplePlaceholder(document, "title", data.getTitle());
        fillSimplePlaceholder(document, "city", data.getCity());
        fillSimplePlaceholder(document, "phone", data.getPhone());
        fillSimplePlaceholder(document, "country", data.getCountry());
        fillSimplePlaceholder(document, "description", data.getDescription());
        fillSimplePlaceholder(document, "email", data.getEmail());
        fillSimplePlaceholder(document, "LinkedIn", data.getLinkedIn());
    }

    // Helper for the orchestrator to get a fresh document for preview generation
    public XWPFDocument createFilledCvDocument(GenerateCvRequest generateCvRequest) throws IOException {
        String cvTemplateFile = TEMPLATE_PATH + generateCvRequest.getCvTempleteFile() + ".docx";
        try (InputStream cvFis = getClass().getClassLoader().getResourceAsStream(cvTemplateFile)) {
            XWPFDocument cvDocument = new XWPFDocument(cvFis);
            fillCvTemplate(cvDocument, generateCvRequest);
            return cvDocument;
        }
    }

    // --- Private Helper Methods ---

    /**
     * Replaces a simple placeholder like "name" with a single string value.
     */
    private void fillSimplePlaceholder(XWPFDocument document, String placeholder, String value) {
        for (XWPFParagraph p : document.getParagraphs()) {
            for (XWPFRun r : p.getRuns()) {
                String text = r.getText(0);
                if (text != null && text.contains(placeholder)) {
                    r.setText(text.replace(placeholder, value), 0);
                }
            }
        }
    }

    /**
     * Finds a placeholder and replaces it with a bulleted list of strings.
     */
    private void fillListTemplate(XWPFDocument document, String placeholder, String[] values) {
        for (XWPFParagraph p : document.getParagraphs()) {
            List<XWPFRun> runs = p.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    // Clear the placeholder and insert the list
                    run.setText(text.replace(placeholder, ""), 0);
                    insertBulletPointsInParagraph(p, values, i + 1);
                    return; // Exit after finding and replacing
                }
            }
        }
    }

    /**
     * Specific handler for skills, which have special formatting rules.
     */
    private void fillSkillsTemplate(XWPFDocument document, String[] values, String templateName) {
        final String placeholder = "skill";
        for (XWPFParagraph p : document.getParagraphs()) {
            List<XWPFRun> runs = p.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    run.setText(text.replace(placeholder, ""), 0);
                    if ("cvTemplate8".equalsIgnoreCase(templateName)) {
                        insertBulletPointsInParagraph2(p, values, i + 1);
                    } else {
                        insertBulletPointsInThreeColumns(p, values);
                    }
                    return;
                }
            }
        }
    }

    private void fillEducationsTemplate(XWPFDocument document, List<Education> educations) {
        final String placeholder = "education";
        for (XWPFParagraph p : document.getParagraphs()) {
            List<XWPFRun> runs = p.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    run.setText(text.replace(placeholder, ""), 0);
                    insertEducationsInParagraph(p, educations, i + 1);
                    return;
                }
            }
        }
    }

    private void fillExperiencesTemplate(XWPFDocument document, List<Experience> experiences) {
        final String placeholder = "experience";
        for (XWPFParagraph p : document.getParagraphs()) {
            List<XWPFRun> runs = p.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    run.setText(text.replace(placeholder, ""), 0);
                    insertExperiencesInParagraph(p, experiences, i + 1);
                    return;
                }
            }
        }
    }

    private void fillLanguagesTemplate(XWPFDocument document, List<Languages> languages) {
        final String placeholder = "language";
        for (XWPFParagraph p : document.getParagraphs()) {
            List<XWPFRun> runs = p.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    run.setText(text.replace(placeholder, ""), 0);
                    insertLanguagesInParagraph(p, languages, i + 1);
                    return;
                }
            }
        }
    }

    private void fillCertificatesTemplate(XWPFDocument document, List<Certificates> certificates) {
        final String placeholder = "certification";
        for (XWPFParagraph p : document.getParagraphs()) {
            List<XWPFRun> runs = p.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    run.setText(text.replace(placeholder, ""), 0);
                    insertCertificatesInParagraph(p, certificates, i + 1);
                    return;
                }
            }
        }
    }

    // --- Insertion Logic Methods (Unchanged) ---
    // These methods correctly handle the actual creation of runs and text in the document.

    private void insertBulletPointsInParagraph(XWPFParagraph paragraph, String[] values, int insertPosition) {
        for (String value : values) {
            XWPFRun bulletRun = paragraph.insertNewRun(insertPosition++);
            bulletRun.setBold(false);
            bulletRun.setFontSize(10);
            bulletRun.setText("● " + value);
            bulletRun.addBreak();
        }
    }

    private void insertBulletPointsInParagraph2(XWPFParagraph paragraph, String[] values, int position) {
        for (String value : values) {
            XWPFRun bulletRun = paragraph.insertNewRun(position++);
            bulletRun.setText("● " + value + "  ");
            bulletRun.setFontSize(10);
        }
    }

    private void insertBulletPointsInThreeColumns(XWPFParagraph paragraph, String[] values) {
        int numRows = (int) Math.ceil(values.length / 3.0);
        for (int i = 0; i < numRows; i++) {
            XWPFRun runLeft = paragraph.createRun();
            runLeft.setText("● " + values[i]);
            runLeft.setFontSize(10);
            runLeft.addTab(); runLeft.addTab(); runLeft.addTab(); runLeft.addTab();

            if (i + numRows < values.length) {
                XWPFRun runMiddle = paragraph.createRun();
                runMiddle.setText("● " + values[i + numRows]);
                runMiddle.setFontSize(10);
                runMiddle.addTab(); runMiddle.addTab(); runMiddle.addTab(); runMiddle.addTab();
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

    private void insertEducationsInParagraph(XWPFParagraph paragraph, List<Education> educations, int insertPosition) {
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBetween(1.5);
        CTPPr ppr = paragraph.getCTP().isSetPPr() ? paragraph.getCTP().getPPr() : paragraph.getCTP().addNewPPr();
        CTTabs tabs = ppr.isSetTabs() ? ppr.getTabs() : ppr.addNewTabs();
        CTTabStop tabStop = tabs.addNewTab();
        tabStop.setVal(STTabJc.RIGHT);
        tabStop.setPos(BigInteger.valueOf(9000));

        for (Education edu : educations) {
            XWPFRun titleRun = paragraph.insertNewRun(insertPosition++);
            titleRun.setFontSize(10);
            titleRun.setBold(true);
            titleRun.setText(edu.getDegree() + "'s Degree in " + edu.getMajor() + " " + edu.getGrade());
            titleRun.addTab();
            XWPFRun dateRun = paragraph.insertNewRun(insertPosition++);
            dateRun.setFontSize(10);
            dateRun.setText(edu.getStartDate());
            titleRun.addBreak();
            XWPFRun universityRun = paragraph.insertNewRun(insertPosition++);
            universityRun.setFontSize(10);
            universityRun.setItalic(true);
            universityRun.setText(edu.getUniversity());
            universityRun.addBreak();
        }
    }

    private void insertExperiencesInParagraph(XWPFParagraph paragraph, List<Experience> experiences, int insertPosition) {
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBetween(1.5);
        CTPPr ppr = paragraph.getCTP().isSetPPr() ? paragraph.getCTP().getPPr() : paragraph.getCTP().addNewPPr();
        CTTabs tabs = ppr.isSetTabs() ? ppr.getTabs() : ppr.addNewTabs();
        CTTabStop tabStop = tabs.addNewTab();
        tabStop.setVal(STTabJc.RIGHT);
        tabStop.setPos(BigInteger.valueOf(10500));

        for (Experience exp : experiences) {
            XWPFRun titleRun = paragraph.insertNewRun(insertPosition++);
            titleRun.setFontSize(11);
            titleRun.setBold(true);
            titleRun.setText(exp.getTitle() + "\t");
            XWPFRun durationRun = paragraph.insertNewRun(insertPosition++);
            durationRun.setFontSize(8);
            durationRun.setBold(true);
            durationRun.setText(exp.getStartDate() + " - " + exp.getEndDate());
            durationRun.addBreak();
            XWPFRun companyRun = paragraph.insertNewRun(insertPosition++);
            companyRun.setFontSize(10);
            companyRun.setItalic(true);
            companyRun.setText(exp.getCompany());
            companyRun.addBreak();
            XWPFRun descriptionRun = paragraph.insertNewRun(insertPosition++);
            descriptionRun.setFontSize(9);
            descriptionRun.setText("● " + exp.getObjective());
            descriptionRun.addBreak();
        }
    }

    private void insertLanguagesInParagraph(XWPFParagraph paragraph, List<Languages> languages, int insertPosition) {
        for (Languages lang : languages) {
            paragraph.setSpacingBetween(1.3);
            XWPFRun languageNameRun = paragraph.insertNewRun(insertPosition++);
            languageNameRun.setFontSize(10);
            languageNameRun.setBold(true);
            languageNameRun.setText("● " + lang.getName() + ": ");
            XWPFRun languageLevelRun = paragraph.insertNewRun(insertPosition++);
            languageLevelRun.setFontSize(10);
            languageLevelRun.setBold(false);
            languageLevelRun.setText(lang.getLevel());
            languageLevelRun.addBreak();
        }
    }

    private void insertCertificatesInParagraph(XWPFParagraph paragraph, List<Certificates> certificates, int insertPosition) {
        for (Certificates cert : certificates) {
            paragraph.setSpacingBetween(1.3);
            XWPFRun certificatesRun = paragraph.insertNewRun(insertPosition++);
            certificatesRun.setFontSize(10);
            certificatesRun.setBold(true);
            certificatesRun.setFontFamily("Arial");
            certificatesRun.setText("● " + cert.getName() + " | " + cert.getOrganization() + " | " + cert.getDate());
            certificatesRun.addBreak();
        }
    }
}