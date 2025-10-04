package upcareer.app.service;

import org.springframework.web.multipart.MultipartFile;

import upcareer.app.response.CvResponses.Format;

import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageTree;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.graphics.state.PDGraphicsState;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionURI;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotation;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CvScanService {
    private static final Set<String> RECOMMENDED_FONTS = new HashSet<>(Arrays.asList(
        "Arial",
        "TimesNewRoman",
        "Calibri",
        "Helvetica",
        "Georgia",
        "Verdana",
        "Garamond",
        "Cambria",
        "TrebuchetMS",
        "Tahoma",
        "Lato"
    ));

    public Format createManualCvResponse(MultipartFile cvFile) throws IOException {
        Format manualCvResponse = new Format();

		try (PDDocument document = PDDocument.load(cvFile.getInputStream())) {
            String extractedText = extractPdfText(document); 

            int pageCount = document.getNumberOfPages();
            System.out.println("Page Count: " + pageCount);
            manualCvResponse.setPageCountValid(1);
            if (pageCount > 3) {
                manualCvResponse.setPageCountValid(0);
            }

            String fileType = cvFile.getContentType();
            System.out.println("File Type: " + fileType);
            manualCvResponse.setFileTypeValid(1);
            if (!fileType.equals("application/pdf")) {
                manualCvResponse.setFileTypeValid(0);
            }

            long fileSize = cvFile.getSize();
            System.out.println("File Size in MB: " + fileSize / 1048576);
            manualCvResponse.setFileSizeValid(1);
            if (fileSize > 1048576) {
                manualCvResponse.setFileSizeValid(0);
            }
    
            int wordCount = countWords(extractedText);
            System.out.println("Word Count: " + wordCount);
            manualCvResponse.setWordCountValid(1);
            if (wordCount < 420 || wordCount > 875) {
                manualCvResponse.setWordCountValid(0);
            }
    
            int bulletPointCount = countBulletPoints(extractedText);
            System.out.println("Bullet Point Count: " + bulletPointCount);
            manualCvResponse.setBulletPointCountValid(1);
            if (bulletPointCount < 12 || bulletPointCount > 32) {
                manualCvResponse.setBulletPointCountValid(0);
            }
    
            boolean fontUsedValid = checkRecommendedFonts(cvFile);
            manualCvResponse.setFontUsedValid(1);
            if (!fontUsedValid) {
                manualCvResponse.setFontUsedValid(0);
            }
    
            boolean fontSizeValid = checkFontSizes(extractFontSizes(document));
            manualCvResponse.setFontSizeValid(1);
            if (!fontSizeValid) {
                manualCvResponse.setFontSizeValid(0);
            }
    
            List<String> textColors = extractTextColorsFromPDF(document);
            System.out.println("Colors Used: " + textColors);
            manualCvResponse.setColorLimitValid(1);
            if (textColors.size() > 2) {
                manualCvResponse.setColorLimitValid(0);
            }

            boolean hasContent = hasContent(document);
            manualCvResponse.setContentValid(1);
            if (hasContent) {
                manualCvResponse.setContentValid(0);
            }
    
            boolean marginsValid = hasValidMargins(document);
            manualCvResponse.setMarginsValid(1);
            if (!marginsValid) {
                manualCvResponse.setMarginsValid(0);
            }
        }

        return manualCvResponse;
    }

    public String extractPdfText(PDDocument document) throws IOException {
		StringBuilder extractedText = new StringBuilder();
        if (!document.isEncrypted()) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            pdfStripper.setSortByPosition(true);
            extractedText.append(pdfStripper.getText(document));
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                List<PDAnnotation> annotations = document.getPage(page).getAnnotations();
                for (PDAnnotation annotation : annotations) {
                    if (annotation instanceof PDAnnotationLink) {
                        PDAnnotationLink link = (PDAnnotationLink) annotation;
                        if (link.getAction() instanceof PDActionURI) {
                            PDActionURI uri = (PDActionURI) link.getAction();
                            extractedText.append("\nLink: ").append(uri.getURI());
                        }
                    }
                }
            }
        } else {
            throw new IOException("The PDF document is encrypted and cannot be read.");
        }

		return extractedText.toString();
	}

    private int countWords(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return text.split("\\s+").length;
    }

    private int countBulletPoints(String text) {
        return text.split("•").length - 1;
    }

    public static Set<String> extractFonts(MultipartFile file) throws IOException {
        Set<String> fontNames = new HashSet<>();
        
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            for (PDPage page : document.getPages()) {
                PDResources resources = page.getResources();
                for (COSName fontName : resources.getFontNames()) {
                    PDFont font = resources.getFont(fontName);
                    if (font != null) {
                        fontNames.add(font.getName());
                    }
                }
            }
        }

        return fontNames;
    }

    public static boolean checkRecommendedFonts(MultipartFile file) throws IOException {
        Set<String> extractedFonts = extractFonts(file);
        Set<String> normalizedFontNames = new HashSet<>();
        
        for (String font : extractedFonts) {
            String[] parts = font.split("\\+");
            String baseFontName = parts.length > 1 ? parts[1] : font;
            String normalizedFont = baseFontName.split("-")[0].toLowerCase();            
            normalizedFontNames.add(normalizedFont);
        }

        System.out.println("Fonts Used: " + normalizedFontNames);
        for (String font : normalizedFontNames) {
            boolean isRecommended = RECOMMENDED_FONTS.stream()
                                    .map(f -> f.toLowerCase())
                                    .anyMatch(f -> f.equals(font));

            if (!isRecommended) {
                return false;
            }
        }

        return true;
    }

    public static List<Float> extractFontSizes(PDDocument document) throws IOException {
        Set<Float> fontSizesInPixels = new HashSet<>();
        final float POINTS_TO_PIXELS = 1.3333f;
    
        PDFTextStripper stripper = new PDFTextStripper() {
            @Override
            protected void processTextPosition(TextPosition text) {
                float fontSizeInPt = text.getFontSizeInPt();
                float fontSizeInPx = fontSizeInPt * POINTS_TO_PIXELS;
                fontSizesInPixels.add(fontSizeInPx);
            }
        };
    
        stripper.setSortByPosition(true);
        stripper.getText(document);
    
        System.out.println("Font Sizes: " + fontSizesInPixels);
        
        return new ArrayList<>(fontSizesInPixels);
    }

    public static boolean checkFontSizes(List<Float> fontSizesInPixels) {
        for (Float fontSize : fontSizesInPixels) {
            if (fontSize < 9) {
                return false;
            }
        }
        return true;
    }

    public static List<String> extractTextColorsFromPDF(PDDocument document) throws IOException {
        List<String> textColors = new ArrayList<>();

        PDFTextStripper stripper = new PDFTextStripper() {
            @Override
            protected void processTextPosition(TextPosition text) {
                try {
                    PDGraphicsState graphicsState = getGraphicsState();
                    PDColor color = graphicsState.getNonStrokingColor(); 
                    String colorString = colorToString(color);  
                    if (!textColors.contains(colorString)) {
                        textColors.add(colorString);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

        stripper.getText(document);

        return textColors;
    }

    private static String colorToString(PDColor color) {
        float[] components = color.getComponents();
        StringBuilder colorString = new StringBuilder("RGB(");
        for (int i = 0; i < components.length; i++) {
            int componentValue = (int) (components[i] * 255);
            colorString.append(componentValue);
            if (i < components.length - 1) {
                colorString.append(", ");
            }
        }
        colorString.append(")");
        return colorString.toString();
    }

    public static boolean hasContent(PDDocument document) throws IOException {
        PDPageTree pages = document.getPages();
        for (PDPage page : pages) {
            if (hasImages(page)) {
                System.out.println("Page " + pages.indexOf(page) + " has images");
                return true;
            }

            if (hasGraphics(page)) {
                System.out.println("Page " + pages.indexOf(page) + " has graphics");
                return true;
            }
        }
        return false;
    }

    private static boolean hasImages(PDPage page) throws IOException {
        PDResources resources = page.getResources();
        if (resources != null) {
            for (COSName name : resources.getXObjectNames()) {
                if (resources.getXObject(name) instanceof PDImageXObject) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasGraphics(PDPage page) throws IOException {
        InputStream inputStream = page.getContents();
        if (inputStream != null) {
            return true;
        }
        return false;
    }

    private static boolean hasValidMargins(PDDocument document) {
        PDPageTree pages = document.getPages();
        float minimumMargin = 0.5f;

        for (PDPage page : pages) {
            float width = page.getMediaBox().getWidth();
            float height = page.getMediaBox().getHeight();

            float widthInInches = width / 72;
            float heightInInches = height / 72;

            if (widthInInches < 2 * minimumMargin || heightInInches < 2 * minimumMargin) {
                System.out.println("Page " + pages.indexOf(page) + " has invalid margins");
                return false;
            }
        }

        return true;
    }
}
