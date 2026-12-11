from pydantic import BaseModel
from datetime import datetime
from typing import Optional, List

class ChatRequest(BaseModel):
    message: str

class ChatResponse(BaseModel):
    response: str
    audio_url: Optional[str] = None
    emotions: Optional[dict] = None

class MemoryCreate(BaseModel):
    memory_key: str
    memory_value: str

class MemoryResponse(BaseModel):
    id: int
    memory_key: str
    memory_value: str
    created_at: datetime

    class Config:
        from_attributes = True
