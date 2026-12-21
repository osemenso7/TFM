import pandas as pd

from common.model_config import BASE_DIR

RAW_DIR = BASE_DIR / "data" / "raw"
DATASET_FILE = BASE_DIR / "data" / "processed" / "transactions.csv"

EXPECTED_COLUMNS = ["concept", "amount", "date", "category", "account"]

VALID_CATEGORIES = {
    "Alimentación",
    "Restauración",
    "Vivienda e impuestos",
    "Suministros",
    "Transporte",
    "Compras y ocio",
    "Salud",
    "Deporte",
    "Educación",
    "Viajes",
    "Seguros",
    "Suscripciones",
    "Ingresos",
    "Transferencias",
    "Ahorro e inversión"
}

def validate_columns(dataset):
    if dataset.columns.tolist() != EXPECTED_COLUMNS:
        raise ValueError(f"Invalid dataset columns: {dataset.columns.tolist()}")

    print("[OK] Columns")
    return 0

def validate_missing_values(dataset):
    missing_values = dataset.isna().sum()
    total_missing = int(missing_values.sum())

    if total_missing == 0:
        print("[OK] Missing values")
    else:
        print(f"[ERROR] Missing values: {total_missing}")
        print(missing_values[missing_values > 0])

    return total_missing

def validate_concepts(dataset):
    invalid_concepts = dataset[dataset["concept"].str.strip().eq("").fillna(False)]

    total_invalid = len(invalid_concepts)

    if total_invalid == 0:
        print("[OK] Concepts")
    else:
        print(f"[ERROR] Empty concepts: {total_invalid}")
        print(invalid_concepts)

    return total_invalid

def validate_amounts(dataset):
    invalid_amounts = dataset[
        dataset["amount"].notna()
        & ~dataset["amount"].str.fullmatch(
            r"[+-]?[0-9]+(\.[0-9]{1,2})?", na=False
        )
    ]

    total_invalid = len(invalid_amounts)

    if total_invalid == 0:
        print("[OK] Amounts")
    else:
        print(f"[ERROR] Invalid amounts: {total_invalid}")
        print(invalid_amounts)

    return total_invalid

def validate_dates(dataset):
    valid_format = dataset["date"].str.fullmatch(r"[0-9]{2}/[0-9]{2}/[0-9]{4}", na=False)

    parsed_dates = pd.to_datetime(
        dataset["date"],
        format="%d/%m/%Y",
        errors="coerce"
    )

    invalid_dates = dataset[
        dataset["date"].notna()
        & (~valid_format | parsed_dates.isna())
    ]

    total_invalid = len(invalid_dates)

    if total_invalid == 0:
        print("[OK] Dates")
    else:
        print(f"[ERROR] Invalid dates: {total_invalid}")
        print(invalid_dates)

    return total_invalid

def validate_categories(dataset):
    invalid_categories = dataset[
        dataset["category"].notna()
        & ~dataset["category"].isin(VALID_CATEGORIES)
    ]

    total_invalid = len(invalid_categories)

    if total_invalid == 0:
        print("[OK] Categories")
    else:
        print(f"[ERROR] Invalid categories: {total_invalid}")
        print(invalid_categories)

    return total_invalid

def validate_accounts(dataset):
    valid_accounts = {
        csv_file.stem for csv_file in RAW_DIR.glob("account_*.csv")
    }

    invalid_accounts = dataset[
        dataset["account"].notna()
        & ~dataset["account"].isin(valid_accounts)
    ]

    total_invalid = len(invalid_accounts)

    if total_invalid == 0:
        print("[OK] Accounts")
    else:
        print(f"[ERROR] Invalid accounts: {total_invalid}")
        print(invalid_accounts)

    return total_invalid

def check_duplicates(dataset):
    duplicates = dataset[dataset.duplicated(keep=False)]

    total_duplicates = int(dataset.duplicated().sum())

    if total_duplicates == 0:
        print("[OK] Duplicate transactions")
    else:
        print(f"[WARNING] Duplicate transactions: {total_duplicates}")
        print(duplicates)

    return total_duplicates

def check_category_consistency(dataset):
    categories_per_concept = dataset.groupby("concept")["category"].nunique()

    inconsistent_concepts = categories_per_concept[
        categories_per_concept > 1
    ]

    total_inconsistent = len(inconsistent_concepts)

    if total_inconsistent == 0:
        print("[OK] Category consistency")
    else:
        print(f"[WARNING] Inconsistent concepts: {total_inconsistent}")

        inconsistent_transactions = dataset[
            dataset["concept"].isin(inconsistent_concepts.index)
        ]

        print(inconsistent_transactions.sort_values("concept"))

    return total_inconsistent

def validate_dataset():
    dataset = pd.read_csv(
        DATASET_FILE,
        encoding="utf-8",
        sep=";",
        dtype=str,
        keep_default_na=False,
        na_values=[""]
    )

    print("DATASET VALIDATION")
    print("-" * 40)
    print(f"Total transactions: {len(dataset)}\n")

    validate_columns(dataset)

    total_errors = 0

    total_errors += validate_missing_values(dataset)
    total_errors += validate_concepts(dataset)
    total_errors += validate_amounts(dataset)
    total_errors += validate_dates(dataset)
    total_errors += validate_categories(dataset)
    total_errors += validate_accounts(dataset)

    total_warnings = 0

    total_warnings += check_duplicates(dataset)
    total_warnings += check_category_consistency(dataset)

    print("\n" + "-" * 40)
    print(f"Total errors: {total_errors}")
    print(f"Total warnings: {total_warnings}")

    if total_errors == 0:
        print("Dataset validation passed.")
    else:
        print("Dataset validation failed.")


if __name__ == "__main__":
    validate_dataset()