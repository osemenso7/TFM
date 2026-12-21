# Machine Learning – Clasificación de movimientos bancarios

## 1. Descripción

Este módulo implementa el sistema de clasificación automática de movimientos bancarios de la aplicación de gestión de finanzas personales.

El sistema utiliza un modelo de aprendizaje supervisado para predecir la categoría de una transacción a partir de su concepto, importe y fecha.

El modelo se expone mediante un microservicio REST desarrollado con FastAPI, diseñado para ser consumido internamente por el backend Java durante el proceso de importación de movimientos bancarios.

La clasificación mediante aprendizaje automático complementa al motor de reglas personalizadas. Las reglas tienen prioridad sobre el modelo, que únicamente debe recibir aquellas transacciones que no hayan sido clasificadas previamente.

## 2. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Python 3.13.17 | Lenguaje de programación |
| pandas | Manipulación y preprocesamiento de datos |
| NumPy | Operaciones numéricas |
| scikit-learn | Entrenamiento, evaluación y calibración del modelo |
| Matplotlib | Visualización de resultados |
| joblib | Serialización y carga del modelo |
| FastAPI | Implementación de la API REST |
| Pydantic | Validación de peticiones y respuestas |
| Uvicorn | Servidor ASGI |
| pytest | Pruebas automatizadas |
| httpx2 | Pruebas de comunicación HTTP |

Las versiones concretas de las dependencias se encuentran especificadas en el archivo `requirements.txt`.

## 3. Estructura del proyecto

```text
MachineLearning/
├── data/
│   ├── raw/
│   └── processed/
├── models/
│   └── classifier.joblib
├── results/
├── src/
│   ├── api/
│   │   ├── __init__.py
│   │   ├── classification_service.py
│   │   ├── main.py
│   │   └── schemas.py
│   ├── common/
│   │   ├── __init__.py
│   │   ├── model_config.py
│   │   └── prediction_utils.py
│   ├── dataset/
│   │   ├── __init__.py
│   │   ├── prepare_dataset.py
│   │   ├── validate_dataset.py
│   │   ├── explore_dataset.py
│   │   ├── preprocess_dataset.py
│   │   └── split_dataset.py
│   └── training/
│       ├── __init__.py
│       ├── build_pipeline.py
│       ├── train_model.py
│       ├── evaluate_model.py
│       ├── calibrate_model.py
│       ├── final_model.py
│       └── verify_model.py
├── tests/
│   ├── conftest.py
│   ├── test_schemas.py
│   ├── test_classification_service.py
│   ├── test_api.py
│   └── test_performance.py
├── .gitignore
├── pytest.ini
├── requirements.txt
└── README.md
```

### Directorios principales

- **data/raw:** archivos originales utilizados para construir el dataset.
- **data/processed:** dataset procesado.
- **models:** modelo final serializado.
- **results:** resultados de los experimentos realizados durante el entrenamiento.
- **src/api:** implementación del microservicio REST y del servicio de clasificación.
- **src/common:** configuración y funcionalidades compartidas.
- **src/dataset:** preparación, validación, exploración, preprocesamiento y división del dataset.
- **src/training:** construcción, entrenamiento, evaluación, calibración y exportación del modelo.
- **tests:** pruebas automatizadas del módulo.

## 4. Instalación

### 4.1. Requisitos previos

- Python 3.13.
- Gestor de paquetes pip.
- Dataset de movimientos bancarios etiquetados o modelo previamente entrenado.

### 4.2. Creación del entorno virtual

Desde el directorio `MachineLearning`, ejecutar:

```bash
python -m venv .venv
```

Activar el entorno virtual:

```cmd
.venv\Scripts\activate.bat
```

### 4.3. Instalación de dependencias

```bash
python -m pip install -r requirements.txt
```

## 5. Preparación y entrenamiento del modelo

El dataset utilizado está formado por movimientos bancarios reales previamente etiquetados.

Por motivos de privacidad, los archivos originales y el dataset procesado no se incluyen en el repositorio.

Para reproducir el entrenamiento es necesario disponer de los datos correspondientes.

### 5.1. Preparación del dataset

Situar los archivos originales en el directorio `data/raw`.

Desde el directorio `MachineLearning/src`, ejecutar:

```bash
python -m dataset.prepare_dataset
python -m dataset.validate_dataset
python -m dataset.explore_dataset
```

Estos scripts permiten consolidar los datos, comprobar su integridad y analizar sus principales características.

El dataset consolidado se almacena en:

```text
data/processed/transactions.csv
```

### 5.2. Entrenamiento y evaluación

Desde el directorio `MachineLearning/src`, ejecutar:

```bash
python -m training.train_model
python -m training.evaluate_model
python -m training.calibrate_model
```

Durante el entrenamiento se comparan diferentes configuraciones del modelo mediante validación cruzada estratificada por grupos.

La evaluación permite analizar el comportamiento del clasificador y la calibración de sus probabilidades, así como seleccionar un umbral de confianza adecuado.

### 5.3. Generación del modelo final

