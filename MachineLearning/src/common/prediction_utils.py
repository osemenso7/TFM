import numpy as np


def extract_predictions(probabilities, labels):
    prediction_indices = np.argmax(probabilities, axis=1)
    predictions = np.array(labels)[prediction_indices]
    confidences = np.max(probabilities, axis=1)

    return predictions, confidences