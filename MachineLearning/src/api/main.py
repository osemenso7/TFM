import logging

from contextlib import asynccontextmanager
from fastapi import FastAPI, Request, HTTPException
from api.classification_service import ClassificationService
from api.schemas import PredictionRequest, PredictionResponse

logger = logging.getLogger(__name__)


@asynccontextmanager
async def lifespan(app: FastAPI):
    app.state.classification_service = ClassificationService()

    yield

    del app.state.classification_service


app = FastAPI(title="Transaction Classification API", lifespan=lifespan)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/predict", response_model=PredictionResponse, responses={500: {"description": "Transaction classification failed"}})
def predict(request: Request, prediction_request: PredictionRequest):
    try:
        return request.app.state.classification_service.predict(prediction_request)
    except Exception:
        logger.exception("Error during transaction classification")
        raise HTTPException(status_code=500, detail="Transaction classification failed")