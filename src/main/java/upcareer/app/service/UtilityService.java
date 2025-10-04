package upcareer.app.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import upcareer.app.response.FileType;

@Service
@Transactional
public class UtilityService {
    
    public String saveFile(MultipartFile file, String path) {
        File folder = new File(path);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String filePath = folder + "/" + file.getOriginalFilename();
        File fileStream = new File(filePath);

        if (fileStream.exists()) {
            fileStream.delete();
        }

        try (FileOutputStream fos = new FileOutputStream(fileStream)) {
            fos.write(file.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }

        return filePath;
    }

    public int extractIndex(String name) {
        // Assuming the name format is "file_{index}.png"
        int startIndex = name.indexOf('_') + 1; // Start index of the index number
        int endIndex = name.lastIndexOf('.'); // End index of the index number
        String indexString = name.substring(startIndex, endIndex);
        return Integer.parseInt(indexString);
    }

    public String extractName(String name) {
        // Assuming the name format is "file.extension"
        int endIndex = name.lastIndexOf('.'); // End index of the index number
        return name.substring(0, endIndex);
    }

    public List<FileType> convertFilesPathToDataUrl(List<FileType> paths) {
        for (int i = 0; i < paths.size(); i++) {
            try {
                File file = new File(paths.get(i).getFile());
                byte[] fileContent = Files.readAllBytes(file.toPath());
                String encodedString = Base64.getEncoder().encodeToString(fileContent);
                String mimeType = Files.probeContentType(file.toPath());
                paths.get(i).setFile("data:" + mimeType + ";base64," + encodedString);
                paths.set(i, paths.get(i));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return paths;
    }

    public String convertFilePathToDataUrl(String path) {
        try {
            File file = new File(path);
            byte[] fileContent = Files.readAllBytes(file.toPath());
            String encodedString = Base64.getEncoder().encodeToString(fileContent);
            String mimeType = Files.probeContentType(file.toPath()) == null ? "text/plain" : Files.probeContentType(file.toPath());
            return "data:" + mimeType + ";base64," + encodedString;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<FileType> convertFilesPathToDataUrl(String folder) {
        File directory = new File(folder);
        File[] files = directory.listFiles();
        List<FileType> paths = new ArrayList<>();
        if (files != null) {
            for (File file : files) {
                try {
                    byte[] fileContent = Files.readAllBytes(file.toPath());
                    String encodedString = Base64.getEncoder().encodeToString(fileContent);
                    String mimeType = Files.probeContentType(file.toPath());
                    FileType fileType = new FileType(file.getName(), "data:" + mimeType + ";base64," + encodedString, 0);
                    paths.add(fileType);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return paths;
    }
}
