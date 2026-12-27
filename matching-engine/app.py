from fastapi import FastAPI
from pydantic import BaseModel, Field
from matcher import match_records

app = FastAPI(title="Landowner Matching API")


class LandRecord(BaseModel):
    owner_name: str = Field(min_length=1)
    father_name: str
    village: str


class MatchRequest(BaseModel):
    record1: LandRecord
    record2: LandRecord


@app.get("/health")
def health():
    return {"status": "running"}


@app.post("/match")
def match(request: MatchRequest):

    first = request.record1
    second = request.record2

    return match_records(
        first.owner_name,
        first.father_name,
        first.village,
        second.owner_name,
        second.father_name,
        second.village
    )