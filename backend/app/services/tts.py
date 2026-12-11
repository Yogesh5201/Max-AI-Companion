import os
from TTS.api import TTS

# Initialize TTS model
# Using XTTS v2 for high-quality, emotional voice generation
model_name = "tts_models/multilingual/multi-dataset/xtts_v2"
tts = TTS(model_name).to("cpu") # Change to "cuda" if GPU is available

# We need a reference voice file for Aurora to clone from. 
# For now, we assume a reference file exists at data/aurora_reference.wav
REFERENCE_AUDIO = "./data/aurora_reference.wav"

def generate_audio(text: str, output_path: str):
    """
    Generates speech audio from text using XTTS.
    """
    if not os.path.exists(REFERENCE_AUDIO):
        # Fallback to a default generic TTS if reference not found, 
        # or just create a dummy file for development purposes
        print(f"Warning: Reference audio {REFERENCE_AUDIO} not found.")
        # We would typically throw an error here, but for smooth running we'll let TTS fail or handle it
        
    tts.tts_to_file(text=text, 
                    file_path=output_path, 
                    speaker_wav=REFERENCE_AUDIO, 
                    language="en")
    
    return output_path
