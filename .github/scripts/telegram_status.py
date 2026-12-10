#!/usr/bin/env python3
import argparse
import html
import json
import os
import subprocess
import sys
import time
import urllib.parse
import urllib.request
from pathlib import Path

API = "https://api.telegram.org/bot" + os.environ["TELEGRAM_BOT_TOKEN"] + "/"
CHAT_ID = os.environ["TELEGRAM_DM_CHAT_ID"]
MESSAGE_ID = os.environ.get("TELEGRAM_STATUS_MESSAGE_ID")
STAGES = [
    "Подготовка окружения", "Checkout исходников", "Настройка Java",
    "Настройка Android SDK", "Установка SDK-компонентов", "Подготовка Gradle",
    "Проверка окружения", "Восстановление ключа подписи", "Сборка APK",
    "Упаковка APK", "Проверка ZIP-архива", "Подготовка описания релиза",
    "Публикация в канал",
]
SPINNER = "-\\|/"
STATE_DIR = Path(os.environ.get("RUNNER_TEMP", "/tmp"))
STATE_FILE = STATE_DIR / "telegram-status-state.json"
PID_FILE = STATE_DIR / "telegram-status-spinner.pid"

def request(method, fields, file_path=None):
    if file_path:
        boundary = "----OpenVKTelegramBoundary"
        body = bytearray()
        for key, value in fields.items():
            body.extend(f"--{boundary}\\r\\n".encode())
            body.extend(f'Content-Disposition: form-data; name="{key}"\\r\\n\\r\\n'.encode())
            body.extend(str(value).encode())
            body.extend(b"\\r\\n")
        body.extend(f"--{boundary}\\r\\n".encode())
        body.extend(f'Content-Disposition: form-data; name="document"; filename="{Path(file_path).name}"\\r\\n'.encode())
        body.extend(b"Content-Type: text/plain\\r\\n\\r\\n")
        body.extend(Path(file_path).read_bytes())
        body.extend(f"\\r\\n--{boundary}--\\r\\n".encode())
        req = urllib.request.Request(API + method, data=bytes(body), headers={"Content-Type": f"multipart/form-data; boundary={boundary}"})
    else:
        req = urllib.request.Request(API + method, data=urllib.parse.urlencode(fields).encode())
    with urllib.request.urlopen(req, timeout=30) as response:
        result = json.loads(response.read().decode())
    if not result.get("ok"):
        raise RuntimeError(result)
    return result["result"]

def metadata():
    workflow = os.environ.get("GITHUB_WORKFLOW", "Android CI")
    number = os.environ.get("GITHUB_RUN_NUMBER", "?")
    run_id = os.environ.get("GITHUB_RUN_ID", "")
    repo = os.environ.get("GITHUB_REPOSITORY", "")
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    sha = os.environ.get("GITHUB_SHA", "")
    run_url = f"{server}/{repo}/actions/runs/{run_id}" if run_id and repo else ""
    commit_url = f"{server}/{repo}/commit/{sha}" if sha and repo else ""
    try:
        subject = subprocess.check_output(["git", "log", "-1", "--format=%s", sha or "HEAD"], text=True, stderr=subprocess.DEVNULL).strip()
    except Exception:
        subject = os.environ.get("GITHUB_EVENT_NAME", "Запуск workflow")
    return workflow, number, run_url, sha[:8] if sha else "unknown", commit_url, subject

def load_state():
    try:
        return json.loads(STATE_FILE.read_text())
    except (OSError, ValueError):
        return {"completed": {}, "current": None, "started": None, "failed": None}

def save_state(state):
    STATE_FILE.write_text(json.dumps(state, ensure_ascii=False))

def duration(seconds):
    seconds = max(0, int(seconds))
    minutes, secs = divmod(seconds, 60)
    return f"{minutes}m {secs:02d}s" if minutes else f"{secs}s"

def render(state, frame=0):
    workflow, number, run_url, sha, commit_url, subject = metadata()
    heading = f"<b>{html.escape(workflow)}</b> · <b>#{html.escape(number)}</b>"
    if run_url:
        heading = f'<a href="{html.escape(run_url, quote=True)}">{heading}</a>'
    commit = f'Commit: <a href="{html.escape(commit_url, quote=True)}">{html.escape(sha)}</a>' if commit_url else f"Commit: <code>{html.escape(sha)}</code>"
    lines = ["<b>OpenVK Material Music</b>", heading, commit, html.escape(subject), ""]
    current = state.get("current")
    failed = state.get("failed")
    now = time.time()
    for stage in STAGES:
        if stage in state["completed"]:
            mark, elapsed = "[SUCCESSFUL]", f" [{duration(state['completed'][stage])}]"
        elif stage == failed:
            mark, elapsed = "[FAILED]", ""
        elif stage == current:
            mark = f"[{SPINNER[frame % len(SPINNER)]}]"
            elapsed = ""
        else:
            mark, elapsed = "[WAITING]", ""
        lines.append(f"{mark} {html.escape(stage)}{elapsed}")
    return "\\n".join(lines)

