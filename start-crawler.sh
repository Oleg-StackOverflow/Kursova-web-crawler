#!/bin/sh
# Web Crawler - запуск вузла (Linux / macOS)
cd "$(dirname "$0")"
: "${PORT:=8080}"; : "${NODE_ID:=node-A}"; : "${P2P_TOKEN:=kpi-crawler-net}"; : "${CRAWL_DELAY_MS:=300}"
export PORT NODE_ID P2P_TOKEN CRAWL_DELAY_MS
JAR=web-crawler.jar
[ -f "$JAR" ] || JAR=target/web-crawler.jar
[ -f "$JAR" ] || JAR=target/web-crawler-1.0.0.jar
if ! command -v java >/dev/null 2>&1; then echo "Не знайдено Java. Встановіть Java 17 або новішу."; exit 1; fi
echo "Запуск Web Crawler (вузол $NODE_ID, порт $PORT). Відкрийте http://localhost:$PORT"
exec java -jar "$JAR"
