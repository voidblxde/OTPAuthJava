@echo off
cd /d "%~dp0smsc-smpp-simulator-main"
java -Djava.net.preferIPv4Stack=true -Djava.util.logging.config.file=conf\logging.properties -jar smppsim.jar conf\smppsim.props
