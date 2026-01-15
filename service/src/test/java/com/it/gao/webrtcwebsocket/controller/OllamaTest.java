package com.it.gao.webrtcwebsocket.controller;

import com.it.gao.webrtcwebsocket.utils.Base64ImageUtil;
import com.it.gao.webrtcwebsocket.utils.OkHttpUtils;

import java.util.*;

public class OllamaTest {

    public static void main(String[] args) {

        String ollamaApiUrl = "http://192.168.31.246:11434/api/chat";

        Map<String, Object> sendMap = new HashMap<>();
        sendMap.put("model", "qwen3-vl:8b");
        sendMap.put("think", false);
        sendMap.put("stream", false);
        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("role", "user");
        messageMap.put("cntent", "请根据这张图片，生成小红书文案，以爱猫主义来描述");
        List<String> imageArr = new ArrayList<>();
        imageArr.add(Base64ImageUtil.imageToBase64("C:\\Users\\Administrator\\Desktop\\image\\ld.jpg"));
        messageMap.put("images", imageArr);
        sendMap.put("messages", Arrays.asList(messageMap));
        String s = OkHttpUtils.okPostJson(ollamaApiUrl, sendMap);
        System.out.println(s);

    }


}
