import { WebPythonProject } from './types';

export const INITIAL_PROJECTS: WebPythonProject[] = [
  {
    id: 'flask_rest_server',
    name: 'FlaskRestServer',
    template: 'flask',
    entryPoint: 'app.py',
    pythonVersion: 'Python 3.11',
    gitBranch: 'main',
    gitCommits: [
      { message: 'Initial commit from PY LOCALHOST template', timestamp: Date.now() - 3600000, author: 'PY LOCALHOST Dev' }
    ],
    envVars: {
      FLASK_ENV: 'development',
      SECRET_KEY: 'android_local_secret_key'
    },
    dependencies: ['flask>=3.0.0', 'werkzeug>=3.0.0'],
    serverPort: 5000,
    status: 'IDLE',
    files: {
      'app.py': `# PY LOCALHOST - Flask REST API Server on Android Native
from flask import Flask, jsonify, request
import time

app = Flask(__name__)

@app.route("/")
def home():
    return jsonify({
        "status": "online",
        "service": "PY LOCALHOST Native Android Backend",
        "python_engine": "Chaquopy 3.11",
        "timestamp": time.time(),
        "device": "Android Mobile Device"
    })

@app.route("/api/ping")
def ping():
    return jsonify({"ping": "pong", "active": True})

@app.route("/api/calculate", methods=["POST"])
def calculate():
    data = request.get_json(silent=True) or {}
    val = data.get("number", 10)
    return jsonify({"result": val * 2, "powered": val ** 2})

if __name__ == "__main__":
    print("🔥 Starting Flask HTTP server on 0.0.0.0:5000...")
    print("🌐 Bound to local loopback and Wi-Fi LAN interfaces.")
    app.run(host="0.0.0.0", port=5000, debug=False)
`,
      'requirements.txt': `flask>=3.0.0
werkzeug>=3.0.0
`,
      'README.md': `# FlaskRestServer
A native mobile Flask REST server running inside PY LOCALHOST with Chaquopy embedded runtime.
`
    }
  },
  {
    id: 'telegram_echo_bot',
    name: 'TelegramEchoBot',
    template: 'telegram',
    entryPoint: 'bot.py',
    pythonVersion: 'Python 3.11',
    gitBranch: 'main',
    gitCommits: [
      { message: 'Setup long running telegram bot worker', timestamp: Date.now() - 7200000, author: 'PY LOCALHOST Dev' }
    ],
    envVars: {
      TELEGRAM_BOT_TOKEN: '6129841289:AAGx71928_EXAMPLE_TOKEN'
    },
    dependencies: ['requests>=2.31.0', 'python-dotenv>=1.0.0'],
    status: 'IDLE',
    files: {
      'bot.py': `# PY LOCALHOST - Telegram Background Polling Bot
import time
import os

TOKEN = os.getenv("TELEGRAM_BOT_TOKEN", "MOCK_TOKEN")

def run_worker():
    print("🤖 Telegram Bot Worker initiated inside Android Foreground Service")
    print(f"🔑 Bot Token status: {'Configured' if TOKEN != 'MOCK_TOKEN' else 'Demo Mode'}")
    print("📡 Polling getUpdates loop active in background...")

    for i in range(1, 1000):
        print(f"[Cycle #{i}] Polling Telegram servers... 0 new messages. Heartbeat alive.")
        time.sleep(3)

if __name__ == "__main__":
    run_worker()
`,
      'requirements.txt': `requests>=2.31.0
python-dotenv>=1.0.0
`,
      '.env.example': `TELEGRAM_BOT_TOKEN=your_telegram_bot_token_here
`
    }
  },
  {
    id: 'fastapi_microservice',
    name: 'FastAPIService',
    template: 'fastapi',
    entryPoint: 'main.py',
    pythonVersion: 'Python 3.12',
    gitBranch: 'main',
    gitCommits: [
      { message: 'Initial FastAPI mobile setup', timestamp: Date.now() - 10000000, author: 'PY LOCALHOST Dev' }
    ],
    envVars: {
      PORT: '8000'
    },
    dependencies: ['fastapi>=0.109.0', 'uvicorn>=0.27.0'],
    serverPort: 8000,
    status: 'IDLE',
    files: {
      'main.py': `# PY LOCALHOST - FastAPI Web Application
import uvicorn
from fastapi import FastAPI

app = FastAPI(title="Android Microservice")

@app.get("/")
def get_root():
    return {
        "status": "active",
        "framework": "FastAPI",
        "host": "PY LOCALHOST Native Engine"
    }

@app.get("/items/{item_id}")
def read_item(item_id: int):
    return {"item_id": item_id, "name": f"Mobile Item {item_id}", "in_stock": True}

if __name__ == "__main__":
    print("⚡ Launching Uvicorn ASGI Server on port 8000...")
    uvicorn.run(app, host="0.0.0.0", port=8000)
`,
      'requirements.txt': `fastapi>=0.109.0
uvicorn>=0.27.0
`
    }
  }
];
