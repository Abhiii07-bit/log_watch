@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="." (SET "APP_HOME=%__MVNW_ARG0__%") ELSE (
  @SET MAVEN_WRAPPER_JAR=%~dp0.mvn\wrapper\maven-wrapper.jar
  @SET MAVEN_WRAPPER_PROPERTIES=%~dp0.mvn\wrapper\maven-wrapper.properties
  @CALL "%~dp0" SETLOCAL
)

@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@SET DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"

@FOR /F "usebackq tokens=1,2 delims==" %%A IN ("%MAVEN_WRAPPER_PROPERTIES%") DO (
    @IF "%%A"=="wrapperUrl" SET DOWNLOAD_URL=%%B
)

@IF NOT EXIST "%MAVEN_WRAPPER_JAR%" (
    @IF NOT "%MVNW_REPOURL%"=="" (SET DOWNLOAD_URL="%MVNW_REPOURL%/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar")
    @ECHO Downloading Maven Wrapper...
    @POWERSHELL -Command "&{[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $webclient=New-Object System.Net.WebClient; if (!([string]::IsNullOrEmpty('%MVNW_USERNAME%') -and [string]::IsNullOrEmpty('%MVNW_PASSWORD%'))) { $webclient.Credentials=New-Object System.Net.NetworkCredential('%MVNW_USERNAME%','%MVNW_PASSWORD%'); } $webclient.DownloadFile('%DOWNLOAD_URL%','%MAVEN_WRAPPER_JAR%')}"
)

@IF ERRORLEVEL 1 goto error
@"%JAVA_HOME%\bin\java.exe" ^
  "-classpath" "%MAVEN_WRAPPER_JAR%" ^
  "%WRAPPER_LAUNCHER%" %MAVEN_CONFIG% %*
@IF ERRORLEVEL 1 goto error
@GOTO end

:error
@ECHO Exit code: %ERRORLEVEL%
@EXIT /B %ERRORLEVEL%

:end
