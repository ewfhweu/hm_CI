package com.hmdp;

import com.hmdp.dto.PageResult;
import com.hmdp.entity.User;
import com.hmdp.service.IUserService;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.List;

@SpringBootTest(classes = UserServiceApplication.class)
public class UserLoginBatch {

    @Autowired
    private IUserService userService;

    @Test
    public void function() {
        String loginUrl = "http://localhost:8082/user/login"; // 改成实际路径
        String tokenFilePath = "tokens.txt"; // 存储Token的文件路径

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tokenFilePath))) {

            HttpClient httpClient = HttpClients.createDefault();

            int batchSize = 1000; // 每次处理 1k 个用户
            int pageNo = 1;

            while (true) {
                // 分页获取用户
                PageResult pageResult = userService.listByPage(pageNo, batchSize);
                List<User> users = pageResult.getRecords();
                if (users == null || users.isEmpty()) {
                    break; // 没有更多用户
                }
                pageNo++;

                for (User user : users) {
                    String phoneNumber = user.getPhone();

                    // 构建请求体
                    JSONObject jsonRequest = new JSONObject();
                    jsonRequest.put("phone", phoneNumber);
                    // 如果需要验证码，可以加上 jsonRequest.put("code", "123456");

                    HttpPost httpPost = new HttpPost(loginUrl);
                    httpPost.setEntity(new StringEntity(
                            jsonRequest.toString(),
                            ContentType.APPLICATION_JSON
                    ));

                    // 发送请求
                    HttpResponse response = httpClient.execute(httpPost);

                    if (response.getStatusLine().getStatusCode() == 200) {
                        String responseString = EntityUtils.toString(response.getEntity());
                        String token = parseTokenFromJson(responseString);
                        if (token != null) {
                            System.out.println("手机号 " + phoneNumber + " 登录成功，Token: " + token);
                            writer.write(token);
                            writer.newLine();
                        } else {
                            System.out.println("手机号 " + phoneNumber + " 登录失败，未获取到 Token");
                        }
                    } else {
                        System.out.println("手机号 " + phoneNumber + " 登录失败，HTTP状态码："
                                + response.getStatusLine().getStatusCode());
                    }
                }

                writer.flush(); // 每页处理完就 flush 一次
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 解析JSON响应获取token
    private static String parseTokenFromJson(String json) {
        try {
            JSONObject jsonObject = new JSONObject(json);
            if (jsonObject.optBoolean("success")) {
                return jsonObject.optString("data", null);
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
