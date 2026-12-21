import re
import numpy as np
import pandas as pd

from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent.parent
PROCESSED_DIR = BASE_DIR / "data" / "processed"
DATASET_FILE = PROCESSED_DIR / "transactions.csv"

def remove_references(concept):
    # Remove masked card numbers
    concept = re.sub(r"\b\d{4}x{4,12}\d{4}\b", " ", concept)

    # Remove masked Revolut references
    concept = re.sub(r"(?<=revolut)\*+\d+\**", " ", concept)

    # Remove bank account references
    concept = re.sub(r"\b\d{4}-\d{8}-\d{2}\b", " ", concept)

    # Remove loan references
    concept = re.sub(r"\bn\.\s*\d{6,}\b", " ", concept)

    # Remove ATM identifiers
    concept = re.sub(r"(cajero automatico)\s+\d{6,}", r"\1 ", concept)

    # Remove international phone numbers
    concept = re.sub(r"\+\d{9,15}\b", " ", concept)

    # Remove dates
    concept = re.sub(r"\b\d{1,2}/\d{1,2}/(?:\d{4}|\d{2})\b", " ", concept)

    return concept


def preprocess_concept(concept):
    concept = concept.lower()
    concept = remove_references(concept)
    concept = re.sub(r"\s+", " ", concept)
    concept = concept.strip()

    return concept


def preprocess_amounts(dataset):
    dataset["amount_sign"] = np.sign(dataset["amount"]).astype(int)
    dataset["absolute_amount"] = dataset["amount"].abs()

    return dataset


def preprocess_dates(dataset, date_format="%d/%m/%Y"):
    dates = pd.to_datetime(dataset["date"], format=date_format)

    dataset["day"] = dates.dt.day
    dataset["weekday"] = dates.dt.day_of_week

    return dataset


def preprocess_dataset(dataset, date_format="%d/%m/%Y"):
    dataset = dataset.copy()

    dataset["processed_concept"] = dataset["concept"].apply(preprocess_concept)
    preprocess_amounts(dataset)
    preprocess_dates(dataset, date_format)

    return dataset