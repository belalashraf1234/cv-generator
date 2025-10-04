package upcareer.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import upcareer.app.payment.service.PaymentService;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.CoverLetterDataResponse;
import upcareer.app.response.CoverLetterResponse;
import upcareer.app.response.PdfResponse;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
public class CvGenerationService {

    private static final String TEMPLATE_PATH = "templates/";

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private DocxTemplateFillerService docxTemplateFillerService;
    @Autowired
    private PdfConversionService pdfConversionService;

    public PdfResponse generateCvPackage(String userId, GenerateCvRequest generateCvRequest,
                                         CoverLetterResponse coverLetterResponse, String type) throws IOException {

        ResponseEntity<Boolean> response = paymentService.checkProductStatus(userId, type);
        boolean isProductPurchased = Boolean.TRUE.equals(response.getBody());

        String cvTemplateFile = TEMPLATE_PATH + generateCvRequest.getCvTempleteFile() + ".docx";
        String clTemplateFile = TEMPLATE_PATH + "clTemplate.docx";

        byte[] cvData;
        byte[] coverLetterData;

        try (InputStream cvFis = getClass().getClassLoader().getResourceAsStream(cvTemplateFile);
             XWPFDocument cvDocument = new XWPFDocument(cvFis);
             InputStream clFis = getClass().getClassLoader().getResourceAsStream(clTemplateFile);
             XWPFDocument clDocument = new XWPFDocument(clFis)) {

            docxTemplateFillerService.fillCvTemplate(cvDocument, generateCvRequest);
            docxTemplateFillerService.fillCoverLetterTemplate(clDocument, coverLetterResponse);

            if (!isProductPurchased) {
                byte[] cvPdf = pdfConversionService.convertDocxToPdf(cvDocument);
                byte[] clPdf = pdfConversionService.convertDocxToPdf(clDocument);
                cvData = pdfConversionService.processPdfForWatermark(cvPdf);
                coverLetterData = pdfConversionService.processPdfForWatermark(clPdf);
            } else {
                if ("pdf".equals(type)) {
                    cvData = pdfConversionService.convertDocxToPdf(cvDocument);
                    coverLetterData = pdfConversionService.convertDocxToPdf(clDocument);
                } else { // "docx" type
                    try (ByteArrayOutputStream cvOut = new ByteArrayOutputStream();
                         ByteArrayOutputStream clOut = new ByteArrayOutputStream()) {
                        cvDocument.write(cvOut);
                        clDocument.write(clOut);
                        cvData = cvOut.toByteArray();
                        coverLetterData = clOut.toByteArray();
                    }
                }
            }
        }

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, cvData, "cv");

        // Use the PDF version for the preview image, even if DOCX was requested
        byte[] pdfForPreview = "pdf".equals(type) ? cvData : pdfConversionService.convertDocxToPdf(docxTemplateFillerService.createFilledCvDocument(generateCvRequest));
        String base64Preview = pdfConversionService.extractFirstPageAsImageBase64(pdfForPreview);

        return new PdfResponse(new byte[][]{cvData, coverLetterData}, base64Preview);
    }

    public CoverLetterDataResponse generateCoverLetter(String userId, CoverLetterResponse coverLetterResponse) throws IOException {
        String clTemplateFile = TEMPLATE_PATH + "clTemplate.docx";
        byte[] coverLetterData;

        try (InputStream fis = getClass().getClassLoader().getResourceAsStream(clTemplateFile);
             XWPFDocument document = new XWPFDocument(fis);
             ByteArrayOutputStream outStream = new ByteArrayOutputStream()) {

            docxTemplateFillerService.fillCoverLetterTemplate(document, coverLetterResponse);
            document.write(outStream);
            coverLetterData = outStream.toByteArray();
        }

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, coverLetterData, "coverletter");
        return new CoverLetterDataResponse(coverLetterData);
    }

    public byte[][] createLinkedinCv(GenerateCvRequest generateCvRequest) throws IOException {
        byte[] cvData;
        String resourcePath = TEMPLATE_PATH + "linkedinTemplate2.docx";

        try (InputStream fis = getClass().getClassLoader().getResourceAsStream(resourcePath);
             XWPFDocument document = new XWPFDocument(fis);
             ByteArrayOutputStream cvOutStream = new ByteArrayOutputStream()) {

            docxTemplateFillerService.fillCvTemplate(document, generateCvRequest);
            document.write(cvOutStream);
            cvData = cvOutStream.toByteArray();
        }

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserGeneratedCV(currentUserEmail, cvData, "linkedin");
        return new byte[][]{cvData};
    }
}