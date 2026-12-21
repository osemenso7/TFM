import pytest

from api.classification_service import ClassificationService
from api.schemas import PredictionRequest


@pytest.fixture(scope="session")
def classification_service():
    return ClassificationService()


@pytest.fixture
def valid_transaction():
    return {
        "concept": "MERCADONA",
        "amount": -45.80,
        "date": "2026-12-15"
    }


@pytest.fixture
def prediction_request():
    return PredictionRequest.model_validate({
        "transactions": [
            {"concept": "MERCADONA", "amount": -45.80, "date": "2026-12-15"},
            {"concept": "NETFLIX", "amount": -12.99, "date": "2026-12-16"},
            {"concept": "XYZ123ABC", "amount": -25.00, "date": "2026-12-17"}
        ]
    })