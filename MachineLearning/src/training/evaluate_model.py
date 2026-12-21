import pandas as pd
import matplotlib.pyplot as plt

from sklearn.model_selection import cross_val_predict
from sklearn.metrics import classification_report, confusion_matrix, ConfusionMatrixDisplay
from common.model_config import BASE_DIR
from dataset.split_dataset import load_dataset, split_dataset, create_cross_validation
from dataset.preprocess_dataset import preprocess_dataset
from training.build_pipeline import build_pipeline

RESULTS_DIR = BASE_DIR / "results"

CLASSIFICATION_REPORT_FILE = RESULTS_DIR / "classification_report.csv"
CONFUSION_MATRIX_FILE = RESULTS_DIR / "confusion_matrix.png"
NORMALIZED_CONFUSION_MATRIX_FILE = RESULTS_DIR / "normalized_confusion_matrix.png"


def generate_predictions(transactions, categories, cross_validation_splits):
    pipeline = build_pipeline(text_type="both", amount_type="sign_magnitude", date_type="day", class_weight="balanced")
    predictions = cross_val_predict(estimator=pipeline, X=transactions, y=categories, cv=cross_validation_splits, n_jobs=1, method="predict")

    return predictions


def generate_classification_report(categories, predictions):
    report = classification_report(y_true=categories, y_pred=predictions, output_dict=True, zero_division=0)
    report_dataframe = pd.DataFrame(report).transpose()

    print("\nClassification report:")
    print(report_dataframe.to_string(float_format=lambda value: f"{value:.4f}"))

    RESULTS_DIR.mkdir(parents=True, exist_ok=True)
    report_dataframe.to_csv(CLASSIFICATION_REPORT_FILE, encoding="utf-8", sep=";")

    print(f"\nClassification report saved to: {CLASSIFICATION_REPORT_FILE}")


def generate_confusion_matrices(categories, predictions, confusion_matrix_file=CONFUSION_MATRIX_FILE, normalized_confusion_matrix_file=NORMALIZED_CONFUSION_MATRIX_FILE):
    labels = sorted(categories.unique())

    absolute_matrix = confusion_matrix(y_true=categories, y_pred=predictions, labels=labels)
    normalized_matrix = confusion_matrix(y_true=categories, y_pred=predictions, labels=labels, normalize="true")

    confusion_matrix_file.parent.mkdir(parents=True, exist_ok=True)
    normalized_confusion_matrix_file.parent.mkdir(parents=True, exist_ok=True)

    save_confusion_matrix(absolute_matrix, labels, "Confusion matrix", "d", confusion_matrix_file)
    save_confusion_matrix(normalized_matrix, labels, "Normalized confusion matrix", ".2%", normalized_confusion_matrix_file)


def save_confusion_matrix(matrix, labels, title, values_format, output_file):
    fig, ax = plt.subplots(figsize=(16, 12))

    display = ConfusionMatrixDisplay(confusion_matrix=matrix, display_labels=labels)
    display.plot(ax=ax, cmap="Blues", values_format=values_format, xticks_rotation=45)

    ax.set_title(title)
    ax.set_xlabel("Predicted category")
    ax.set_ylabel("True category")

    fig.tight_layout()
    fig.savefig(output_file, dpi=300, bbox_inches="tight")
    plt.close(fig)

    print(f"\nConfusion matrix saved to: {output_file}")


def evaluate_model():
    dataset = load_dataset()
    train_dataset, _ = split_dataset(dataset)
    cross_validation_splits = create_cross_validation(train_dataset)
    train_dataset = preprocess_dataset(train_dataset)

    transactions = train_dataset.drop(columns=["category"])
    categories = train_dataset["category"]

    print("Evaluating experiment E68...\n")
    predictions = generate_predictions(transactions, categories, cross_validation_splits)
    generate_classification_report(categories, predictions)
    generate_confusion_matrices(categories, predictions)


if __name__ == "__main__":
    evaluate_model()