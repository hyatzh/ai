package com.geo;

/**
 * 表示地理坐标点
 */
public class Point {
    private double lng;  // 经度
    private double lat;  // 纬度

    /**
     * 构造函数
     * @param longitude 经度
     * @param latitude 纬度
     */
    public Point(double longitude, double latitude) {
        this.lng = longitude;
        this.lat = latitude;
    }

    public Point(String longitude, String latitude) {
        this.lng = Double.parseDouble(longitude);
        this.lat = Double.parseDouble(latitude);
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    /**
     * 返回人类可读的字符串格式
     * @return "经度,纬度" 格式的字符串
     */
    public String humanStr() {
        return lng + "," + lat;
    }

    @Override
    public String toString() {
        return "Point{lng=" + lng + ", lat=" + lat + '}';
    }
}
