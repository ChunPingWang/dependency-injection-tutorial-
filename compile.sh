#!/bin/bash
# 編譯 Dependency Injection 教學範例
# 用法: ./compile.sh

set -e

echo "=== 編譯 DI 教學範例 ==="

# 清理
rm -rf out
mkdir -p out

# 找出所有 Java 檔案（排除 Spring 相關，因為需要外部依賴）
SOURCES=$(find src -name "*.java" \
    ! -path "*/springinjection/*" \
    ! -path "*/NoDependencyInjectionTest.java" \
    ! -path "*/ConstructorInjectionTest.java" \
    ! -path "*/InterfaceInjectionTest.java" \
    ! -path "*/SpringInjectionTest.java")

echo "編譯檔案："
echo "$SOURCES" | tr ' ' '\n' | sed 's/^/  /'

javac -d out $SOURCES

echo ""
echo "=== 編譯成功！ ==="
echo ""
echo "執行示範：  java -cp out com.example.di.DemoApplication"
echo "執行測試：  java -cp out com.example.di.TestRunner"
