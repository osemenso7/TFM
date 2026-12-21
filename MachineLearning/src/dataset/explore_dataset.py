import pandas as pd
import numpy as np
import matplotlib.pyplot as plt

from common.model_config import BASE_DIR

PROCESSED_DIR = BASE_DIR / "data" / "processed"
DATASET_FILE = PROCESSED_DIR / "transactions.csv"

EXPECTED_DISTRIBUTION = {
    "Transferencias": (23.0, 15.0, 30.0),
    "Compras y ocio": (20.0, 15.0, 25.0),
    "Alimentación": (18.0, 15.0, 25.0),
    "Restauración": (12.0, 8.0, 15.0),
    "Transporte": (7.0, 4.0, 10.0),
    "Suministros": (4.0, 2.0, 6.0),
    "Vivienda e impuestos": (3.0, 2.0, 5.0),
    "Ingresos": (3.0, 2.0, 5.0),
    "Suscripciones": (2.5, 1.0, 4.0),
    "Salud": (2.0, 1.0, 3.0),
    "Deporte": (1.5, 1.0, 3.0),
    "Viajes": (1.5, 1.0, 4.0),
    "Seguros": (1.0, 0.5, 2.0),
    "Ahorro e inversión": (1.0, 0.5, 3.0),
    "Educación": (0.5, 0.0, 2.0)
}

def show_general_statistics(dataset):
    print("\nGENERAL STATISTICS")
    print("-" * 40)

    print(f"Total transactions: {len(dataset)}")
    print(f"Total columns: {dataset.shape[1]}")
    print(f"Unique accounts: {dataset['account'].nunique()}")
    print(f"Unique categories: {dataset['category'].nunique()}")
    print(f"Unique concepts: {dataset['concept'].nunique()}")
    print(f"Unique amounts: {dataset['amount'].nunique()}")
    print(f"Unique dates: {dataset['date'].nunique()}")

def show_category_distribution(dataset):
    print("\nCATEGORY DISTRIBUTION")
    print("-" * 40)

    category_counts = dataset["category"].value_counts()

    distribution = pd.DataFrame.from_dict(
        EXPECTED_DISTRIBUTION,
        orient="index",
        columns=["expected", "min", "max"]
    )

    distribution["count"] = category_counts.reindex(
        distribution.index,
        fill_value=0
    )

    distribution["percentage"] = (
        distribution["count"] / len(dataset) * 100
    )

    distribution = distribution[
        ["count", "percentage", "expected", "min", "max"]
    ]

    distribution = distribution.sort_values(
        "count",
        ascending=False
    )

    print(distribution.round(2).to_string())

    return distribution

def plot_category_distribution(distribution):
    positions = np.arange(len(distribution))
    bar_height = 0.35

    fig, ax = plt.subplots(figsize=(12, 8))

    ax.barh(
        positions - bar_height / 2,
        distribution["percentage"],
        height=bar_height,
        color="steelblue",
        label="Actual distribution"
    )

    ax.barh(
        positions + bar_height / 2,
        distribution["expected"],
        height=bar_height,
        color="lightgray",
        label="Expected distribution"
    )

    ax.set_yticks(positions)
    ax.set_yticklabels(distribution.index)
    ax.invert_yaxis()

    ax.set_xlabel("Percentage of transactions (%)")
    ax.set_title("Actual vs. expected category distribution")

    ax.legend()
    ax.grid(axis="x", linestyle="--", alpha=0.3)
    ax.set_axisbelow(True)

    fig.tight_layout()

    output_file = PROCESSED_DIR / "category_distribution.png"

    fig.savefig(output_file, dpi=300, bbox_inches="tight")

    print(f"\nChart saved to: {output_file}")

    plt.show()

def show_concept_statistics(dataset):
    print("\nCONCEPT STATISTICS")
    print("-" * 40)

    concepts = dataset["concept"]

    concept_lengths = concepts.str.len()
    word_counts = concepts.str.split().str.len()

    statistics = pd.DataFrame({
        "characters": concept_lengths.describe(),
        "words": word_counts.describe()
    })

    print(statistics.round(2).to_string())

    return concept_lengths, word_counts

