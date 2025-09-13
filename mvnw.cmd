@echo off
setlocal
if exist ".mvn\wrapper\maven-wrapper.jar" (
  java -Dmaven.multiModuleProjectDirectory=%CD% -cp ".mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
) else (
  echo Please run: mvn -N io.takari:maven:wrapper
)
