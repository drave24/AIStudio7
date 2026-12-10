
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel
from openai import OpenAI
import os
import json

app = FastAPI(title="AI Studio 7 V5.0 Backend")

api_key = os.getenv("OPENAI_API_KEY")
access_token = os.getenv("AI_STUDIO_ACCESS_TOKEN")
model_name = os.getenv("OPENAI_MODEL", "gpt-4.1-mini")

client = OpenAI(api_key=api_key) if api_key else None


class ProjectRequest(BaseModel):
    topic: str
    content_type: str = "video"


class CoordinateRequest(BaseModel):
    project_title: str
    brief: str
    employees: list[str] = [
        "Research Director",
        "Script Master",
        "Video Director",
        "Audio Director",
        "Creative Designer",
        "Quality Manager",
        "Publishing Director"
    ]


@app.get("/")
def home():
    return {
        "app": "AI Studio 7",
        "version": "5.0",
        "status": "Backend is running"
    }


@app.get("/health")
def health():
    return {
        "status": "healthy",
        "version": "5.0",
        "openai_configured": client is not None,
        "secure_token_configured": bool(access_token)
    }


def verify_access(token):
    if not access_token:
        raise HTTPException(
            status_code=503,
            detail="Backend access token is not configured"
        )

    if token != access_token:
        raise HTTPException(
            status_code=401,
            detail="Invalid access token"
        )


@app.post("/create-script")
def create_script(
    request: ProjectRequest,
    x_ai_studio_token: str = Header(default="")
):
    verify_access(x_ai_studio_token)

    if client is None:
        raise HTTPException(
            status_code=503,
            detail="OpenAI API key is not configured"
        )

    try:
        response = client.responses.create(
            model=model_name,
            input=(
                f"Create a professional {request.content_type} script "
                f"about: {request.topic}"
            )
        )

        return {
            "topic": request.topic,
            "script": response.output_text
        }

    except Exception as error:
        raise HTTPException(
            status_code=502,
            detail="AI script generation failed"
        )


@app.post("/coordinate-project")
def coordinate_project(
    request: CoordinateRequest,
    x_ai_studio_token: str = Header(default="")
):
    verify_access(x_ai_studio_token)

    if client is None:
        raise HTTPException(
            status_code=503,
            detail="OpenAI API key is not configured"
        )

    employees = request.employees

    if len(employees) != 7 or len(set(employees)) != 7:
        raise HTTPException(
            status_code=400,
            detail="Exactly seven unique employee roles are required"
        )

    required_roles = {
        "Research Director",
        "Script Master",
        "Video Director",
        "Audio Director",
        "Creative Designer",
        "Quality Manager",
        "Publishing Director"
    }

    if set(employees) != required_roles:
        raise HTTPException(
            status_code=400,
            detail="Employee roles do not match the AI Studio 7 team"
        )

    prompt = f"""
You are the Central AI Brain of AI Studio 7,
an AI-powered video production company.

Coordinate the following project:
Title: {request.project_title}
Brief: {request.brief}

Create exactly seven employee assignments:

1. Research Director: research, trends, facts and sources.
2. Script Master: script, hook and storyboard.
3. Video Director: scenes and visual production plan.
4. Audio Director: narration, sound and music plan.
5. Creative Designer: thumbnail and graphics plan.
6. Quality Manager: factual, spelling and quality review.
7. Publishing Director: title, description, tags and publishing package.

Return ONLY valid JSON using this structure:

{{
  "summary": "Overall project plan",
  "assignments": [
    {{
      "role": "Research Director",
      "task": "Detailed task",
      "deliverable": "Expected result"
    }}
  ],
  "quality_review": "Quality checks and risks",
  "publishing_package": {{
    "title": "Suggested title",
    "description": "Description",
    "tags": ["tag1", "tag2"]
  }}
}}

Include all seven roles exactly once.
Do not claim that research or production has actually been completed.
Prepare plans and deliverables only.
"""

    try:
        response = client.responses.create(
            model=model_name,
            input=prompt
        )

        result = json.loads(response.output_text)

        assignments = result.get("assignments", [])
        returned_roles = [
            item.get("role") for item in assignments
        ]

        if (
            len(assignments) != 7
            or set(returned_roles) != required_roles
        ):
            raise ValueError("Invalid employee assignments")

        return {
            "project_title": request.project_title,
            "summary": result.get("summary", ""),
            "assignments": assignments,
            "quality_review": result.get("quality_review", ""),
            "publishing_package": result.get(
                "publishing_package", {}
            ),
            "approval_required": True,
            "published": False,
            "status": "AI coordination completed - awaiting owner approval"
        }

    except json.JSONDecodeError:
        raise HTTPException(
            status_code=502,
            detail="AI returned an invalid response format"
        )

    except HTTPException:
        raise

    except Exception:
        raise HTTPException(
            status_code=502,
            detail="Project coordination failed"
        )