def show_concept_frequency(dataset):
    print("\nCONCEPT FREQUENCY")
    print("-" * 40)

    concept_counts = dataset["concept"].value_counts()

    unique_concepts = len(concept_counts)
    single_concepts = int((concept_counts == 1).sum())
    repeated_concepts = int((concept_counts > 1).sum())

    print(f"Unique concepts: {unique_concepts}")
    print(f"Single-occurrence concepts: {single_concepts}")
    print(f"Repeated concepts: {repeated_concepts}")

    print(
        f"Single-occurrence percentage: "
        f"{single_concepts / unique_concepts * 100:.2f}%"
    )

    print("\nTop 10 most frequent concepts:")
    print(concept_counts.head(10).to_string())

def show_concept_patterns(dataset):
    print("\nCONCEPT PATTERNS")
    print("-" * 40)

    concepts = dataset["concept"]

    patterns = {
        "Contains digits": concepts.str.contains(r"\d"),
        "Contains special characters": concepts.str.contains(r"[^\w\s]"),
        "Contains multiple spaces": concepts.str.contains(r" {2,}"),
        "Contains uppercase letters": concepts.str.contains(r"[A-ZÁÉÍÓÚÜÑ]"),
        "Contains lowercase letters": concepts.str.contains(r"[a-záéíóúüñ]")
    }

    for name, matches in patterns.items():
        count = int(matches.sum())
        percentage = count / len(dataset) * 100

        print(f"{name}: {count} ({percentage:.2f}%)")

def plot_concept_statistics(concept_lengths, word_counts):
    fig, axes = plt.subplots(1, 2, figsize=(12, 5))

    axes[0].hist(
        concept_lengths,
        bins=30,
        color="steelblue",
        edgecolor="white"
    )

    axes[0].set_title("Concept length distribution")
    axes[0].set_xlabel("Number of characters")
    axes[0].set_ylabel("Number of transactions")

    axes[1].hist(
        word_counts,
        bins=np.arange(0.5, word_counts.max() + 1.5, 1),
        color="steelblue",
        edgecolor="white"
    )

    axes[1].set_title("Word count distribution")
    axes[1].set_xlabel("Number of words")
    axes[1].set_ylabel("Number of transactions")

    for ax in axes:
        ax.grid(axis="y", linestyle="--", alpha=0.3)
        ax.set_axisbelow(True)

    fig.tight_layout()

    output_file = PROCESSED_DIR / "concept_statistics.png"

    fig.savefig(output_file, dpi=300, bbox_inches="tight")

    print(f"\nChart saved to: {output_file}")

    plt.show()

def show_amount_statistics(dataset):
    print("\nAMOUNT STATISTICS")
    print("-" * 40)

    amounts = dataset["amount"]

    statistics = pd.DataFrame({
        "amount": amounts.describe(),
        "absolute_amount": amounts.abs().describe()
    })

    print(statistics.round(2).to_string())

def show_amount_sign_distribution(dataset):
    print("\nAMOUNT SIGN DISTRIBUTION")
    print("-" * 40)

    amounts = dataset["amount"]

    signs = {
        "Positive amounts": amounts > 0,
        "Negative amounts": amounts < 0,
        "Zero amounts": amounts == 0
    }

    for name, matches in signs.items():
        count = int(matches.sum())
        percentage = count / len(dataset) * 100

        print(f"{name}: {count} ({percentage:.2f}%)")

def show_amount_statistics_by_category(dataset):
    print("\nAMOUNT STATISTICS BY CATEGORY")
    print("-" * 40)

    statistics = dataset.groupby("category")["amount"].agg(
        count="count",
        min="min",
        max="max",
        mean="mean",
        median="median",
        std="std"
    )

    statistics["absolute_median"] = (
        dataset.groupby("category")["amount"]
        .apply(lambda amounts: amounts.abs().median())
    )

    statistics["positive_percentage"] = (
        dataset.groupby("category")["amount"]
        .apply(lambda amounts: (amounts > 0).mean() * 100)
    )

    statistics["negative_percentage"] = (
        dataset.groupby("category")["amount"]
        .apply(lambda amounts: (amounts < 0).mean() * 100)
    )

    statistics = statistics.sort_values("count", ascending=False)

    print(statistics.round(2).to_string())

