@echo off
chcp 65001 > nul
echo.
echo ═══════════════════════════════════════════════════════════════
echo   KBS 知识库系统 - 功能测试脚本
echo ═══════════════════════════════════════════════════════════════
echo.
echo 【测试选项】
echo   1. 准备测试数据
echo   2. 测试知识点推荐
echo   3. 测试AI对话（基础）
echo   4. 测试AI对话（联网）
echo   5. 测试AI对话（深度推理）
echo   6. 运行完整测试套件
echo   0. 退出
echo.
set /p choice=请选择测试选项（0-6）: 

if "%choice%"=="1" (
    echo.
    echo [运行] 准备测试数据...
    mvn test -Dtest=KnowledgeRecommendationTest#prepareTestData
    goto end
)

if "%choice%"=="2" (
    echo.
    echo [运行] 测试知识点推荐...
    mvn test -Dtest=KnowledgeRecommendationTest#testRecommendation
    goto end
)

if "%choice%"=="3" (
    echo.
    echo [运行] 测试AI对话（基础）...
    mvn test -Dtest=AiChatEnhancedTest#testBasicQuestion
    goto end
)

if "%choice%"=="4" (
    echo.
    echo [运行] 测试AI对话（联网）...
    mvn test -Dtest=AiChatEnhancedTest#testWebSearchQuestion
    goto end
)

if "%choice%"=="5" (
    echo.
    echo [运行] 测试AI对话（深度推理）...
    mvn test -Dtest=AiChatEnhancedTest#testReasoningQuestion
    goto end
)

if "%choice%"=="6" (
    echo.
    echo [运行] 运行完整测试套件...
    mvn test -Dtest=CompleteIntegrationTest
    goto end
)

if "%choice%"=="0" (
    echo.
    echo 退出测试脚本。
    goto end
)

echo.
echo 无效的选项，请重试。
pause

:end
echo.
echo ═══════════════════════════════════════════════════════════════
pause
