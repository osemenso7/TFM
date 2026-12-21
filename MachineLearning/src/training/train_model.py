import numpy as np
import pandas as pd

from itertools import product
from sklearn.model_selection import cross_validate
from common.model_config import BASE_DIR
from dataset.split_dataset import load_dataset, split_dataset, create_cross_validation
from dataset.preprocess_dataset import preprocess_dataset
from training.build_pipeline import build_pipeline

RESULTS_DIR = BASE_DIR / "results"
RESULTS_FILE = RESULTS_DIR / "experiment_results.csv"


def evaluate_experiment(experiment_id, phase, transactions, categories, cross_validation_splits, text_type, amount_type=None, date_type=None, class_weight=None):
    pipeline = build_pipeline(text_type=text_type, amount_type=amount_type, date_type=date_type, class_weight=class_weight)

    scores = cross_validate(
        estimator=pipeline,
        X=transactions,
        y=categories,
        cv=cross_validation_splits,
        scoring=["accuracy", "f1_macro", "f1_weighted"],
        n_jobs=1,
        error_score="raise"
    )

    result = {
        "experiment_id": experiment_id,
        "phase": phase,
        "text_type": text_type,
        "amount_type": amount_type,
        "date_type": date_type,
        "class_weight": class_weight,
        "accuracy_mean": np.mean(scores["test_accuracy"]),
        "accuracy_std": np.std(scores["test_accuracy"]),
        "f1_macro_mean": np.mean(scores["test_f1_macro"]),
        "f1_macro_std": np.std(scores["test_f1_macro"]),
        "f1_weighted_mean": np.mean(scores["test_f1_weighted"]),
        "f1_weighted_std": np.std(scores["test_f1_weighted"]),
        "fit_time_mean": np.mean(scores["fit_time"]),
        "fit_time_std": np.std(scores["fit_time"]),
        "fit_time_total": np.sum(scores["fit_time"])
    }

    return result


def run_text_experiments(transactions, categories, cross_validation_splits):
    experiments = [
        ("E1", "word", None),
        ("E2", "word", "balanced"),
        ("E3", "char", None),
        ("E4", "char", "balanced"),
        ("E5", "both", None),
        ("E6", "both", "balanced")
    ]

    results = []

    for experiment_id, text_type, class_weight in experiments:
        print(f"Running experiment {experiment_id}...")

        result = evaluate_experiment(
            experiment_id=experiment_id,
            phase="text",
            transactions=transactions,
            categories=categories,
            cross_validation_splits=cross_validation_splits,
            text_type=text_type,
            class_weight=class_weight
        )

        results.append(result)

        print(f"Accuracy: {result['accuracy_mean']:.4f}")
        print(f"F1 macro: {result['f1_macro_mean']:.4f}")
        print(f"F1 weighted: {result['f1_weighted_mean']:.4f}")
        print(f"Total fit time: {result['fit_time_total']:.4f} s")
        print()

    return results


def run_amount_experiments(transactions, categories, cross_validation_splits):
    text_types = ["word", "char", "both"]
    amount_types = ["original", "sign_magnitude"]
    class_weights = [None, "balanced"]
    
    experiments = product(text_types, amount_types, class_weights)

    results = []

    for experiment_number, (text_type, amount_type, class_weight) in enumerate(experiments, start=7):
        experiment_id = f"E{experiment_number}"
        print(f"Running experiment {experiment_id}...")

        result = evaluate_experiment(
            experiment_id=experiment_id,
            phase="amount",
            transactions=transactions,
            categories=categories,
            cross_validation_splits=cross_validation_splits,
            text_type=text_type,
            amount_type=amount_type,
            class_weight=class_weight
        )

        results.append(result)

        print(f"Accuracy: {result['accuracy_mean']:.4f}")
        print(f"F1 macro: {result['f1_macro_mean']:.4f}")
        print(f"F1 weighted: {result['f1_weighted_mean']:.4f}")
        print(f"Total fit time: {result['fit_time_total']:.4f} s")
        print()

    return results


def run_date_experiments(transactions, categories, cross_validation_splits):
    text_types = ["word", "char", "both"]
    amount_types = [None, "original", "sign_magnitude"]
    date_types = ["day", "weekday", "both"]
    class_weights = [None, "balanced"]

    experiments = product(text_types, amount_types, date_types, class_weights)

    results = []

    for experiment_number, (text_type, amount_type, date_type, class_weight) in enumerate(experiments, start=19):
        experiment_id = f"E{experiment_number}"
        print(f"Running experiment {experiment_id}...")

        result = evaluate_experiment(
            experiment_id=experiment_id,
            phase="date",
            transactions=transactions,
            categories=categories,
            cross_validation_splits=cross_validation_splits,
            text_type=text_type,
            amount_type=amount_type,
            date_type=date_type,
            class_weight=class_weight
        )

        results.append(result)

        print(f"Accuracy: {result['accuracy_mean']:.4f}")
        print(f"F1 macro: {result['f1_macro_mean']:.4f}")
        print(f"F1 weighted: {result['f1_weighted_mean']:.4f}")
        print(f"Total fit time: {result['fit_time_total']:.4f} s")
        print()

    return results


def show_results(results):
    results_dataframe = pd.DataFrame(results)

    print("\nExperiment results:")
    print(results_dataframe.to_string(index=False, float_format=lambda value: f"{value:.4f}"))

    RESULTS_DIR.mkdir(parents=True, exist_ok=True)
    results_dataframe.to_csv(RESULTS_FILE, index=False, encoding="utf-8", sep=";")

    print(f"\nResults saved to: {RESULTS_FILE}")


def train_model():
    dataset = load_dataset()
    train_dataset, _ = split_dataset(dataset)
    cross_validation_splits = create_cross_validation(train_dataset)
    train_dataset = preprocess_dataset(train_dataset)

    transactions = train_dataset.drop(columns=["category"])
    categories = train_dataset["category"]

    print("Phase 1: Text experiments\n")
    text_results = run_text_experiments(transactions, categories, cross_validation_splits)
    best_text_result = max(text_results, key=lambda result: result["f1_macro_mean"])
    print(f"Best text experiment: {best_text_result['experiment_id']}")

    print("\nPhase 2: Amount experiments\n")
    amount_results = run_amount_experiments(transactions, categories, cross_validation_splits)
    best_amount_result = max(text_results + amount_results, key=lambda result: result["f1_macro_mean"])
    print(f"Best experiment after phase 2: {best_amount_result['experiment_id']}")

    print("\nPhase 3: Date experiments\n")
    date_results = run_date_experiments(transactions, categories, cross_validation_splits)

    results = text_results + amount_results + date_results
    best_result = max(results, key=lambda result: result["f1_macro_mean"])

    show_results(results)

    print("\nBest experiment:")
    print(f"Experiment: {best_result['experiment_id']}")
    print(f"Text type: {best_result['text_type']}")
    print(f"Amount type: {best_result['amount_type']}")
    print(f"Date type: {best_result['date_type']}")
    print(f"Class weight: {best_result['class_weight']}")
    print(f"Accuracy: {best_result['accuracy_mean']:.4f}")
    print(f"F1 macro: {best_result['f1_macro_mean']:.4f}")
    print(f"F1 weighted: {best_result['f1_weighted_mean']:.4f}")


if __name__ == "__main__":
    train_model()