//package com.sky.test;
//
//
//import org.apache.http.client.methods.CloseableHttpResponse;
//import org.apache.http.client.methods.HttpGet;
//import org.apache.http.impl.client.CloseableHttpClient;
//import org.apache.http.impl.client.HttpClients;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.io.IOException;
//
//@SpringBootTest
//public class HttpClientTest {
//    /**
//     *测试通过HttpClient发送GET方式的请求
//     */
//    //@Test
//    public void testGET() throws IOException {
//        //创建httpclient对象
//        CloseableHttpClient httpClient= HttpClients.createDefault();
//        //TODO 创建请求对象,或许代表动作本身
//        HttpGet httpGet=new HttpGet("http://localhost:8080/user/shop/status");
//        //发送请求，接受响应结果
//        CloseableHttpResponse response=httpClient.execute(httpGet);
//        //获取服务端的返回的状态码
//        int statusCode=response.getStatusLine().getStatusCode();
//        System.out.print("服务端返回的状态码为"+statusCode);
//        response.close();
//        httpClient.close();
//    }
//}
