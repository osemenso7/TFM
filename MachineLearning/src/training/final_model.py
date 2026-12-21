import joblib

from common.model_config import BASE_DIR, MODELS_DIR, MODEL_FILE, CONFIDENCE_THRESHOLD
from common.prediction_utils import extract_predictions
from dataset.split_dataset import load_dataset, split_dataset, create_cross_validation
from dataset.preprocess_dataset import preprocess_dataset
from training.calibrate_model import build_calibrated_classifier, evaluate_calibrated_predictions, evaluate_probabilities, generate_calibration_curve, evaluate_threshold, show_threshold_results
from training.evaluate_model import generate_confusion_matrices

RESULTS_DIR = BASE_DIR / "results" / "final"

CLASSIFICATION_REPORT_FILE = RESULTS_DIR / "classification_report.csv"
CONFUSION_MATRIX_FILE = RESULTS_DIR / "confusion_matrix.png"
NORMALIZED_CONFUSION_MATRIX_FILE = RESULTS_DIR / "normalized_confusion_matrix.png"
CALIBRATION_CURVE_FILE = RESULTS_DIR / "calibration_curve.png"
THRESHOLD_RESULTS_FILE = RESULTS_DIR / "threshold_results.csv"


def train_final_classifier(train_dataset):
    calibration_splits = create_cross_validation(train_dataset)
    train_dataset = preprocess_dataset(train_dataset)

    train_transactions = train_dataset.drop(columns=["category"])
    train_categories = train_dataset["category"]

    print("Training final calibrated model (E68)...")

    calibrated_classifier = build_calibrated_classifier(calibration_splits)
    calibrated_classifier.fit(train_transactions, train_categories)

    return calibrated_classifier


def generate_test_predictions(calibrated_classifier, test_dataset):
    test_dataset = preprocess_dataset(test_dataset)

    test_transactions = test_dataset.drop(columns=["category"])
    test_categories = test_dataset["category"]

    print("Generating predictions on test dataset...")

    labels = calibrated_classifier.classes_
    probabilities = calibrated_classifier.predict_proba(test_transactions)
    predictions, confidences = extract_predictions(probabilities, labels)

    return test_categories, probabilities, predictions, confidences, labels


def export_classifier(calibrated_classifier):
    MODELS_DIR.mkdir(parents=True, exist_ok=True)
    joblib.dump(calibrated_classifier, MODEL_FILE)

    print(f"\nClassifier exported to: {MODEL_FILE}")


def final_model():
    dataset = load_dataset()
    train_dataset, test_dataset = split_dataset(dataset)
    calibrated_classifier = train_final_classifier(train_dataset)

    test_categories, probabilities, predictions, confidences, labels = generate_test_predictions(calibrated_classifier, test_dataset)

    evaluate_calibrated_predictions(test_categories, predictions, CLASSIFICATION_REPORT_FILE)
    generate_confusion_matrices(test_categories, predictions, CONFUSION_MATRIX_FILE, NORMALIZED_CONFUSION_MATRIX_FILE)

    evaluate_probabilities(test_categories, probabilities, labels)
    generate_calibration_curve(test_categories, predictions, confidences, CALIBRATION_CURVE_FILE)

    threshold_result = evaluate_threshold(test_categories, predictions, confidences, CONFIDENCE_THRESHOLD)
    show_threshold_results([threshold_result], THRESHOLD_RESULTS_FILE)

    export_classifier(calibrated_classifier)


if __name__ == "__main__":
    final_model()