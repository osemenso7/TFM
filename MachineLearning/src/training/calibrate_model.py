import numpy as np
import pandas as pd
import matplotlib.pyplot as plt

from sklearn.calibration import CalibratedClassifierCV, calibration_curve
from sklearn.metrics import classification_report, log_loss, brier_score_loss
from common.model_config import BASE_DIR
from common.prediction_utils import extract_predictions
from dataset.split_dataset import load_dataset, split_dataset, create_cross_validation
from dataset.preprocess_dataset import preprocess_dataset
from training.build_pipeline import build_pipeline

RESULTS_DIR = BASE_DIR / "results"

CALIBRATED_CLASSIFICATION_REPORT_FILE = RESULTS_DIR / "calibrated_classification_report.csv"
CALIBRATION_CURVE_FILE = RESULTS_DIR / "calibration_curve.png"
THRESHOLD_RESULTS_FILE = RESULTS_DIR / "threshold_results.csv"
THRESHOLD_CURVE_FILE = RESULTS_DIR / "threshold_curve.png"

CONFIDENCE_THRESHOLDS = [0.00, 0.50, 0.55, 0.60, 0.65, 0.70, 0.75, 0.80, 0.85, 0.90, 0.95, 0.99]


def build_calibrated_classifier(calibration_splits):
    pipeline = build_pipeline(text_type="both", amount_type="sign_magnitude", date_type="day", class_weight="balanced")
    calibrated_classifier = CalibratedClassifierCV(estimator=pipeline, method="sigmoid", cv=calibration_splits, n_jobs=1, ensemble=False)

    return calibrated_classifier


def generate_calibrated_probabilities(train_dataset, cross_validation_splits):
    labels = sorted(train_dataset["category"].unique())
    probabilities = np.zeros((len(train_dataset), len(labels)))

    for fold, (train_indices, validation_indices) in enumerate(cross_validation_splits, start=1):
        print(f"Calibrating fold {fold}/{len(cross_validation_splits)}...")

        fold_train_dataset = train_dataset.iloc[train_indices].copy()
        fold_validation_dataset = train_dataset.iloc[validation_indices].copy()

        calibration_splits = create_cross_validation(fold_train_dataset)

        fold_train_dataset = preprocess_dataset(fold_train_dataset)
        fold_validation_dataset = preprocess_dataset(fold_validation_dataset)

        train_transactions = fold_train_dataset.drop(columns=["category"])
        train_categories = fold_train_dataset["category"]
        validation_transactions = fold_validation_dataset.drop(columns=["category"])

        calibrated_classifier = build_calibrated_classifier(calibration_splits)
        calibrated_classifier.fit(train_transactions, train_categories)

        if not np.array_equal(calibrated_classifier.classes_, labels):
            raise ValueError("Classifier classes do not match expected labels")

        probabilities[validation_indices] = calibrated_classifier.predict_proba(validation_transactions)

    return probabilities, labels


def evaluate_calibrated_predictions(categories, predictions, output_file=CALIBRATED_CLASSIFICATION_REPORT_FILE):
    report = classification_report(y_true=categories, y_pred=predictions, output_dict=True, zero_division=0)

    report_dataframe = pd.DataFrame(report).transpose()

    print("\nCalibrated classification report:")
    print(report_dataframe.to_string(float_format=lambda value: f"{value:.4f}"))

    output_file.parent.mkdir(parents=True, exist_ok=True)
    report_dataframe.to_csv(output_file, encoding="utf-8", sep=";")

    print(f"\nCalibrated classification report saved to: {output_file}")


def evaluate_probabilities(categories, probabilities, labels):
    log_loss_value = log_loss(y_true=categories, y_proba=probabilities, labels=labels)
    brier_score_value = brier_score_loss(y_true=categories, y_proba=probabilities, labels=labels, scale_by_half=False)

    print("\nProbability evaluation:")
    print(f"Log Loss: {log_loss_value:.4f}")
    print(f"Brier Score: {brier_score_value:.4f}")


