package com.sky.controller.user;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

public class TestKeyFile {
    public static void main(String[] args) throws Exception {
        File keyFile = new File("D:\\pay\\apiclient_key.pem");
        System.out.println("文件是否存在：" + keyFile.exists());
        System.out.println("文件大小：" + keyFile.length() + " 字节");

        // 读取文件内容
        FileInputStream fis = new FileInputStream(keyFile);
        byte[] content = new byte[(int) keyFile.length()];
        fis.read(content);
        fis.close();

        String contentStr = new String(content, StandardCharsets.UTF_8);
        System.out.println("\n文件开头：" + contentStr.substring(0, Math.min(50, contentStr.length())));
        System.out.println("文件结尾：" + contentStr.substring(Math.max(0, contentStr.length() - 50)));
    }
}