@echo off
chcp 65001 > nul
echo ================================
echo 知识库评论功能测试
echo ================================
echo.

set JAVA_HOME=C:\Users\Administrator\.jdks\ms-17.0.17
set PATH=%JAVA_HOME%\bin;%PATH%

echo 正在运行测试...
echo.

mvn test -Dtest=KnowledgeCommentTest

echo.
echo ================================
echo 测试完成
echo ================================
pause
