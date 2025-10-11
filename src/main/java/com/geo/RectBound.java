package com.geo;

/**
 * 矩形边界
 */
public class RectBound {
    private Double top;      // 上边界, 纬度
    private Double bottom;   // 下边界, 纬度
    private Double right;    // 右边界, 经度
    private Double left;     // 左边界, 经度

    public RectBound() {
    }

    public Double getTop() {
        return top;
    }

    public void setTop(Double top) {
        this.top = top;
    }

    public Double getBottom() {
        return bottom;
    }

    public void setBottom(Double bottom) {
        this.bottom = bottom;
    }

    public Double getRight() {
        return right;
    }

    public void setRight(Double right) {
        this.right = right;
    }

    public Double getLeft() {
        return left;
    }

    public void setLeft(Double left) {
        this.left = left;
    }
}
