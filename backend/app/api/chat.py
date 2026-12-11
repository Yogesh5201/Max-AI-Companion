from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from app.db import schemas, database
from app.services import llm

router = APIRouter()

@router.post("/chat", response_model=schemas.ChatResponse)
def chat_with_aurora(request: schemas.ChatRequest, db: Session = Depends(database.get_db)):
    # Generate text response via Gemini
    response_text = llm.generate_response(db, request.message)
    
    # In the future, this response_text will be passed to XTTS to generate audio_url
    return schemas.ChatResponse(response=response_text, audio_url=None)
