import pandas as pd

from common.model_config import BASE_DIR

RAW_DIR = BASE_DIR / "data" / "raw"
PROCESSED_DIR = BASE_DIR / "data" / "processed"
OUTPUT_FILE = PROCESSED_DIR / "transactions.csv"

EXPECTED_COLUMNS = ["concept", "amount", "date", "category", "account"]


def prepare_dataset():
    csv_files = sorted(RAW_DIR.glob("*.csv"))

    if not csv_files:
        raise FileNotFoundError("No CSV files found in the raw directory.")

    dataframes = []

    for csv_file in csv_files:
        df = pd.read_csv(csv_file, encoding="utf-8", sep=";")

        if df.columns.tolist() != EXPECTED_COLUMNS:
            raise ValueError(f"Invalid columns in {csv_file.name}.")

        dataframes.append(df)

        print(f"{csv_file.name}: {len(df)} transactions")

    dataset = pd.concat(dataframes, ignore_index=True)

    PROCESSED_DIR.mkdir(parents=True, exist_ok=True)

    dataset.to_csv(OUTPUT_FILE, index=False, encoding="utf-8", sep=";")

    print(f"\nTotal transactions: {len(dataset)}")
    print(f"Dataset saved to: {OUTPUT_FILE}")


if __name__ == "__main__":
    prepare_dataset()