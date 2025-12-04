@echo off
echo Setting environment variables and starting Smart Moderator...

set BOT_NAME=<BOT_NAME>
set BOT_ACCESS_TOKEN=<BOT_ACCESS_TOKEN>

echo Starting application...
java -jar ./target/smart-moderator-1.0.0.jar

pause