def generate_calibration_curve(categories, predictions, confidences, output_file=CALIBRATION_CURVE_FILE):
    correct_predictions = (categories == predictions).astype(int)

    fraction_of_positives, mean_predicted_value = calibration_curve(y_true=correct_predictions, y_prob=confidences, n_bins=10, strategy="uniform")

    figure, axis = plt.subplots(figsize=(8, 8))

    axis.plot([0, 1], [0, 1], linestyle="--", color="gray", label="Perfect calibration")
    axis.plot(mean_predicted_value, fraction_of_positives, marker="o", label="Calibrated LinearSVC")

    axis.set_title("Calibration curve")
    axis.set_xlabel("Mean predicted confidence")
    axis.set_ylabel("Fraction of correct predictions")
    axis.set_xlim(0, 1)
    axis.set_ylim(0, 1)
    axis.legend()
    axis.grid(alpha=0.3)

    figure.tight_layout()

    output_file.parent.mkdir(parents=True, exist_ok=True)
    figure.savefig(output_file, dpi=300, bbox_inches="tight")
    plt.close(figure)

    print(f"\nCalibration curve saved to: {output_file}")


def evaluate_threshold(categories, predictions, confidences, threshold):
    classified_mask = confidences >= threshold
    correct_mask = categories == predictions

    total_transactions = len(categories)
    classified_transactions = np.sum(classified_mask)
    unclassified_transactions = total_transactions - classified_transactions

    correct_predictions = np.sum(classified_mask & correct_mask)
    incorrect_predictions = classified_transactions - correct_predictions

    coverage = classified_transactions / total_transactions
    accuracy = correct_predictions / classified_transactions if classified_transactions > 0 else np.nan

    return {
        "threshold": threshold,
        "total_transactions": total_transactions,
        "classified_transactions": classified_transactions,
        "unclassified_transactions": unclassified_transactions,
        "correct_predictions": correct_predictions,
        "incorrect_predictions": incorrect_predictions,
        "coverage": coverage,
        "accuracy": accuracy
    }


def evaluate_thresholds(categories, predictions, confidences):
    results = []

    for threshold in CONFIDENCE_THRESHOLDS:
        result = evaluate_threshold(categories, predictions, confidences, threshold)
        results.append(result)

    return results


def show_threshold_results(results, output_file=THRESHOLD_RESULTS_FILE):
    results_dataframe = pd.DataFrame(results)

    print("\nConfidence threshold results:")
    print(results_dataframe.to_string(index=False, float_format=lambda value: f"{value:.4f}"))

    output_file.parent.mkdir(parents=True, exist_ok=True)
    results_dataframe.to_csv(output_file, index=False, encoding="utf-8", sep=";")

    print(f"\nConfidence threshold results saved to: {output_file}")


def generate_threshold_curve(results):
    results_dataframe = pd.DataFrame(results)

    figure, axis = plt.subplots(figsize=(10, 6))

    axis.plot(results_dataframe["threshold"], results_dataframe["coverage"], marker="o", label="Coverage")
    axis.plot(results_dataframe["threshold"], results_dataframe["accuracy"], marker="o", label="Accuracy")

    axis.set_title("Confidence threshold evaluation")
    axis.set_xlabel("Confidence threshold")
    axis.set_ylabel("Score")
    axis.set_xlim(0, 1)
    axis.set_ylim(0, 1)
    axis.legend()
    axis.grid(alpha=0.3)

    figure.tight_layout()

    RESULTS_DIR.mkdir(parents=True, exist_ok=True)
    figure.savefig(THRESHOLD_CURVE_FILE, dpi=300, bbox_inches="tight")
    plt.close(figure)

    print(f"\nConfidence threshold curve saved to: {THRESHOLD_CURVE_FILE}")


def calibrate_model():
    dataset = load_dataset()
    train_dataset, _ = split_dataset(dataset)
    cross_validation_splits = create_cross_validation(train_dataset)

    print("Evaluating calibrated model (E68)...")

    probabilities, labels = generate_calibrated_probabilities(train_dataset, cross_validation_splits)
    predictions, confidences = extract_predictions(probabilities, labels)

    categories = train_dataset["category"]

    evaluate_calibrated_predictions(categories, predictions)
    evaluate_probabilities(categories, probabilities, labels)
    generate_calibration_curve(categories, predictions, confidences)

    threshold_results = evaluate_thresholds(categories, predictions, confidences)
    show_threshold_results(threshold_results)
    generate_threshold_curve(threshold_results)


if __name__ == "__main__":
    calibrate_model()