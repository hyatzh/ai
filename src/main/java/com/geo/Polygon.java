package com.geo;

import java.util.List;

/**
 * 多边形类
 */
public class Polygon {
    private List<Point> points;  // 轮廓坐标
    private RectBound bound;     // 最小矩形边界, 优化域内检测用

    public Polygon(List<Point> points) {
        this.points = points;
        this.bound = getBound(points);
    }

    /**
     * 获取多边形的最小矩形边界
     * @param points 多边形的点集合
     * @return 矩形边界
     */
    public static RectBound getBound(List<Point> points) {
        RectBound rb = new RectBound();
        rb.setTop(points.get(0).getLat());
        rb.setBottom(points.get(0).getLat());
        rb.setLeft(points.get(0).getLng());
        rb.setRight(points.get(0).getLng());

        for (Point point : points) {
            double lng = point.getLng();
            double lat = point.getLat();

            if (lat > rb.getTop()) {
                rb.setTop(lat);
            } else if (lat < rb.getBottom()) {
                rb.setBottom(lat);
            }

            if (lng > rb.getRight()) {
                rb.setRight(lng);
            } else if (lng < rb.getLeft()) {
                rb.setLeft(lng);
            }
        }

        return rb;
    }

    /**
     * 检查点是否在矩形边界内
     * @param point 待检查的点
     * @return true如果点在矩形边界内
     */
    public boolean checkPointInRect(Point point) {
        RectBound rb = this.bound;
        return rb.getRight() >= point.getLng() && point.getLng() >= rb.getLeft()
                && rb.getBottom() <= point.getLat() && point.getLat() <= rb.getTop();
    }

    /**
     * 检查点是否在多边形内 (射线法)
     * @param point 待检查的点
     * @param withRect 是否开启矩形优化, 对于未知点位的判断会起到加速作用
     * @return true如果点在多边形内
     */
    public boolean checkPointInPolygon(Point point, boolean withRect) {
        if (withRect && !checkPointInRect(point)) {
            return false;
        }

        List<Point> points = this.points;
        int pointsLength = points.size();
        Point p = point;
        Point p1 = points.get(0);
        boolean flag = false;

        for (int i = 1; i < pointsLength; i++) {
            Point p2 = points.get(i);
            
            // 检查点是否恰好在多边形顶点上
            if ((p.getLng() == p1.getLng() && p.getLat() == p1.getLat()) 
                || (p.getLng() == p2.getLng() && p.getLat() == p2.getLat())) {
                return true;
            }

            // 射线法判断
            if ((p2.getLat() < p.getLat() && p.getLat() <= p1.getLat() 
                || p2.getLat() >= p.getLat() && p.getLat() > p1.getLat())
                && (p1.getLng() >= p.getLng() || p2.getLng() >= p.getLng())) {
                
                double x;
                if (p2.getLat() == p1.getLat()) {
                    x = (p1.getLng() + p2.getLng()) / 2;
                } else {
                    x = p2.getLng() - (p2.getLat() - p.getLat()) * (p2.getLng() - p1.getLng()) 
                        / (p2.getLat() - p1.getLat());
                }

                if (x == p.getLng()) {
                    return true;
                }
                if (x > p.getLng()) {
                    flag = !flag;
                }
            }
            p1 = p2;
        }

        return flag;
    }

    public List<Point> getPoints() {
        return points;
    }

    public RectBound getBound() {
        return bound;
    }
}