```bash
python -m training.final_model
```

El modelo final se almacena mediante joblib en:

```text
models/classifier.joblib
```

### 5.4. Verificación del modelo exportado

```bash
python -m training.verify_model
```

Este script permite comprobar que el modelo serializado puede cargarse y evaluarse correctamente sin necesidad de volver a entrenarlo.

Los módulos `preprocess_dataset.py`, `split_dataset.py` y `build_pipeline.py` proporcionan funcionalidades utilizadas durante las diferentes etapas del entrenamiento.

## 6. Modelo de clasificación

### 6.1. Algoritmo

El modelo utiliza un clasificador Support Vector Machine lineal (`LinearSVC`), combinado con un proceso de calibración de probabilidades mediante el método sigmoide.

La configuración seleccionada incorpora las siguientes características:

- Representación textual mediante TF-IDF de palabras y caracteres.
- N-gramas de palabras de tamaños 1 y 2.
- N-gramas de caracteres de tamaños 3 a 5.
- Signo y valor absoluto del importe.
- Día del mes de la transacción.
- Ponderación equilibrada de las clases.

### 6.2. Categorías

El modelo puede predecir las siguientes 14 categorías globales:

1. Alimentación.
2. Restauración.
3. Vivienda e impuestos.
4. Suministros.
5. Transporte.
6. Compras y ocio.
7. Salud.
8. Deporte.
9. Viajes.
10. Seguros.
11. Suscripciones.
12. Ingresos.
13. Transferencias.
14. Ahorro e inversión.

Las categorías personalizadas por los usuarios no forman parte del modelo y deben asignarse mediante reglas personalizadas o clasificación manual.

### 6.3. Umbral de confianza

El umbral de confianza establecido es del 85 %.

Cuando la probabilidad máxima obtenida por el clasificador es igual o superior a dicho umbral, se devuelve la categoría predicha.

En caso contrario, se devuelve la categoría `Sin categorizar`, conservando el valor original de confianza.

Esta estrategia prioriza la fiabilidad de las clasificaciones automáticas frente al número de transacciones clasificadas.

La configuración del modelo y del umbral se encuentra en:

```text
src/common/model_config.py
```

## 7. Ejecución del microservicio

Antes de iniciar el microservicio, debe existir el archivo `models/classifier.joblib`.

Desde el directorio `MachineLearning/src`, ejecutar:

```bash
python -m uvicorn api.main:app --host 127.0.0.1 --port 8000
```

El microservicio estará disponible en:

```text
http://127.0.0.1:8000
```

El modelo se carga una única vez durante el arranque de la aplicación y se reutiliza para atender las peticiones posteriores.

Si se produce un error durante la carga del modelo, el microservicio no completa su arranque.

FastAPI proporciona documentación interactiva de la API en las siguientes direcciones:

- Swagger UI: http://127.0.0.1:8000/docs
- ReDoc: http://127.0.0.1:8000/redoc
- OpenAPI: http://127.0.0.1:8000/openapi.json

## 8. API REST

### 8.1. GET /health

Permite comprobar la disponibilidad del microservicio.

**Respuesta HTTP 200:**

```json
{
    "status": "ok"
}
```

### 8.2. POST /predict

Permite clasificar una o varias transacciones mediante una única petición HTTP.

**Content-Type:** `application/json`

**Ejemplo de petición:**

```json
{
    "transactions": [
        {
            "concept": "MERCADONA",
            "amount": -45.80,
            "date": "2026-12-15"
        }
    ]
}
```

**Campos de entrada:**

| Campo | Tipo | Descripción |
|---|---|---|
| concept | String | Concepto del movimiento bancario |
| amount | Number | Importe de la transacción con su signo |
| date | String | Fecha en formato YYYY-MM-DD |

Todos los campos son obligatorios.

El concepto no puede estar vacío ni contener únicamente espacios en blanco. El importe debe ser un valor numérico finito y la fecha debe ser válida.

Cada petición debe contener entre 1 y 10.000 transacciones.

**Ejemplo de respuesta HTTP 200:**

```json
{
    "predictions": [
        {
            "category": "Alimentación",
            "confidence": 0.9891055152575933
        }
    ]
}
```

**Campos de salida:**

| Campo | Tipo | Descripción |
|---|---|---|
| category | String | Categoría asignada a la transacción |
| confidence | Number | Confianza de la predicción entre 0 y 1 |

Las predicciones se devuelven en el mismo orden en el que se reciben las transacciones.

El servicio no requiere acceso a la base de datos.

### 8.3. Códigos de respuesta

| Código HTTP | Descripción |
|---|---|
| 200 OK | Petición procesada correctamente |
| 422 Unprocessable Content | Error de validación de los datos de entrada |
| 500 Internal Server Error | Error inesperado durante la clasificación |

En caso de producirse un error interno durante la clasificación, se devuelve la siguiente respuesta:

```json
{
    "detail": "Transaction classification failed"
}
```

Los detalles técnicos de la excepción se registran internamente y no se incluyen en la respuesta HTTP.

