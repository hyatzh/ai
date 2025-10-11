package com.geo;

import java.util.List;

import static java.lang.Math.*;

/**
 * 地理计算工具类
 */
public class GeoUtils {
    
    // 地球半径（公里）
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * 计算多个点的地理中心
     * @param points 点集合
     * @return 中心点
     */
    public static Point centerGeolocation(List<Point> points) {
        double x = 0;
        double y = 0;
        double z = 0;
        int length = points.size();

        for (Point point : points) {
            double lon = toRadians(point.getLng());
            double lat = toRadians(point.getLat());
            
            x += cos(lat) * cos(lon);
            y += cos(lat) * sin(lon);
            z += sin(lat);
        }

        x = x / length;
        y = y / length;
        z = z / length;

        double centralLongitude = toDegrees(atan2(y, x));
        double centralSquareRoot = sqrt(x * x + y * y);
        double centralLatitude = toDegrees(atan2(z, centralSquareRoot));

        return new Point(round(centralLongitude, 6), round(centralLatitude, 6));
    }

    /**
     * 根据起点、距离和方向计算目标点
     * @param originPoint 参考原点
     * @param km 移动距离（公里）
     * @param bearing 方向，0:北 90:东 180:南 270:西
     * @return 计算后的点
     */
    public static Point calcPointByDistance(Point originPoint, double km, double bearing) {
        Double lat = null;
        Double lng = null;

        // 特殊方向处理，保持经度或纬度不变
        if (bearing == 0) {
            lng = originPoint.getLng();
        } else if (bearing == 90) {
            lat = originPoint.getLat();
        }

        // 使用Haversine公式计算目标点
        Point calculatedPoint = calculateDestinationPoint(originPoint, km, bearing);
        
        return new Point(
            lng != null ? lng : round(calculatedPoint.getLng(), 6),
            lat != null ? lat : round(calculatedPoint.getLat(), 6)
        );
    }

    /**
     * 计算从起点沿着给定方位角移动指定距离后的目标点
     * @param start 起点
     * @param distanceKm 距离（公里）
     * @param bearing 方位角（度）
     * @return 目标点
     */
    private static Point calculateDestinationPoint(Point start, double distanceKm, double bearing) {
        double lat1 = toRadians(start.getLat());
        double lon1 = toRadians(start.getLng());
        double bearingRad = toRadians(bearing);
        double angularDistance = distanceKm / EARTH_RADIUS_KM;

        double lat2 = asin(sin(lat1) * cos(angularDistance) +
                          cos(lat1) * sin(angularDistance) * cos(bearingRad));

        double lon2 = lon1 + atan2(sin(bearingRad) * sin(angularDistance) * cos(lat1),
                                   cos(angularDistance) - sin(lat1) * sin(lat2));

        // 标准化经度到 -180 到 180 度范围
        lon2 = ((lon2 + 3 * PI) % (2 * PI)) - PI;

        return new Point(toDegrees(lon2), toDegrees(lat2));
    }

    /**
     * 四舍五入到指定小数位
     * @param value 值
     * @param places 小数位数
     * @return 四舍五入后的值
     */
    private static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        
        long factor = (long) Math.pow(10, places);
        double tmp = value * factor;
        long tmpLong = Math.round(tmp);
        return (double) tmpLong / factor;
    }
}
