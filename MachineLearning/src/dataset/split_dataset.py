import pandas as pd

from sklearn.model_selection import StratifiedGroupKFold
from common.model_config import BASE_DIR

PROCESSED_DIR = BASE_DIR / "data" / "processed"
DATASET_FILE = PROCESSED_DIR / "transactions.csv"

RANDOM_STATE = 42


def load_dataset():
    dataset = pd.read_csv(DATASET_FILE, encoding="utf-8", sep=";")
    dataset = dataset[dataset["category"] != "Educación"]
    dataset = dataset.reset_index(drop=True)

    return dataset


def create_groups(dataset):
    return dataset.groupby(["concept", "amount", "date", "category", "account"], sort=False).ngroup()


def split_dataset(dataset):
    groups = create_groups(dataset)
    splitter = StratifiedGroupKFold(n_splits=5, shuffle=True, random_state=RANDOM_STATE)

    train_indices, test_indices = next(splitter.split(dataset, dataset["category"], groups))
    train_dataset = dataset.iloc[train_indices].copy()
    test_dataset = dataset.iloc[test_indices].copy()

    return train_dataset, test_dataset


def create_cross_validation(train_dataset):
    groups = create_groups(train_dataset)
    splitter = StratifiedGroupKFold(n_splits=5, shuffle=True, random_state=RANDOM_STATE)

    return list(splitter.split(train_dataset, train_dataset["category"], groups))