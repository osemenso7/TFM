import numpy as np
import pytest

from unittest.mock import Mock
from api.classification_service import ClassificationService
from api.schemas import PredictionRequest, PredictionResponse
from common.model_config import CONFIDENCE_THRESHOLD


def test_classifier_loading(classification_service):
    assert len(classification_service.classifier.classes_) == 14


def test_single_prediction(classification_service, valid_transaction):
    request = PredictionRequest.model_validate({"transactions": [valid_transaction]})
    response = classification_service.predict(request)

    assert isinstance(response, PredictionResponse)
    assert len(response.predictions) == 1
    assert response.predictions[0].category == "Alimentación"
    assert response.predictions[0].confidence >= CONFIDENCE_THRESHOLD


def test_batch_prediction(classification_service, prediction_request):
    response = classification_service.predict(prediction_request)

    assert len(response.predictions) == len(prediction_request.transactions)

    for prediction in response.predictions:
        assert 0.0 <= prediction.confidence <= 1.0

        if prediction.confidence >= CONFIDENCE_THRESHOLD:
            assert prediction.category in classification_service.classifier.classes_
        else:
            assert prediction.category == "Sin categorizar"


def test_prediction_order(classification_service, prediction_request):
    batch_response = classification_service.predict(prediction_request)

    for transaction, batch_prediction in zip(prediction_request.transactions, batch_response.predictions):
        individual_request = PredictionRequest(transactions=[transaction])
        individual_response = classification_service.predict(individual_request)

        individual_prediction = individual_response.predictions[0]

        assert batch_prediction.category == individual_prediction.category
        assert batch_prediction.confidence == pytest.approx(individual_prediction.confidence)


@pytest.mark.parametrize("confidence, expected_category", [
    (0.849999, "Sin categorizar"),
    (0.85, "Alimentación"),
    (0.850001, "Alimentación")
])
def test_confidence_threshold(monkeypatch, valid_transaction, confidence, expected_category):
    classifier = Mock()
    classifier.classes_ = np.array(["Alimentación", "Transporte"])
    classifier.predict_proba.return_value = np.array([[confidence, 1.0 - confidence]])

    monkeypatch.setattr("api.classification_service.joblib.load", lambda _: classifier)

    service = ClassificationService()
    request = PredictionRequest.model_validate({"transactions": [valid_transaction]})
    response = service.predict(request)

    assert response.predictions[0].category == expected_category
    assert response.predictions[0].confidence == confidence


def test_single_batch_call(monkeypatch, prediction_request):
    classifier = Mock()
    classifier.classes_ = np.array(["Alimentación", "Transporte"])
    classifier.predict_proba.return_value = np.array([
        [0.95, 0.05],
        [0.10, 0.90],
        [0.60, 0.40]
    ])

    monkeypatch.setattr("api.classification_service.joblib.load", lambda _: classifier)

    service = ClassificationService()
    response = service.predict(prediction_request)

    classifier.predict_proba.assert_called_once()

    assert len(response.predictions) == 3
    assert response.predictions[0].category == "Alimentación"
    assert response.predictions[1].category == "Transporte"
    assert response.predictions[2].category == "Sin categorizar"