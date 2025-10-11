# 地理点分割工具 (Java版本)

这是一个地理点分割工具的Java实现，用于在指定的多边形区域内按照给定间隔生成网格点。

## 功能特性

- 支持任意多边形区域的点分割
- 使用射线法判断点是否在多边形内
- 支持矩形边界优化，提升检测性能
- 支持禁止区域（可选）
- 纯Java实现，无需外部地理库依赖

## 项目结构

```
.
├── pom.xml                                    # Maven配置文件
├── README_JAVA.md                             # 说明文档
└── src
    └── main
        └── java
            └── com
                └── geo
                    ├── GeoPointSplitter.java  # 主类
                    ├── GeoUtils.java          # 地理计算工具类
                    ├── Point.java             # 点类
                    ├── Polygon.java           # 多边形类
                    └── RectBound.java         # 矩形边界类
```

## 编译项目

确保已安装 Maven 和 JDK 8 或更高版本。

```bash
# 编译项目
mvn clean compile

# 打包项目（生成jar文件）
mvn clean package
```

编译完成后，会在 `target` 目录下生成两个jar文件：
- `geo-point-splitter-1.0.jar` - 普通jar
- `geo-point-splitter-1.0-jar-with-dependencies.jar` - 包含所有依赖的可执行jar

## 使用方法

### 方式一：使用maven exec插件运行

```bash
mvn exec:java -Dexec.mainClass="com.geo.GeoPointSplitter" -Dexec.args="-a '118.263818,37.261107;118.645593,37.278592;118.961449,37.353407;118.93673,37.547467;118.493157,37.543112;118.471185,37.286241;118.653832,37.279139'"
```

### 方式二：使用编译后的class文件运行

```bash
cd target/classes
java com.geo.GeoPointSplitter -a '118.263818,37.261107;118.645593,37.278592;118.961449,37.353407;118.93673,37.547467;118.493157,37.543112;118.471185,37.286241;118.653832,37.279139'
```

### 方式三：使用打包后的jar文件运行

```bash
java -cp target/geo-point-splitter-1.0.jar com.geo.GeoPointSplitter -a '118.263818,37.261107;118.645593,37.278592;118.961449,37.353407;118.93673,37.547467;118.493157,37.543112;118.471185,37.286241;118.653832,37.279139'
```

## 参数说明

- `-a` : 区域边界的经纬度集合，格式为 "经度1,纬度1;经度2,纬度2;..."

## 输出说明

程序会输出：
1. 输入的参数信息
2. 生成的每个点的坐标（格式：经度,纬度）
3. 生成点的总数量

## 核心算法

### 1. 射线法判断点是否在多边形内
使用射线法（Ray Casting Algorithm）判断点是否在多边形内部。

### 2. 地理距离计算
使用 Haversine 公式计算地球表面两点间的距离，并计算从起点沿指定方向移动指定距离后的目标点坐标。

### 3. 矩形边界优化
先计算多边形的最小外接矩形，在判断点是否在多边形内之前，先判断是否在矩形内，提升性能。

## 技术栈

- Java 8+
- Maven 3.x
- 纯Java实现，无外部地理库依赖

## 与Python版本的对应关系

| Python文件/类 | Java文件/类 |
|--------------|------------|
| geo.py | 多个Java文件 |
| Point | Point.java |
| RectBound | RectBound.java |
| Polygon | Polygon.java |
| center_geolocation() | GeoUtils.centerGeolocation() |
| calc_point_by_distance() | GeoUtils.calcPointByDistance() |
| split_points() | GeoPointSplitter.splitPoints() |
| main() | GeoPointSplitter.main() |

## 许可证

本项目基于原Python版本转换而来。