def edit(text):
    request("editMessageText", {"chat_id": CHAT_ID, "message_id": MESSAGE_ID, "text": text, "parse_mode": "HTML", "disable_web_page_preview": "true"})

def stop_spinner():
    try:
        pid = int(PID_FILE.read_text())
        os.kill(pid, 15)
    except (OSError, ValueError, ProcessLookupError):
        pass
    PID_FILE.unlink(missing_ok=True)

def spinner_worker(stage, started):
    frame = 0
    while True:
        state = load_state()
        if state.get("current") != stage or state.get("started") != started or state.get("failed"):
            return
        try:
            edit(render(state, frame))
        except Exception as error:
            print(f"Telegram spinner update failed: {error}", file=sys.stderr)
        frame += 1
        time.sleep(2)

def start_spinner(stage, started):
    process = subprocess.Popen(
        [sys.executable, str(Path(__file__).resolve()), "animate", "--stage", stage, "--started", str(started)],
        stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
        start_new_session=True,
    )
    PID_FILE.write_text(str(process.pid))

def finish_current(state):
    stage = state.get("current")
    started = state.get("started")
    if stage and started is not None:
        state["completed"][stage] = max(0, time.time() - float(started))
    state["current"] = None
    state["started"] = None

parser = argparse.ArgumentParser()
parser.add_argument("action", choices=["start", "update", "finish", "fail", "animate"])
parser.add_argument("--stage")
parser.add_argument("--log")
parser.add_argument("--run-url", default="")
parser.add_argument("--started", type=float)
args = parser.parse_args()

if args.action == "animate":
    spinner_worker(args.stage, args.started)
elif args.action == "start":
    state = {"completed": {}, "current": STAGES[0], "started": time.time(), "failed": None}
    save_state(state)
    result = request("sendMessage", {"chat_id": CHAT_ID, "text": render(state), "parse_mode": "HTML", "disable_web_page_preview": "true"})
    message_id = str(result["message_id"])
    output = os.environ.get("GITHUB_OUTPUT")
    if output:
        with open(output, "a") as stream:
            stream.write(f"message_id={message_id}\\n")
    env_file = os.environ.get("GITHUB_ENV")
    if env_file:
        with open(env_file, "a") as stream:
            stream.write(f"TELEGRAM_STATUS_MESSAGE_ID={message_id}\\n")
    start_spinner(STAGES[0], state["started"])
    print(message_id)
elif args.action == "update":
    if args.stage not in STAGES:
        raise SystemExit(f"Unknown stage: {args.stage}")
    stop_spinner()
    state = load_state()
    if state.get("current") != args.stage:
        finish_current(state)
        state["current"] = args.stage
        state["started"] = time.time()
    state["failed"] = None
    save_state(state)
    edit(render(state))
    start_spinner(args.stage, state["started"])
elif args.action == "finish":
    stop_spinner()
    state = load_state()
    finish_current(state)
    for stage in STAGES:
        state["completed"].setdefault(stage, 0)
    state["failed"] = None
    save_state(state)
    edit("<b>OpenVK Material Music · Android CI</b>\\n\\n" + render(state).split("\\n\\n", 1)[1] + "\\n\\n<b>Сборка успешно завершена.</b>")
elif args.action == "fail":
    stop_spinner()
    failed = args.stage or "Подготовка окружения"
    state = load_state()
    finish_current(state)
    state["completed"].pop(failed, None)
    state["failed"] = failed
    state["current"] = None
    save_state(state)
    log_text = Path(args.log).read_text(errors="replace") if args.log and Path(args.log).is_file() else ""
    prefix = render(state) + f"\\n\\n<b>Ошибка на шаге:</b> {html.escape(failed)}"
    if args.run_url:
        prefix += f'\\n<a href="{html.escape(args.run_url, quote=True)}">Открыть запуск GitHub Actions</a>'
    if log_text and len(log_text) <= 2600:
        text = prefix + "\\n\\n<pre>" + html.escape(log_text[-2600:]) + "</pre>"
    elif log_text:
        text = prefix + "\\n\\nПолный вывод шага приложен отдельным LOG-файлом."
    else:
        text = prefix + "\\n\\nПодробный вывод доступен в журнале GitHub Actions."
    edit(text[:4000])
    if log_text and len(log_text) > 2600:
        request("sendDocument", {"chat_id": CHAT_ID, "reply_to_message_id": MESSAGE_ID, "caption": "Полный лог шага: " + failed}, args.log)
