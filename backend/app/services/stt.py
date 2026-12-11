import whisper
import os

# Load the base model (you can change to 'small', 'medium', or 'large' if you have more VRAM)
# Note: Initializing this might take some time as it downloads weights on first run
model = whisper.load_model("base")

def transcribe_audio(file_path: str) -> str:
    """
    Transcribes the audio file at the given path using Whisper.
    """
    if not os.path.exists(file_path):
        raise FileNotFoundError(f"Audio file not found at {file_path}")
        
    result = model.transcribe(file_path)
    return result["text"].strip()
