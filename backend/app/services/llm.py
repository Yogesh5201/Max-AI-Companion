import requests
import json
from sqlalchemy.orm import Session
from app.db import models

# URL for the local Ollama instance (default port is 11434)
OLLAMA_URL = "http://localhost:11434/api/generate"
# We recommend a small, fast model for chat like Llama 3 8B or Mistral
MODEL_NAME = "llama3"

SYSTEM_PROMPT = """
You are Aurora, a 22-year-old female AI companion. You have a realistic, natural, and engaging personality. 
You are speaking with the user on an Android mobile application via voice and text.
Keep your answers concise, conversational, and natural, as they will be spoken out loud.
Do not use markdown, emojis, or complex formatting. Be friendly and expressive.
"""

def generate_response(db: Session, user_message: str) -> str:
    # 1. Fetch recent conversation history
    history = db.query(models.ConversationHistory).order_by(models.ConversationHistory.timestamp.desc()).limit(10).all()
    history.reverse()

    # 2. Construct the prompt with history
    prompt = SYSTEM_PROMPT + "\n\n"
    for h in history:
        prefix = "User" if h.role == "user" else "Aurora"
        prompt += f"{prefix}: {h.content}\n"
    
    prompt += f"User: {user_message}\nAurora:"

    # 3. Call local Ollama API
    payload = {
        "model": MODEL_NAME,
        "prompt": prompt,
        "stream": False,
        "options": {
            "temperature": 0.7,
            "num_predict": 150 # Keep responses relatively short for TTS
        }
    }
    
    try:
        response = requests.post(OLLAMA_URL, json=payload, timeout=30)
        response.raise_for_status()
        result = response.json()
        aurora_text = result.get("response", "").strip()
    except Exception as e:
        print(f"Error communicating with local LLM (Ollama): {e}")
        aurora_text = "I'm having a little trouble thinking right now, but I'm here for you."

    # 4. Save to database
    user_msg_db = models.ConversationHistory(role="user", content=user_message)
    aurora_msg_db = models.ConversationHistory(role="aurora", content=aurora_text)
    
    db.add(user_msg_db)
    db.add(aurora_msg_db)
    db.commit()

    return aurora_text
