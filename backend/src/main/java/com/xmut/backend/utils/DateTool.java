package com.xmut.backend.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class DateTool {

    /**
     * 返回当前时间
     *
     * @return yyyy-MM-dd HH:mm:ss
     */
    public static String getCurrTime() {
        SimpleDateFormat longFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        return longFormat.format(calendar.getTime());
    }
}