def plot_amount_statistics(dataset):
    amounts = dataset["amount"]
    absolute_amounts = amounts.abs()

    log_amounts = np.log1p(absolute_amounts)

    fig, axes = plt.subplots(1, 2, figsize=(12, 5))

    axes[0].hist(
        log_amounts,
        bins=30,
        color="steelblue",
        edgecolor="white"
    )

    axes[0].set_title("Absolute amount distribution")
    axes[0].set_xlabel("Log-transformed absolute amount")
    axes[0].set_ylabel("Number of transactions")

    categories = dataset["category"].value_counts().index

    category_amounts = [
        log_amounts[dataset["category"] == category]
        for category in categories
    ]

    axes[1].boxplot(
        category_amounts,
        tick_labels=categories,
        orientation="horizontal",
        patch_artist=True,
        boxprops={"facecolor": "steelblue", "alpha": 0.7},
        medianprops={"color": "black"}
    )

    axes[1].invert_yaxis()
    axes[1].set_title("Absolute amount distribution by category")
    axes[1].set_xlabel("Log-transformed absolute amount")

    axes[0].grid(axis="y", linestyle="--", alpha=0.3)
    axes[1].grid(axis="x", linestyle="--", alpha=0.3)

    for ax in axes:
        ax.set_axisbelow(True)

    fig.tight_layout()

    output_file = PROCESSED_DIR / "amount_statistics.png"

    fig.savefig(output_file, dpi=300, bbox_inches="tight")

    print(f"\nChart saved to: {output_file}")

    plt.show()

def show_date_statistics(dates):
    print("\nDATE STATISTICS")
    print("-" * 40)

    first_date = dates.min()
    last_date = dates.max()

    total_days = (last_date - first_date).days + 1
    active_days = dates.nunique()

    print(f"First date: {first_date.strftime('%d/%m/%Y')}")
    print(f"Last date: {last_date.strftime('%d/%m/%Y')}")
    print(f"Total days: {total_days}")
    print(f"Days with transactions: {active_days}")
    print(f"Days without transactions: {total_days - active_days}")
    print(f"Average transactions per day: {len(dates) / total_days:.2f}")
    print(f"Average transactions per active day: {len(dates) / active_days:.2f}")

def show_date_distribution(dates):
    print("\nDATE DISTRIBUTION")
    print("-" * 40)

    print("\nTransactions by year:")
    print(dates.dt.year.value_counts().sort_index().to_string())

    print("\nTransactions by year and month:")
    print(dates.dt.to_period("M").value_counts().sort_index().to_string())

    print("\nTransactions by day of the week:")
    weekdays = dates.dt.day_name().value_counts().reindex([
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday"
    ], fill_value=0)

    print(weekdays.to_string())

    print("\nTransactions by day of the month:")
    month_days = dates.dt.day.value_counts().reindex(
        range(1, 32),
        fill_value=0
    )

    print(month_days.to_string())

def show_date_statistics_by_category(dataset, dates):
    print("\nDATE STATISTICS BY CATEGORY")
    print("-" * 40)

    date_data = pd.DataFrame({
        "category": dataset["category"],
        "day": dates.dt.day,
        "weekday": dates.dt.day_of_week
    })

    statistics = date_data.groupby("category").agg(
        count=("day", "count"),
        most_frequent_day=("day", lambda days: days.mode().iloc[0]),
        first_week_percentage=("day", lambda days: (days <= 7).mean() * 100),
        last_week_percentage=("day", lambda days: (
            days >= 25
        ).mean() * 100),
        weekend_percentage=("weekday", lambda days: (
            days >= 5
        ).mean() * 100)
    )

    statistics = statistics.sort_values("count", ascending=False)

    print(statistics.round(2).to_string())

