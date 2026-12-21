from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.preprocessing import StandardScaler, OneHotEncoder
from sklearn.compose import ColumnTransformer
from sklearn.pipeline import Pipeline
from sklearn.svm import LinearSVC


def create_text_transformers(text_type):
    transformers = []

    if text_type in ("word", "both"):
        transformers.append(("word", TfidfVectorizer(analyzer="word", ngram_range=(1, 2), lowercase=False), "processed_concept"))

    if text_type in ("char", "both"):
        transformers.append(("char", TfidfVectorizer(analyzer="char", ngram_range=(3, 5), lowercase=False), "processed_concept"))

    return transformers


def create_amount_transformers(amount_type):
    transformers = []

    if amount_type == "original":
        transformers.append(("amount", StandardScaler(), ["amount"]))

    elif amount_type == "sign_magnitude":
        transformers.append(("amount_sign", "passthrough", ["amount_sign"]))
        transformers.append(("absolute_amount", StandardScaler(), ["absolute_amount"]))

    return transformers


def create_date_transformers(date_type):
    transformers = []

    if date_type in ("day", "both"):
        transformers.append(("day", OneHotEncoder(categories=[list(range(1, 32))]), ["day"]))

    if date_type in ("weekday", "both"):
        transformers.append(("weekday", OneHotEncoder(categories=[list(range(7))]), ["weekday"]))

    return transformers


def build_pipeline(text_type, amount_type=None, date_type=None, class_weight=None):
    if text_type not in ("word", "char", "both"):
        raise ValueError("Invalid text type")

    if amount_type not in (None, "original", "sign_magnitude"):
        raise ValueError("Invalid amount type")

    if date_type not in (None, "day", "weekday", "both"):
        raise ValueError("Invalid date type")

    if class_weight not in (None, "balanced"):
        raise ValueError("Invalid class weight")

    transformers = (create_text_transformers(text_type) + create_amount_transformers(amount_type) + create_date_transformers(date_type))
    preprocessor = ColumnTransformer(transformers=transformers, sparse_threshold=1.0)
    classifier = LinearSVC(class_weight=class_weight, random_state=42, max_iter=10000)
    pipeline = Pipeline(steps=[("preprocessor", preprocessor), ("classifier", classifier)], memory=None)

    return pipeline