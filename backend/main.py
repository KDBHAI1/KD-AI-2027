"""KD AI backend. Keeps AI keys on the server; the Android app never sees them.

Environment variables (set them in your host's dashboard, never in code):
  APP_TOKEN          secret the app sends as "Authorization: Bearer <token>"
  AI_PROVIDER        "anthropic" (default) or "openai"
  ANTHROPIC_API_KEY  needed when AI_PROVIDER=anthropic
  OPENAI_API_KEY     needed when AI_PROVIDER=openai
  AI_MODEL           optional model name
  OPENAI_BASE_URL    optional, default https://api.openai.com/v1
"""
import os
import time
from collections import defaultdict, deque

import httpx
from fastapi import Depends, FastAPI, Header, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="KD AI Backend", version="2.0.0")

SYSTEM = (
    "You are KD AI, a friendly female voice assistant on an Android phone. "
    "Answer briefly, in 1-3 short sentences suitable for speaking aloud. "
    "Reply in the same language as the user (Gujarati, Hindi or English). "
    "Never claim you performed a phone action; the app does that."
)
RATE_LIMIT = 20  # requests per minute per client
hits = defaultdict(deque)


class Turn(BaseModel):
    role: str
    content: str = Field(max_length=2000)


class Chat(BaseModel):
    message: str = Field(min_length=1, max_length=2000)
    language: str = "en"
    history: list[Turn] = []


def check(authorization: str = Header(default="")):
    token = os.environ.get("APP_TOKEN", "")
    if not token:
        raise HTTPException(503, "Server is missing APP_TOKEN")
    if authorization != "Bearer " + token:
        raise HTTPException(401, "Bad token")
    q = hits[token]
    now = time.time()
    while q and now - q[0] > 60:
        q.popleft()
    if len(q) >= RATE_LIMIT:
        raise HTTPException(429, "Slow down")
    q.append(now)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/ai/chat", dependencies=[Depends(check)])
async def chat(body: Chat):
    msgs = [{"role": t.role, "content": t.content}
            for t in body.history[-8:] if t.role in ("user", "assistant")]
    msgs.append({"role": "user", "content": body.message})
    provider = os.environ.get("AI_PROVIDER", "anthropic")
    async with httpx.AsyncClient(timeout=30) as client:
        if provider == "openai":
            key = os.environ.get("OPENAI_API_KEY", "")
            base = os.environ.get("OPENAI_BASE_URL", "https://api.openai.com/v1")
            r = await client.post(
                base + "/chat/completions",
                headers={"Authorization": "Bearer " + key},
                json={"model": os.environ.get("AI_MODEL", "gpt-4o-mini"),
                      "messages": [{"role": "system", "content": SYSTEM}] + msgs,
                      "max_tokens": 300})
            r.raise_for_status()
            return {"reply": r.json()["choices"][0]["message"]["content"].strip()}
        key = os.environ.get("ANTHROPIC_API_KEY", "")
        r = await client.post(
            "https://api.anthropic.com/v1/messages",
            headers={"x-api-key": key, "anthropic-version": "2023-06-01"},
            json={"model": os.environ.get("AI_MODEL", "claude-sonnet-5-5"),
                  "max_tokens": 300, "system": SYSTEM, "messages": msgs})
        r.raise_for_status()
        return {"reply": "".join(b.get("text", "") for b in r.json()["content"]).strip()}
