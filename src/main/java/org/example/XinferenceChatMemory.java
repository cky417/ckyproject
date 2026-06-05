package org.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class XinferenceChatMemory {
    private static final String API_URL = "http://127.0.0.1:9997/v1/chat/completions";
    private static final String MODEL_NAME = "qwen2.5-instruct";
    // 存放完整对话上下文
    private static final List<String> msgList = new ArrayList<>();

    public static String sendChat(String userContent) throws Exception {
        // 1. 追加用户新消息
        msgList.add("{\"role\":\"user\",\"content\":\"" + userContent + "\"}");

        // 拼接完整messages
        StringBuilder messages = new StringBuilder();
        for (String s : msgList) {
            messages.append(s).append(",");
        }
        // 去掉最后多余逗号
        if (messages.length() > 0) {
            messages.deleteCharAt(messages.length() - 1);
        }

        // 组装请求JSON
        String jsonBody = "{\"model\":\"" + MODEL_NAME + "\","
                + "\"messages\":[" + messages + "],"
                + "\"temperature\":0.7}";

        URL url = new URL(API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }

        // 读取返回
        StringBuilder respSb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                respSb.append(line);
            }
        }
        conn.disconnect();
        String respJson = respSb.toString();

        // 提取AI回答
        String key = "\"content\":\"";
        int start = respJson.indexOf(key) + key.length();
        int end = respJson.indexOf("\"", start);
        String aiAnswer = respJson.substring(start, end);

        // 把AI回答也存入上下文
        msgList.add("{\"role\":\"assistant\",\"content\":\"" + aiAnswer + "\"}");

        return aiAnswer;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("已开启上下文记忆对话，输入exit退出");
        while (true) {
            System.out.print("你：");
            String input = sc.nextLine();
            if ("exit".equalsIgnoreCase(input)) {
                System.out.println("对话结束");
                break;
            }
            try {
                String ans = sendChat(input);
                System.out.println("AI：" + ans);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        sc.close();
    }
}