## 9. Pruebas automatizadas

El módulo dispone de pruebas automatizadas desarrolladas mediante pytest.

Las pruebas se organizan en cuatro archivos:

| Archivo | Finalidad | Casos |
|---|---|---:|
| test_schemas.py | Validación de los esquemas de entrada y salida | 39 |
| test_classification_service.py | Funcionamiento del servicio de clasificación | 8 |
| test_api.py | Endpoints y gestión de errores HTTP | 15 |
| test_performance.py | Rendimiento de la clasificación por lotes | 4 |
| **Total** | | **66** |

### 9.1. Ejecución de las pruebas

Desde el directorio `MachineLearning`, ejecutar:

```bash
python -m pytest -v -s
```

Las pruebas de integración de la API utilizan `TestClient`, por lo que no es necesario iniciar previamente Uvicorn.

Las pruebas que utilizan el clasificador real requieren disponer del archivo `models/classifier.joblib`.

## 10. Resultados del modelo

### 10.1. Evaluación del clasificador

El dataset utilizado para el entrenamiento y evaluación del modelo contiene 6.267 transacciones distribuidas en 14 categorías.

La división de los datos se realiza mediante una estrategia estratificada por grupos, evitando que transacciones exactamente duplicadas pertenezcan simultáneamente a los conjuntos de entrenamiento y prueba.

| Conjunto | Transacciones |
|---|---:|
| Entrenamiento | 5.014 |
| Prueba | 1.253 |
| Total | 6.267 |

Los resultados obtenidos sobre el conjunto de prueba independiente son:

| Métrica | Resultado |
|---|---:|
| Accuracy | 95,69 % |
| Precision macro | 97,12 % |
| Recall macro | 94,41 % |
| F1-score macro | 95,60 % |
| Precision weighted | 95,98 % |
| Recall weighted | 95,69 % |
| F1-score weighted | 95,72 % |
| Log Loss | 0,1490 |
| Brier Score multiclase | 0,0604 |

### 10.2. Evaluación con umbral de confianza

Aplicando el umbral de confianza del 85 % sobre el conjunto de prueba, se obtienen los siguientes resultados:

| Métrica | Resultado |
|---|---:|
| Transacciones evaluadas | 1.253 |
| Transacciones clasificadas | 1.158 |
| Transacciones rechazadas | 95 |
| Clasificaciones correctas aceptadas | 1.147 |
| Clasificaciones incorrectas aceptadas | 11 |
| Cobertura | 92,42 % |
| Accuracy sobre transacciones clasificadas | 99,05 % |

El umbral permite reducir las clasificaciones incorrectas de 54 a 11, evitando aproximadamente el 79,63 % de los errores iniciales a cambio de reducir la cobertura del modelo.

Estos resultados corresponden a la evaluación individual del modelo y no al sistema híbrido completo.

### 10.3. Rendimiento del servicio de clasificación

Las pruebas de rendimiento se realizan utilizando lotes de 1, 100, 1.000 y 10.000 transacciones.

Para cada tamaño se efectúa una ejecución de calentamiento seguida de cinco ejecuciones cronometradas.

| Transacciones | Tiempo medio (s) | Desviación estándar (s) | Mínimo (s) | Máximo (s) | Transacciones/s |
|---:|---:|---:|---:|---:|---:|
| 1 | 0,0074 | 0,0005 | 0,0069 | 0,0080 | 134,76 |
| 100 | 0,0089 | 0,0004 | 0,0086 | 0,0096 | 11.223,12 |
| 1.000 | 0,0240 | 0,0004 | 0,0236 | 0,0245 | 41.719,55 |
| 10.000 | 0,1914 | 0,0177 | 0,1780 | 0,2216 | 52.257,60 |

Los tiempos incluyen la conversión de los datos a DataFrame, el preprocesamiento, la predicción, la aplicación del umbral de confianza y la construcción de la respuesta.

No incluyen la carga inicial del modelo, la validación inicial de la petición, la comunicación HTTP ni la serialización JSON final.

Las pruebas se han realizado en un entorno local mediante lotes construidos a partir de tres transacciones de ejemplo repetidas. Por tanto, los resultados son orientativos y pueden variar según el hardware, la diversidad de los datos y la carga del sistema.

## 11. Seguridad y privacidad

El microservicio está diseñado para su utilización interna por parte del backend de la aplicación.

No gestiona usuarios, autenticación, reglas personalizadas ni conexiones con la base de datos. Su responsabilidad se limita a la clasificación de las transacciones recibidas.

En el entorno de desarrollo, el servidor se configura para escuchar únicamente en la interfaz local (`127.0.0.1`). En otros entornos debe restringirse el acceso al microservicio mediante la configuración de red correspondiente.

Los archivos que contienen movimientos bancarios reales y el modelo serializado se excluyen del control de versiones mediante `.gitignore`.

La carga de modelos mediante joblib debe realizarse exclusivamente a partir de archivos de confianza, ya que la deserialización de archivos manipulados puede provocar la ejecución de código arbitrario.