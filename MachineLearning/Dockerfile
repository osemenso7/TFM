# syntax=docker/dockerfile:1

FROM python:3.13.17-slim

WORKDIR /app

ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY src ./src

RUN --mount=type=secret,id=MODEL_GITHUB_TOKEN,required=true \
    python -c "from pathlib import Path; from urllib.request import Request, urlopen; token = Path('/run/secrets/MODEL_GITHUB_TOKEN').read_text().strip(); request = Request('https://api.github.com/repos/osemenso7/TFM-Model/contents/classifier.joblib?ref=main', headers={'Authorization': 'Bearer ' + token, 'Accept': 'application/vnd.github.raw+json'}); Path('models').mkdir(exist_ok=True); Path('models/classifier.joblib').write_bytes(urlopen(request, timeout=60).read())"

WORKDIR /app/src

EXPOSE 8000

CMD ["sh", "-c", "exec python -m uvicorn api.main:app --host 0.0.0.0 --port ${PORT:-8000}"]