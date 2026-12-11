import os
import shutil
import uuid
from fastapi import APIRouter, UploadFile, File, Depends
from fastapi.responses import FileResponse
from sqlalchemy.orm import Session
from app.db import database
from app.services import stt, llm, tts

router = APIRouter()

# Ensure temp audio directory exists
TEMP_DIR = "./data/temp_audio"
OUTPUT_DIR = "./data/output_audio"
os.makedirs(TEMP_DIR, exist_ok=True)
os.makedirs(OUTPUT_DIR, exist_ok=True)

@router.post("/speak")
async def speak_to_aurora(audio_file: UploadFile = File(...), db: Session = Depends(database.get_db)):
    # 1. Save uploaded file temporarily
    file_location = os.path.join(TEMP_DIR, audio_file.filename)
    with open(file_location, "wb+") as file_object:
        shutil.copyfileobj(audio_file.file, file_object)
        
    # 2. Transcribe Audio (Whisper)
    user_text = stt.transcribe_audio(file_location)
    
    # 3. Get AI Response (Gemini)
    aurora_text = llm.generate_response(db, user_text)
    
    # 4. Generate Speech (XTTS)
    output_filename = f"response_{uuid.uuid4().hex}.wav"
    output_path = os.path.join(OUTPUT_DIR, output_filename)
    tts.generate_audio(aurora_text, output_path)
    
    # Optional: cleanup temp file
    if os.path.exists(file_location):
        os.remove(file_location)
        
    return {
        "user_transcription": user_text,
        "aurora_response": aurora_text,
        "audio_url": f"/api/audio/download/{output_filename}"
    }

@router.get("/audio/download/{filename}")
async def download_audio(filename: str):
    file_path = os.path.join(OUTPUT_DIR, filename)
    if os.path.exists(file_path):
        return FileResponse(file_path, media_type="audio/wav")
    return {"error": "File not found"}

