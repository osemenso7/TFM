import pytest

from datetime import date
from pydantic import ValidationError
from api.schemas import TransactionInput, PredictionRequest, PredictionOutput, PredictionResponse, MAX_TRANSACTIONS


def test_valid_transaction(valid_transaction):
    transaction = TransactionInput.model_validate(valid_transaction)

    assert transaction.concept == "MERCADONA"
    assert transaction.amount == -45.80
    assert transaction.date == date(2026, 12, 15)


def test_concept_whitespace(valid_transaction):
    valid_transaction["concept"] = "  MERCADONA  "

    transaction = TransactionInput.model_validate(valid_transaction)

    assert transaction.concept == "MERCADONA"


@pytest.mark.parametrize("concept", ["", " ", "   ", None, 123])
def test_invalid_concept(valid_transaction, concept):
    valid_transaction["concept"] = concept

    with pytest.raises(ValidationError):
        TransactionInput.model_validate(valid_transaction)


@pytest.mark.parametrize("amount", [-45.80, 45.80, 0.0])
def test_valid_amount(valid_transaction, amount):
    valid_transaction["amount"] = amount

    transaction = TransactionInput.model_validate(valid_transaction)

    assert transaction.amount == amount


@pytest.mark.parametrize("amount", ["abc", None, float("nan"), float("inf"), float("-inf")])
def test_invalid_amount(valid_transaction, amount):
    valid_transaction["amount"] = amount

    with pytest.raises(ValidationError):
        TransactionInput.model_validate(valid_transaction)


@pytest.mark.parametrize("invalid_date", ["2026-02-30", "2026-13-01", "15/12/2026", "abc", None])
def test_invalid_date(valid_transaction, invalid_date):
    valid_transaction["date"] = invalid_date

    with pytest.raises(ValidationError):
        TransactionInput.model_validate(valid_transaction)


@pytest.mark.parametrize("field", ["concept", "amount", "date"])
def test_missing_transaction_field(valid_transaction, field):
    del valid_transaction[field]

    with pytest.raises(ValidationError):
        TransactionInput.model_validate(valid_transaction)


@pytest.mark.parametrize("size", [1, 100, MAX_TRANSACTIONS])
def test_valid_batch_size(valid_transaction, size):
    request = PredictionRequest.model_validate({"transactions": [valid_transaction] * size})

    assert len(request.transactions) == size


@pytest.mark.parametrize("size", [0, MAX_TRANSACTIONS + 1])
def test_invalid_batch_size(valid_transaction, size):
    with pytest.raises(ValidationError):
        PredictionRequest.model_validate({"transactions": [valid_transaction] * size})


def test_missing_transactions():
    with pytest.raises(ValidationError):
        PredictionRequest.model_validate({})


@pytest.mark.parametrize("confidence", [0.0, 0.5, 0.85, 1.0])
def test_valid_confidence(confidence):
    prediction = PredictionOutput(category="Alimentación", confidence=confidence)

    assert prediction.confidence == confidence


@pytest.mark.parametrize("confidence", [-0.01, 1.01, float("nan"), float("inf"), float("-inf")])
def test_invalid_confidence(confidence):
    with pytest.raises(ValidationError):
        PredictionOutput(category="Alimentación", confidence=confidence)


def test_prediction_response():
    prediction = PredictionOutput(category="Alimentación", confidence=0.95)
    response = PredictionResponse(predictions=[prediction])

    assert response.model_dump() == {
        "predictions": [
            {"category": "Alimentación", "confidence": 0.95}
        ]
    }