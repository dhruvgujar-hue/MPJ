# Stock Market Portfolio & Risk Analysis System

This is a beginner-friendly Java OOP project that demonstrates a stock portfolio manager with simple risk analysis and file-based persistence. It now includes both a console UI and a minimal Flask web UI so you can choose whichever interface you want to demo.

## Features

- User registration and login
- Add, remove, and view stocks in a portfolio
- Calculate total investment, current value, and profit or loss
- Run a simple risk analysis with diversification and volatility checks
- Save data to local text files under `data/`
- Use a minimal Flask front end for browser-based input and output

## Project Structure

- `src/main/java/com/stockportfolio/model/` - domain classes such as `Asset`, `Stock`, `User`, and `Portfolio`
- `src/main/java/com/stockportfolio/service/` - business logic such as `PortfolioService` and `RiskAnalyzer`
- `src/main/java/com/stockportfolio/storage/` - file-based persistence
- `src/main/java/com/stockportfolio/main/` - console entry point
- `flask_app/` - minimal Flask front end and HTML templates
- `src/test/java/com/stockportfolio/tests/` - lightweight Java unit tests

## OOP Concepts Used

- Abstraction: `Asset` is an abstract base class with `calculateValue()` as an abstract method.
- Inheritance: `Stock` extends `Asset`.
- Encapsulation: fields are private and accessed through getters and setters.
- Polymorphism: `Stock` overrides `calculateValue()`, and the risk analyzer is used through the `RiskCalculable` interface.
- Composition: `User` contains a `Portfolio` object.

## Sample Test Data (Auto-Loaded)

You do not need to enter data manually on first run. The app auto-seeds:

- User: `demo` / `demo123` (`Demo Investor`)
- User: `john` / `1234` (`John Carter`)
- Portfolio samples: `AAPL`, `MSFT`, `KO`, `TSLA`

Seed files are created only when `data/users.txt` or `data/stocks.txt` are missing or empty.

## How Current Price Is Determined

- For known symbols, prices come from a built-in mock market table in `MarketDataService` and Flask `MARKET_DATA`.
- For unknown symbols, a deterministic fallback is used: `25 + abs(hash(symbol)) % 450`.
- This fallback keeps prices stable for the same symbol across a run without requiring an external API key.

## How to Run

From the project root on Windows PowerShell:

```powershell
cd "d:\MPJ\MPJ Project"
javac -d out (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp out com.stockportfolio.main.Main
```

To run the Flask UI:

```powershell
cd "d:\MPJ\MPJ Project"
python -m venv .venv
.\.venv\Scripts\activate
pip install -r requirements.txt
python flask_app\app.py
```

Open `http://127.0.0.1:5000` in your browser.

## How to Run Tests

```powershell
cd "d:\MPJ\MPJ Project"
javac -d out (Get-ChildItem -Recurse src\main\java\*.java).FullName
javac -cp out -d out (Get-ChildItem -Recurse src\test\java\*.java).FullName
java -ea -cp out com.stockportfolio.tests.PortfolioTestRunner
```

If you prefer Command Prompt:

```cmd
cd /d "d:\MPJ\MPJ Project"
javac -d out src\main\java\com\stockportfolio\model\*.java src\main\java\com\stockportfolio\service\*.java src\main\java\com\stockportfolio\storage\*.java src\main\java\com\stockportfolio\main\*.java
java -cp out com.stockportfolio.main.Main
```

## Notes

- Data is stored in `data/users.txt` and `data/stocks.txt`.
- Market prices are mocked so the application works offline.
- The console UI is intentionally simple to keep the project centered on Java OOP.
- The Flask UI uses the same file format as the Java app, so both views stay in sync.