import joblib
import pandas as pd

from common.model_config import MODEL_FILE, CONFIDENCE_THRESHOLD
from common.prediction_utils import extract_predictions
from dataset.preprocess_dataset import preprocess_dataset
from api.schemas import PredictionRequest, PredictionOutput, PredictionResponse


class ClassificationService:

    def __init__(self):
        self.classifier = joblib.load(MODEL_FILE)

    def predict(self, request: PredictionRequest) -> PredictionResponse:
        dataset = pd.DataFrame([transaction.model_dump(mode="json") for transaction in request.transactions])
        dataset = preprocess_dataset(dataset, date_format="%Y-%m-%d")

        probabilities = self.classifier.predict_proba(dataset)
        predictions, confidences = extract_predictions(probabilities, self.classifier.classes_)

        results = []

        for prediction, confidence in zip(predictions, confidences):
            category = str(prediction) if confidence >= CONFIDENCE_THRESHOLD else "Sin categorizar"
            results.append(PredictionOutput(category=category, confidence=float(confidence)))

        return PredictionResponse(predictions=results)