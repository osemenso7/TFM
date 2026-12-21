from datetime import date
from pydantic import BaseModel, Field, FiniteFloat, StringConstraints
from typing import Annotated

MAX_TRANSACTIONS = 10000


class TransactionInput(BaseModel):
    concept: Annotated[str, StringConstraints(strip_whitespace=True, min_length=1)]
    amount: FiniteFloat
    date: date


class PredictionRequest(BaseModel):
    transactions: list[TransactionInput] = Field(min_length=1, max_length=MAX_TRANSACTIONS)


class PredictionOutput(BaseModel):
    category: str
    confidence: float = Field(ge=0.0, le=1.0)


class PredictionResponse(BaseModel):
    predictions: list[PredictionOutput]