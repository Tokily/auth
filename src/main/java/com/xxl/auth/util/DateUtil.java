package com.xxl.auth.util;

import org.apache.commons.lang3.time.DateUtils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 时间相关工具
 */
public class DateUtil {

    /**
     * 获取两时间相差毫秒
     *
     * @param before 前一时间
     * @param after  后一时间
     * @return 相差毫秒
     */
    public static Long getDiffMsBetweenDate(Date before, Date after) {

        //前后时间均不能为空，为空则返回0
        if (before == null || after == null) {
            return null;
        }

        //计算时间差
        return after.getTime() - before.getTime();
    }

    /**
     * 获取两时间差
     *
     * @param before 前一时间
     * @param after  后一时间
     * @param unit   时间单位（默认毫秒）
     * @return 时间差
     */
    public static Long getDiffBetweenDate(Date before, Date after, TimeUnit unit) {

        //获取两时间差
        Long diffMs = getDiffMsBetweenDate(before, after);

        //整理单位
        return msTransform(diffMs, unit);
    }

    /**
     * 毫秒转化为其他时间
     *
     * @param ms   毫秒
     * @param unit 时间单位
     * @return 其他时间单位时间
     */
    public static Long msTransform(Long ms, TimeUnit unit) {

        //基本校验
        if (ms == null || ms.longValue() == 0l || unit == null) {
            return ms;
        }

        //默认毫秒
        switch (unit) {
            case SECONDS:
                return ms / 1000;
            case MINUTES:
                return ms / 1000 / 60;
            case HOURS:
                return ms / 1000 / 60 / 60;
            case DAYS:
                return ms / 1000 / 60 / 60 / 24;
            default:
                return ms;
        }
    }

    /**
     * 获取当前时间搓
     *
     * @return 当前时间搓
     */
    public static Long getCurrentTime() {
        return System.currentTimeMillis();
    }

    /**
     * 获取某时间后一时间
     *
     * @param date     目标时间
     * @param time     时间间隔
     * @param timeUnit 时间单位
     * @return 后一时间
     */
    public static Date dateAdd(Date date, Integer time, TimeUnit timeUnit) {

        //基本校验
        if (date == null || time == null || timeUnit == null) {
            return date;
        }

        //某时间后一个时间
        switch (timeUnit) {
            case MILLISECONDS:
                return DateUtils.addMilliseconds(date, time);
            case SECONDS:
                return DateUtils.addSeconds(date, time);
            case MINUTES:
                return DateUtils.addMinutes(date, time);
            case HOURS:
                return DateUtils.addHours(date, time);
            case DAYS:
                return DateUtils.addDays(date, time);
        }

        return null;
    }

    /**
     * 获取当前时间后一时间
     *
     * @param time     时间间隔
     * @param timeUnit 时间单位
     * @return 后一时间
     */
    public static Date currentAdd(Integer time, TimeUnit timeUnit) {
        Date date = new Date();

        if (time == null || timeUnit == null) {
            return date;
        }

        return dateAdd(date, time, timeUnit);
    }

}
