package com.it.gao.webrtcwebsocket.utils;

import com.alibaba.fastjson2.JSON;
import okhttp3.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class OkHttpUtils {
    /**
     * 发送GET请求 请求失败会返回null
     *
     * @param url 请求地址
     * @return 结果
     */
    public static String okGet(String url) {
        OkHttpClient okHttpClient = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();
        Call call = okHttpClient.newCall(request);
        try {
            Response response = call.execute();
            if (response.body() != null) {
                return response.body().string();
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 发送Post请求 请求失败会返回null
     *
     * @param url  地址
     * @param data 参数
     * @return 结果
     */
    public static String okPost(String url, Map<String, String> data) {
        if (data == null) {
            data = new HashMap<>();
        }
        // 构建FormBody对象
        FormBody.Builder formBodyBuilder = new FormBody.Builder();
        for (Map.Entry<String, String> entry : data.entrySet()) {
            formBodyBuilder.add(entry.getKey(), entry.getValue());
        }

        //装配数据
        RequestBody requestBody = formBodyBuilder.build();
        //创建Request Builder
        Request.Builder builder = new Request.Builder();
        //设置URL
        builder.url(url);
        //设置POST参数
        builder.post(requestBody);

        //构建对象
        Request request = builder.build();
        // 发送请求并获取响应
        try {
            OkHttpClient client = new OkHttpClient();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                // 处理响应结果
                return response.body().string();
                // 在这里可以对返回的数据进行处理或解析
            } else {
                System.out.println(response);
                throw new RuntimeException(response.message());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 可以发送文件
     *
     * @param url
     * @param data
     * @param files
     * @return
     */
    public static String okPost(String url, Map<String, String> data, Map<String, MultipartFile> files) {
        if (data == null) {
            data = new HashMap<>();
        }

        try {
            // 创建 MultipartBody.Builder 对象
            MultipartBody.Builder multipartBuilder = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM);

            // 添加普通表单数据
            for (Map.Entry<String, String> entry : data.entrySet()) {
                multipartBuilder.addFormDataPart(entry.getKey(), entry.getValue());
            }

            // 添加文件
            if (files != null) {
                for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                    MultipartFile file = entry.getValue();
                    if (file != null && !file.isEmpty()) {
                        // 获取文件名
                        String fileName = file.getOriginalFilename();
                        // 创建RequestBody
                        RequestBody fileBody = RequestBody.create(
                                MediaType.parse(file.getContentType()),
                                file.getBytes()
                        );
                        // 添加文件
                        multipartBuilder.addFormDataPart(
                                entry.getKey(),           // 参数名
                                fileName,                 // 文件名
                                fileBody                  // 文件内容
                        );
                    }
                }
            }

            // 构建请求体
            RequestBody requestBody = multipartBuilder.build();

            // 创建请求
            Request request = new Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build();

            // 发送请求
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)      // 设置连接超时
                    .writeTimeout(60, TimeUnit.SECONDS)        // 设置写入超时
                    .readTimeout(60, TimeUnit.SECONDS)         // 设置读取超时
                    .build();

            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                return response.body().string();
            } else {
                throw new RuntimeException("请求失败: " + response.message());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 发送POST JSON请求 请求失败会返回null
     *
     * @param url  地址
     * @param data 参数
     * @return 结果
     */
    public static String okPostJson(String url, Map<String, Object> data) {
        String json = JSON.toJSONString(data);
        //创建OkHttpClient对象
        int cacheTime = 240;
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(cacheTime, TimeUnit.SECONDS)
                .writeTimeout(cacheTime, TimeUnit.SECONDS)
                .readTimeout(cacheTime, TimeUnit.SECONDS)
                .build();
        //创建RequestBody对象，将JSON字符串放入请求体中
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        //创建Request对象，设置URL和请求体
        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();
        //发送请求并获取响应
        try {
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                //处理响应结果
                return response.body().string();
                //在这里可以对返回的数据进行处理或解析
            } else {
                throw new RuntimeException(response.message());
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 发送POST JSON请求 请求失败会返回null
     *
     * @param url  地址
     * @param data 参数
     * @return 结果
     */
    public static byte[] okPostJsonByte(String url, Map<String, Object> data) {
        String json = JSON.toJSONString(data);
        //创建OkHttpClient对象
        OkHttpClient client = new OkHttpClient();
        //创建RequestBody对象，将JSON字符串放入请求体中
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        //创建Request对象，设置URL和请求体
        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();
        //发送请求并获取响应
        try {
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                //处理响应结果
                return response.body().bytes();
                //在这里可以对返回的数据进行处理或解析
            } else {
                throw new RuntimeException(response.message());
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}