
from fastapi import FastAPI
from pydantic import BaseModel
import os
from openai import OpenAI

app = FastAPI(title="AI Studio 7 Backend")

api_key = os.getenv("OPENAI_API_KEY")

client = OpenAI(api_key=api_key) if api_key else None


class ProjectRequest(BaseModel):
    topic: str
    content_type: str = "video"


@app.get("/")
def home():
    return {
        "app": "AI Studio 7",
        "status": "Backend is running"
    }


@app.post("/create-script")
def create_script(request: ProjectRequest):
    if client is None:
        return {"error": "OpenAI API key is not configured"}

    response = client.responses.create(
        model="gpt-4.1-mini",
        input=f"Create a {request.content_type} script about: {request.topic}"
    )

    return {
        "topic": request.topic,
        "script": response.output_text
    }
