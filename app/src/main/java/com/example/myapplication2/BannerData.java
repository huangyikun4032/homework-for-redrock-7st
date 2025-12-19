package com.example.myapplication2;

import java.util.List;

public class BannerData {
    List<DetailData> data;
    int errorCode;
    String errorMsg;
    static class DetailData{
        int chapterId;
        String chapterName;
        int id;
        String name;
        String subChapterName;
        String url;
        int userId;
    }
}