def plot_date_statistics(dates):
    monthly_counts = (
        dates.dt.to_period("M")
        .value_counts()
        .sort_index()
    )

    weekdays = dates.dt.day_of_week.value_counts().reindex(
        range(7),
        fill_value=0
    )

    month_days = dates.dt.day.value_counts().reindex(
        range(1, 32),
        fill_value=0
    )

    fig, axes = plt.subplots(3, 1, figsize=(12, 12))

    axes[0].bar(
        monthly_counts.index.astype(str),
        monthly_counts.values,
        color="steelblue"
    )

    axes[0].set_title("Monthly transaction distribution")
    axes[0].set_xlabel("Month")
    axes[0].set_ylabel("Number of transactions")
    axes[0].tick_params(axis="x", rotation=45)

    axes[1].bar(
        ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
        weekdays.values,
        color="steelblue"
    )

    axes[1].set_title("Transaction distribution by weekday")
    axes[1].set_xlabel("Day of the week")
    axes[1].set_ylabel("Number of transactions")

    axes[2].bar(
        month_days.index,
        month_days.values,
        color="steelblue"
    )

    axes[2].set_title("Transaction distribution by day of the month")
    axes[2].set_xlabel("Day of the month")
    axes[2].set_ylabel("Number of transactions")
    axes[2].set_xticks(range(1, 32))

    for ax in axes:
        ax.grid(axis="y", linestyle="--", alpha=0.3)
        ax.set_axisbelow(True)

    fig.tight_layout()

    output_file = PROCESSED_DIR / "date_statistics.png"

    fig.savefig(output_file, dpi=300, bbox_inches="tight")

    print(f"\nChart saved to: {output_file}")

    plt.show()

def plot_date_distribution_by_category(dataset, dates):
    distribution = pd.crosstab(
        dataset["category"],
        dates.dt.day,
        normalize="index"
    ) * 100

    categories = dataset["category"].value_counts().index

    distribution = distribution.reindex(
        index=categories,
        columns=range(1, 32),
        fill_value=0
    )

    fig, ax = plt.subplots(figsize=(14, 7))

    image = ax.imshow(
        distribution.values,
        cmap="Blues",
        aspect="auto"
    )

    ax.set_xticks(np.arange(31))
    ax.set_xticklabels(range(1, 32))

    ax.set_yticks(np.arange(len(categories)))
    ax.set_yticklabels(categories)

    ax.set_title("Transaction distribution by category and day of the month")
    ax.set_xlabel("Day of the month")
    ax.set_ylabel("Category")

    colorbar = fig.colorbar(image, ax=ax)
    colorbar.set_label("Percentage of category transactions (%)")

    fig.tight_layout()

    output_file = PROCESSED_DIR / "date_distribution_by_category.png"

    fig.savefig(output_file, dpi=300, bbox_inches="tight")

    print(f"\nChart saved to: {output_file}")

    plt.show()


def explore_dataset():
    dataset = pd.read_csv(
        DATASET_FILE,
        encoding="utf-8",
        sep=";"
    )

    show_general_statistics(dataset)

    distribution = show_category_distribution(dataset)
    plot_category_distribution(distribution)

    concept_lengths, word_counts = show_concept_statistics(dataset)
    show_concept_frequency(dataset)
    show_concept_patterns(dataset)
    plot_concept_statistics(concept_lengths, word_counts)

    show_amount_statistics(dataset)
    show_amount_sign_distribution(dataset)
    show_amount_statistics_by_category(dataset)
    plot_amount_statistics(dataset)

    dates = pd.to_datetime(dataset["date"], format="%d/%m/%Y")

    show_date_statistics(dates)
    show_date_distribution(dates)
    show_date_statistics_by_category(dataset, dates)
    plot_date_statistics(dates)
    plot_date_distribution_by_category(dataset, dates)


if __name__ == "__main__":
    explore_dataset()