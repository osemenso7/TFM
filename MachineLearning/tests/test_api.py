import pytest

from fastapi.testclient import TestClient
from unittest.mock import Mock
from api.main import app
from api.schemas import MAX_TRANSACTIONS


@pytest.fixture(scope="module")
def client():
    with TestClient(app) as test_client:
        yield test_client


def test_health(client):
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json() == {"status": "ok"}


def test_single_prediction(client, valid_transaction):
    response = client.post("/predict", json={"transactions": [valid_transaction]})

    assert response.status_code == 200

    predictions = response.json()["predictions"]

    assert len(predictions) == 1
    assert predictions[0]["category"] == "Alimentación"
    assert 0.85 <= predictions[0]["confidence"] <= 1.0


def test_batch_prediction(client, prediction_request, classification_service):
    response = client.post("/predict", json=prediction_request.model_dump(mode="json"))

    assert response.status_code == 200

    expected_response = classification_service.predict(prediction_request)

    assert response.json() == expected_response.model_dump(mode="json")


@pytest.mark.parametrize("field, value", [
    ("concept", ""),
    ("concept", "   "),
    ("amount", "abc"),
    ("date", "2026-02-30")
])
def test_invalid_transaction(client, valid_transaction, field, value):
    valid_transaction[field] = value

    response = client.post("/predict", json={"transactions": [valid_transaction]})

    assert response.status_code == 422


@pytest.mark.parametrize("field", ["concept", "amount", "date"])
def test_missing_field(client, valid_transaction, field):
    del valid_transaction[field]

    response = client.post("/predict", json={"transactions": [valid_transaction]})

    assert response.status_code == 422


@pytest.mark.parametrize("size", [0, MAX_TRANSACTIONS + 1])
def test_invalid_batch_size(client, valid_transaction, size):
    response = client.post("/predict", json={"transactions": [valid_transaction] * size})

    assert response.status_code == 422


def test_missing_transactions(client):
    response = client.post("/predict", json={})

    assert response.status_code == 422


def test_classification_error(client, valid_transaction, monkeypatch):
    predict = Mock(side_effect=RuntimeError("Simulated classification error"))

    monkeypatch.setattr(app.state.classification_service, "predict", predict)

    response = client.post("/predict", json={"transactions": [valid_transaction]})

    assert response.status_code == 500
    assert response.json() == {"detail": "Transaction classification failed"}


def test_model_loading_error(monkeypatch):
    service = Mock(side_effect=FileNotFoundError("Simulated missing classifier"))

    monkeypatch.setattr("api.main.ClassificationService", service)

    with pytest.raises(FileNotFoundError):
        with TestClient(app):
            pass