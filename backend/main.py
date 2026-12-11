from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
import uvicorn
from app.db.database import engine, Base
from app.db import models
from app.api import chat, audio

# Create database tables
Base.metadata.create_all(bind=engine)

app = FastAPI(title="Aurora AI Companion API")

app.include_router(chat.router, prefix="/api")
app.include_router(audio.router, prefix="/api")


# Setup CORS for local network communication if needed
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/")
def read_root():
    return {"message": "Welcome to Aurora AI Companion API"}

@app.get("/health")
def health_check():
    return {"status": "ok"}

if __name__ == "__main__":
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
