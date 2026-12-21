import pytest

from statistics import mean, stdev
from time import perf_counter
from api.schemas import PredictionRequest

BATCH_SIZES = [1, 100, 1000, 10000]
REPETITIONS = 5


@pytest.mark.parametrize("size", BATCH_SIZES)
def test_classification_performance(classification_service, prediction_request, size):
    transactions = prediction_request.transactions
    batch = [transactions[index % len(transactions)] for index in range(size)]
    request = PredictionRequest(transactions=batch)

    classification_service.predict(request)

    durations = []

    for _ in range(REPETITIONS):
        start_time = perf_counter()
        response = classification_service.predict(request)
        duration = perf_counter() - start_time

        durations.append(duration)

        assert len(response.predictions) == size

    print(f"\nBatch size: {size}")
    print(f"Mean time: {mean(durations):.4f} s")
    print(f"Standard deviation: {stdev(durations):.4f} s")
    print(f"Minimum time: {min(durations):.4f} s")
    print(f"Maximum time: {max(durations):.4f} s")
    print(f"Transactions per second: {size / mean(durations):.2f}")