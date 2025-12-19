package com.example.myapplication2;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private final String mUrl = "https://wanandroid.com/popular/column/json";
    private TextView mTvContent;
    private TextView mTvContent2;
    private TextView mTvContent3;
    private Button mBtnRequest;
    private Handler mHandler;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mHandler = new MyHandler();
        initView();
        initClick();
    }
    private void initView() {
        mTvContent = findViewById(R.id.tv_net_content);
        mTvContent2 = findViewById(R.id.tv_net_content2);
        mTvContent3 = findViewById(R.id.tv_net_content3);
        mBtnRequest = findViewById(R.id.btn_net_request);
    }
    private void initClick() {
        mBtnRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendGetRequest(mUrl);
            }
        });
    }
    private void sendGetRequest(String mUrl) {
        // lambda表达式，相当于new Runnable并重写⽅法
        new Thread(
                () -> {
                    try {
                        URL url = new URL(mUrl);
                        HttpURLConnection connection =
                                (HttpURLConnection)url.openConnection();
                        connection.setConnectTimeout(8000); // 设置最⼤连接时间，单位为ms
                        connection.setReadTimeout(8000); // 设置最⼤的读取时间，单位为ms
                        connection.setRequestProperty("Accept-Language","zh-CN,zh;q=0.9");
                        connection.setRequestProperty("Accept-Encoding","gzip,deflate");
                        connection.connect(); // 正是连接
                        InputStream inputStream = connection.getInputStream();// 从接⼝处获取
                        String responseData = StreamToString(inputStream); //这⾥就是服务器返回的数据
                        //handler
                        Message message = new Message();
                        message.obj = responseData;
                        mHandler.sendMessage(message);
                        Log.d("sendGetRequest", responseData);
                    } catch (Exception e) {
                        Log.w("sendGetRequest",e);
                    }
                }
        ).start();
    }
    private String StreamToString(InputStream inputStream) {
        StringBuilder stringBuilder = new StringBuilder(); // 新建StringBuilder⽤于拼接字符串
        String oneLine; // 流转为字符串的⼀⾏
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        try {
            while ((oneLine = reader.readLine()) != null) { // 读取⼀⾏
                stringBuilder.append(oneLine).append('\n'); // 进⾏拼接
            }
        } catch (Exception e) {
            Log.w("StreamToStringStringBuilder",e);
        } finally {
            try {
                inputStream.close(); // 关闭InputStream
            } catch (IOException e) {
                Log.w("StreamToStringStringBuilderIO", e);            }
        }
        return stringBuilder.toString(); // 返回拼接好的字符串
    }
    private class MyHandler extends Handler {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            String responseData = msg.obj.toString();
            setText(decodeJson(responseData));
        }
    }
    private void setText(BannerData bannerData) {
        mTvContent.setText(bannerData.data.get(0).name);
        mTvContent2.setText(bannerData.data.get(1).name);
        mTvContent3.setText(bannerData.data.get(2).name);
    }
    private BannerData decodeJson(String data) {
        BannerData bannerData = new BannerData();
        bannerData.data = new ArrayList<>();
        try {
            JSONObject jsonObject = new JSONObject(data);
            bannerData.errorCode = jsonObject.getInt("errorCode");
            bannerData.errorMsg = jsonObject.getString("errorMsg");
            JSONArray jsonArray = jsonObject.getJSONArray("data");
            BannerData.DetailData detailData;
            for (int i = 0;i < jsonArray.length();i++){
                detailData = new BannerData.DetailData();
                JSONObject singleData = jsonArray.getJSONObject(i);
                detailData.chapterId=singleData.getInt("chapterId");
                detailData.chapterName = singleData.getString("chapterName");
                detailData.id = singleData.getInt("id");
                detailData.name = singleData.getString("name");
                detailData.subChapterName = singleData.getString("subChapterName");
                detailData.url = singleData.getString("url");
                detailData.userId = singleData.getInt("userId");
                bannerData.data.add(detailData);
            }
        } catch (Exception e) {
            Log.w("decodeJsonError", e);
        }
        return bannerData;
    }
}