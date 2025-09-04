package cn.granitech.util;

import cn.hutool.core.util.StrUtil;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.FileHeader;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class ZipHelper {


    public static ZipFile createZipFile(String password, File... files) throws IOException {
        // 创建临时文件
        File tempFile = File.createTempFile("temp", ".zip");
        // 使用Zip4j创建带有密码保护的ZIP文件
        ZipFile zipFile =  new ZipFile(tempFile);
        ZipParameters zipParameters = new ZipParameters();
        if(!StrUtil.isBlank(password)){
            zipParameters.setEncryptFiles(true);
            zipFile.setPassword(password.toCharArray());
            zipParameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD); // 或 EncryptionMethod.AES
        }
        // 添加文件到ZIP
        for (File file : files) {
            zipFile.addFile(file, zipParameters);
        }
        return zipFile;
    }


    public static File convertInputStreamToFile(InputStream inputStream, String fileName) throws IOException {
        File tempFile = File.createTempFile(fileName, null);
        try (FileOutputStream outputStream = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
        return tempFile;
    }

    public static File convertStringToFile(String content, String fileName,String suffix) throws IOException {
        File tempFile = File.createTempFile(fileName + "_", suffix);
        try (FileWriter fileWriter = new FileWriter(tempFile)) {
            fileWriter.write(content);
        }
        return tempFile;
    }

    public static StringBuffer getFileTextByZip(ZipFile zipFile, String fileName) throws IOException {
        List<FileHeader> fileHeaders = zipFile.getFileHeaders();
        if(fileHeaders == null || fileHeaders.isEmpty()){
            return null;
        }
        fileHeaders = fileHeaders.stream().filter(file -> file.getFileName().startsWith(fileName + "_")).collect(Collectors.toList());
        if (fileHeaders.isEmpty()) {
            return null;
        }
        FileHeader fileHeader = fileHeaders.get(0);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(zipFile.getInputStream(fileHeader), StandardCharsets.UTF_8))) {
            StringBuffer text = new StringBuffer();
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append(System.lineSeparator());
            }
            return text.length() > 0 ? text.delete(text.length() - System.lineSeparator().length(), text.length()) : text;
        }
    }


}
