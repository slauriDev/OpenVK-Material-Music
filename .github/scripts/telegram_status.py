#!/usr/bin/env python3
import argparse
import html
import json
import os
import sys
import urllib.parse
import urllib.request
from pathlib import Path
import subprocess

API = "https://api.telegram.org/bot" + os.environ["TELEGRAM_BOT_TOKEN"] + "/"
CHAT_ID = os.environ["TELEGRAM_DM_CHAT_ID"]
MESSAGE_ID = os.environ.get("TELEGRAM_STATUS_MESSAGE_ID")

STAGES = [
    "Подготовка окружения",
    "Checkout исходников",
    "Настройка Java",
    "Настройка Android SDK",
    "Установка SDK-компонентов",
    "Подготовка Gradle",
    "Проверка окружения",
    "Восстановление ключа подписи",
    "Сборка APK",
    "Упаковка APK",
    "Проверка ZIP-архива",
    "Подготовка описания релиза",
    "Публикация в канал",
]

def request(method, fields, file_path=None):
    if file_path:
        boundary = "----OpenVKTelegramBoundary"
        body = bytearray()
        for key, value in fields.items():
            body.extend(f"--{boundary}\r\n".encode())
            body.extend(f'Content-Disposition: form-data; name="{key}"\r\n\r\n'.encode())
            body.extend(str(value).encode())
            body.extend(b"\r\n")
        body.extend(f"--{boundary}\r\n".encode())
        body.extend(f'Content-Disposition: form-data; name="document"; filename="{Path(file_path).name}"\r\n'.encode())
        body.extend(b"Content-Type: text/plain\r\n\r\n")
        body.extend(Path(file_path).read_bytes())
        body.extend(f"\r\n--{boundary}--\r\n".encode())
        req = urllib.request.Request(API + method, data=bytes(body), headers={"Content-Type": f"multipart/form-data; boundary={boundary}"})
    else:
        data = urllib.parse.urlencode(fields).encode()
        req = urllib.request.Request(API + method, data=data)
    with urllib.request.urlopen(req, timeout=30) as response:
        result = json.loads(response.read().decode())
    if not result.get("ok"):
        raise RuntimeError(result)
    return result["result"]

def run_metadata():
    workflow = os.environ.get("GITHUB_WORKFLOW", "Android CI")
    run_number = os.environ.get("GITHUB_RUN_NUMBER", "?")
    run_id = os.environ.get("GITHUB_RUN_ID", "")
    repository = os.environ.get("GITHUB_REPOSITORY", "")
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    sha = os.environ.get("GITHUB_SHA", "")
    short_sha = sha[:8] if sha else "unknown"
    run_url = f"{server}/{repository}/actions/runs/{run_id}" if run_id and repository else ""
    commit_url = f"{server}/{repository}/commit/{sha}" if sha and repository else ""
    try:
        subject = subprocess.check_output(
            ["git", "log", "-1", "--format=%s", sha or "HEAD"],
            text=True, stderr=subprocess.DEVNULL
        ).strip()
    except Exception:
        subject = os.environ.get("GITHUB_EVENT_NAME", "Запуск workflow")
    return workflow, run_number, run_url, short_sha, commit_url, subject


def render(current=None, failed=None):
    workflow, run_number, run_url, short_sha, commit_url, subject = run_metadata()
    workflow_line = f"<b>{html.escape(workflow)}</b> · <b>#{html.escape(run_number)}</b>"
    if run_url:
        workflow_line = f'<a href="{html.escape(run_url, quote=True)}">{workflow_line}</a>'
    commit_line = f'Commit: <a href="{html.escape(commit_url, quote=True)}">{html.escape(short_sha)}</a>' if commit_url else f"Commit: <code>{html.escape(short_sha)}</code>"
    lines = [
        "<b>OpenVK Material Music</b>",
        workflow_line,
        commit_line,
        html.escape(subject),
        "",
    ]
    for index, stage in enumerate(STAGES):
        if failed:
            mark = "❌" if stage == failed else ("✅" if index < STAGES.index(failed) else "▫️")
        elif current is None:
            mark = "✅"
        else:
            current_index = STAGES.index(current)
            mark = "✅" if index < current_index else ("⏳" if index == current_index else "▫️")
        lines.append(f"{mark} {html.escape(stage)}")
    return "\n".join(lines)

def edit(text):
    request("editMessageText", {
        "chat_id": CHAT_ID,
        "message_id": MESSAGE_ID,
        "text": text,
        "parse_mode": "HTML",
        "disable_web_page_preview": "true",
    })

parser = argparse.ArgumentParser()
parser.add_argument("action", choices=["start", "update", "finish", "fail"])
parser.add_argument("--stage")
parser.add_argument("--log")
parser.add_argument("--run-url", default="")
args = parser.parse_args()

if args.action == "start":
    result = request("sendMessage", {
        "chat_id": CHAT_ID,
        "text": render(STAGES[0]),
        "parse_mode": "HTML",
        "disable_web_page_preview": "true",
    })
    message_id = str(result["message_id"])
    output = os.environ.get("GITHUB_OUTPUT")
    if output:
        with open(output, "a") as stream:
            stream.write(f"message_id={message_id}\n")
    env_file = os.environ.get("GITHUB_ENV")
    if env_file:
        with open(env_file, "a") as stream:
            stream.write(f"TELEGRAM_STATUS_MESSAGE_ID={message_id}\n")
    print(message_id)
elif args.action == "update":
    edit(render(args.stage))
elif args.action == "finish":
    edit("<b>OpenVK Material Music · Android CI</b>\n\n" + "\n".join("✅ " + html.escape(s) for s in STAGES) + "\n\n<b>Сборка успешно завершена.</b>")
elif args.action == "fail":
    failed = args.stage or "Подготовка окружения"
    log_text = ""
    if args.log and Path(args.log).is_file():
        log_text = Path(args.log).read_text(errors="replace")
    prefix = render(failed, failed=failed) + f"\n\n<b>Ошибка на шаге:</b> {html.escape(failed)}"
    if args.run_url:
        prefix += f'\n<a href="{html.escape(args.run_url, quote=True)}">Открыть запуск GitHub Actions</a>'
    if log_text and len(log_text) <= 2600:
        text = prefix + "\n\n<pre>" + html.escape(log_text[-2600:]) + "</pre>"
    elif log_text:
        text = prefix + "\n\nПолный вывод шага приложен отдельным LOG-файлом."
    else:
        text = prefix + "\n\nПодробный вывод доступен в журнале GitHub Actions."
    edit(text[:4000])
    if log_text and len(log_text) > 2600 and args.log:
        request("sendDocument", {
            "chat_id": CHAT_ID,
            "reply_to_message_id": MESSAGE_ID,
            "caption": "Полный лог шага: " + failed,
        }, args.log)
