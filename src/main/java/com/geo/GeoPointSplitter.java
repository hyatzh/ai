package com.geo;

import java.util.ArrayList;
import java.util.List;

/**
 * 地理点分割器 - 在指定边界内按间隔生成网格点
 */
public class GeoPointSplitter {

    /**
     * 在边界内分割生成点
     * @param boundary 边界字符串，格式："lng1,lat1;lng2,lat2;..."
     * @param kilometers 切点间隔（km）
     * @param forbiddenPolygon 绕过区域（可选，一般用不到）
     * @return 生成的点集合
     */
    public static List<Point> splitPoints(String boundary, int kilometers, Polygon forbiddenPolygon) {
        List<Point> totalPoints = new ArrayList<>();
        
        // 解析边界字符串
        String[] pointStrings = boundary.split(";");
        List<Point> boundaryPoints = new ArrayList<>();
        for (String pointStr : pointStrings) {
            String[] coords = pointStr.split(",");
            boundaryPoints.add(new Point(coords[0], coords[1]));
        }

        // 创建多边形
        Polygon polygon = new Polygon(boundaryPoints);
        RectBound bound = polygon.getBound();
        Point lbPoint = new Point(bound.getLeft(), bound.getBottom());

        // 从左下角开始，沿纬度方向遍历
        for (int kilometers1 = 0; kilometers1 < 100000; kilometers1 += kilometers) {
            Point point1 = GeoUtils.calcPointByDistance(lbPoint, kilometers1, 0);
            
            // 如果超过上边界则停止
            if (point1.getLat() >= bound.getTop()) {
                break;
            }

            // 同一条纬线的经纬度点
            List<Point> latPoints = new ArrayList<>();
            
            // 沿经度方向遍历
            for (int kilometers2 = 0; kilometers2 < 100000; kilometers2 += kilometers) {
                Point point = GeoUtils.calcPointByDistance(point1, kilometers2, 90);
                
                // 检查是否在禁止区域内
                if (forbiddenPolygon != null && forbiddenPolygon.checkPointInPolygon(point, false)) {
                    continue;
                }

                // 检查是否在目标多边形内
                if (polygon.checkPointInPolygon(point, false)) {
                    latPoints.add(point);
                }

                // 如果超过右边界则停止
                if (point.getLng() >= bound.getRight()) {
                    break;
                }
            }

            totalPoints.addAll(latPoints);
        }

        // 区域面积太小无法分割，取中心点
        if (totalPoints.isEmpty()) {
            Point centerPoint = GeoUtils.centerGeolocation(boundaryPoints);
            if (polygon.checkPointInPolygon(centerPoint, false)) {
                totalPoints.add(centerPoint);
            }
        }

        return totalPoints;
    }

    /**
     * 重载方法，不指定禁止区域
     */
    public static List<Point> splitPoints(String boundary, int kilometers) {
        return splitPoints(boundary, kilometers, null);
    }

    /**
     * 主函数 - 命令行入口
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 解析命令行参数
        String boundary = null;
        
        for (int i = 0; i < args.length; i++) {
            if ("-a".equals(args[i]) && i + 1 < args.length) {
                boundary = args[i + 1];
                break;
            }
        }

        if (boundary == null || boundary.isEmpty()) {
            System.err.println("错误：请使用 -a 参数指定区域边界的经纬度集合");
            System.err.println("用法：java -cp target/geo-point-splitter-1.0.jar com.geo.GeoPointSplitter -a '经度1,纬度1;经度2,纬度2;...'");
            System.err.println("示例：java -cp target/geo-point-splitter-1.0.jar com.geo.GeoPointSplitter -a '118.263818,37.261107;118.645593,37.278592;118.961449,37.353407;118.93673,37.547467;118.493157,37.543112;118.471185,37.286241;118.653832,37.279139'");
            System.exit(1);
        }

        System.out.println("参数：" + boundary);
        
        // 分割点，间隔1公里
        List<Point> points = splitPoints(boundary, 1);
        
        // 输出结果
        for (Point point : points) {
            System.out.println(point.humanStr());
        }
        
        System.out.println(points.size());
    }
}
