import os
import sys
import tempfile
import subprocess
from multiprocessing import Pool, cpu_count
from faster_whisper import WhisperModel

# Load model once in global scope to reuse in worker processes
model = WhisperModel("small",  compute_type="int8")  # Or "small"

def extract_audio_ffmpeg(video_path):
    audio_path = tempfile.mktemp(suffix=".wav")
    subprocess.run([
        "ffmpeg", "-y", "-i", video_path, "-vn", "-acodec", "pcm_s16le",
        "-ar", "16000", "-ac", "1", audio_path
    ], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    return audio_path

def transcribe_video(video_path):
    print(f"[+] Processing: {video_path}")
    audio_path = extract_audio_ffmpeg(video_path)
    segments, _ = model.transcribe(audio_path)
    os.remove(audio_path)
    transcript = " ".join(segment.text for segment in segments)
    return transcript

def process_all_videos(video_paths):
    print(f"[+] Starting parallel transcription using {cpu_count()} CPUs...")
    with Pool(processes=min(len(video_paths), cpu_count())) as pool:
        results = pool.map(transcribe_video, video_paths)
    return "\n\n".join(results)

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python script.py <video1> <video2> ...")
        sys.exit(1)

    try:
        final_transcript = process_all_videos(sys.argv[1:])
        print("\n=== FINAL TRANSCRIPT ===\n")
        print(final_transcript)
    except Exception as e:
        print(f"[!] Error during processing: {e}")