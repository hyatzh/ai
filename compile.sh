#!/bin/bash
# 编译Java项目的脚本

# 创建输出目录
mkdir -p target/classes

# 编译所有Java源文件
javac -d target/classes src/main/java/com/geo/*.java

# 检查编译是否成功
if [ $? -eq 0 ]; then
    echo "编译成功！"
    echo "可执行的类文件已生成到 target/classes 目录"
else
    echo "编译失败！"
    exit 1
fi
