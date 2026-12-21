import joblib

from sklearn.metrics import accuracy_score, f1_score
from common.model_config import MODEL_FILE, CONFIDENCE_THRESHOLD
from dataset.split_dataset import load_dataset, split_dataset
from training.final_model import generate_test_predictions
from training.calibrate_model import evaluate_probabilities, evaluate_threshold


def load_classifier():
    print(f"Loading classifier from: {MODEL_FILE}")

    calibrated_classifier = joblib.load(MODEL_FILE)

    labels = calibrated_classifier.classes_

    print(f"\nNumber of classes: {len(labels)}")
    print("Classifier classes:")

    for label in labels:
        print(f" - {label}")

    return calibrated_classifier


def verify_predictions(calibrated_classifier):
    dataset = load_dataset()
    _, test_dataset = split_dataset(dataset)

    test_categories, probabilities, predictions, confidences, labels = generate_test_predictions(calibrated_classifier, test_dataset)

    accuracy = accuracy_score(test_categories, predictions)
    f1_macro = f1_score(test_categories, predictions, average="macro")
    f1_weighted = f1_score(test_categories, predictions, average="weighted")

    print("\nClassification performance:")
    print(f"Accuracy: {accuracy:.4f}")
    print(f"F1 Macro: {f1_macro:.4f}")
    print(f"F1 Weighted: {f1_weighted:.4f}")

    evaluate_probabilities(test_categories, probabilities, labels)
    threshold_result = evaluate_threshold(test_categories, predictions, confidences, CONFIDENCE_THRESHOLD)

    print("\nConfidence threshold results:")
    for metric, value in threshold_result.items():
        print(f"{metric}: {value:.4f}")


def verify_model():
    calibrated_classifier = load_classifier()
    verify_predictions(calibrated_classifier)

    print("\nClassifier verification completed.")


if __name__ == "__main__":
    verify_model()