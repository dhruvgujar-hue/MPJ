from __future__ import annotations

from dataclasses import dataclass
import hashlib
from pathlib import Path
from typing import Dict, List

from flask import Flask, flash, redirect, render_template, request, session, url_for


BASE_DIR = Path(__file__).resolve().parent.parent
DATA_DIR = BASE_DIR / "data"
USERS_FILE = DATA_DIR / "users.txt"
STOCKS_FILE = DATA_DIR / "stocks.txt"

SAMPLE_USERS = [
    "demo|demo123|Demo Investor",
    "john|1234|John Carter",
]

SAMPLE_STOCKS = [
    "demo|AAPL|12|182.50",
    "demo|MSFT|4|398.00",
    "demo|KO|20|58.20",
    "john|TSLA|3|230.00",
]


MARKET_DATA = {
    "AAPL": {"price": 215.25, "sector": "Technology", "volatility": 0.18},
    "MSFT": {"price": 425.80, "sector": "Technology", "volatility": 0.15},
    "GOOGL": {"price": 172.40, "sector": "Technology", "volatility": 0.20},
    "AMZN": {"price": 189.60, "sector": "Consumer Discretionary", "volatility": 0.22},
    "TSLA": {"price": 248.90, "sector": "Automotive", "volatility": 0.40},
    "NVDA": {"price": 122.35, "sector": "Technology", "volatility": 0.35},
    "JPM": {"price": 198.10, "sector": "Financial", "volatility": 0.16},
    "V": {"price": 274.20, "sector": "Financial", "volatility": 0.14},
    "WMT": {"price": 72.85, "sector": "Consumer Staples", "volatility": 0.10},
    "KO": {"price": 63.40, "sector": "Consumer Staples", "volatility": 0.08},
    "PFE": {"price": 28.65, "sector": "Healthcare", "volatility": 0.12},
}


@dataclass
class Stock:
    symbol: str
    quantity: int
    buy_price: float

    @property
    def current_price(self) -> float:
        return current_price(self.symbol)

    @property
    def sector(self) -> str:
        return get_sector(self.symbol)

    @property
    def investment(self) -> float:
        return self.buy_price * self.quantity

    @property
    def value(self) -> float:
        return self.current_price * self.quantity

    @property
    def profit_loss(self) -> float:
        return self.value - self.investment


app = Flask(__name__)
app.secret_key = "stock-portfolio-demo-secret"


def ensure_data_dir() -> None:
    DATA_DIR.mkdir(parents=True, exist_ok=True)


def ensure_sample_data() -> None:
    ensure_data_dir()
    user_lines: List[str] = []
    if USERS_FILE.exists():
        user_lines = [line for line in USERS_FILE.read_text(encoding="utf-8").splitlines() if line.strip()]

    existing_usernames = {line.split("|", 1)[0].strip().lower() for line in user_lines if "|" in line}
    for sample in SAMPLE_USERS:
        username = sample.split("|", 1)[0].strip().lower()
        if username not in existing_usernames:
            user_lines.append(sample)
            existing_usernames.add(username)
    USERS_FILE.write_text("\n".join(user_lines) + ("\n" if user_lines else ""), encoding="utf-8")

    stock_lines: List[str] = []
    if STOCKS_FILE.exists():
        stock_lines = [line for line in STOCKS_FILE.read_text(encoding="utf-8").splitlines() if line.strip()]

    deduped_stock_lines: List[str] = []
    existing_stock_records = set()
    for line in stock_lines:
        key = normalize_stock_record(line)
        if key is not None and key not in existing_stock_records:
            deduped_stock_lines.append(line)
            existing_stock_records.add(key)

    for sample in SAMPLE_STOCKS:
        key = normalize_stock_record(sample)
        if key is not None and key not in existing_stock_records:
            deduped_stock_lines.append(sample)
            existing_stock_records.add(key)
    STOCKS_FILE.write_text("\n".join(deduped_stock_lines) + ("\n" if deduped_stock_lines else ""), encoding="utf-8")


def normalize_stock_record(line: str) -> str | None:
    parts = line.split("|")
    if len(parts) < 2:
        return None
    username = parts[0].strip().lower()
    symbol = parts[1].strip().upper()
    if not username or not symbol:
        return None
    return f"{username}|{symbol}"


def load_users() -> Dict[str, Dict[str, str]]:
    ensure_sample_data()
    users: Dict[str, Dict[str, str]] = {}
    if not USERS_FILE.exists():
        return users
    for line in USERS_FILE.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        parts = line.split("|")
        if len(parts) >= 3:
            username = parts[0].strip().lower()
            users[username] = {
                "username": parts[0].strip(),
                "password": parts[1].strip(),
                "full_name": parts[2].strip(),
            }
    return users


def load_stocks() -> Dict[str, List[Stock]]:
    ensure_sample_data()
    portfolios: Dict[str, List[Stock]] = {}
    if not STOCKS_FILE.exists():
        return portfolios
    for line in STOCKS_FILE.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        parts = line.split("|")
        if len(parts) >= 4:
            username = parts[0].strip().lower()
            stock = Stock(parts[1].strip().upper(), int(parts[2].strip()), float(parts[3].strip()))
            portfolios.setdefault(username, []).append(stock)
    return portfolios


def save_users(users: Dict[str, Dict[str, str]]) -> None:
    ensure_data_dir()
    lines = [f"{user['username']}|{user['password']}|{user['full_name']}" for user in users.values()]
    USERS_FILE.write_text("\n".join(lines) + ("\n" if lines else ""), encoding="utf-8")


def save_stocks(portfolios: Dict[str, List[Stock]]) -> None:
    ensure_data_dir()
    lines: List[str] = []
    for username, stocks in portfolios.items():
        for stock in stocks:
            lines.append(f"{username}|{stock.symbol}|{stock.quantity}|{stock.buy_price}")
    STOCKS_FILE.write_text("\n".join(lines) + ("\n" if lines else ""), encoding="utf-8")


def current_price(symbol: str) -> float:
    symbol = symbol.strip().upper()
    if symbol in MARKET_DATA:
        return MARKET_DATA[symbol]["price"]
    digest = hashlib.sha256(symbol.encode("utf-8")).hexdigest()
    stable_number = int(digest[:8], 16)
    return 25.0 + stable_number % 450


def price_source(symbol: str) -> str:
    symbol = symbol.strip().upper()
    if symbol in MARKET_DATA:
        return "Mock market table"
    return "Deterministic fallback formula (25 + stableHash(symbol) % 450)"


def get_sector(symbol: str) -> str:
    symbol = symbol.strip().upper()
    return MARKET_DATA.get(symbol, {}).get("sector", "Miscellaneous")


def get_volatility(symbol: str) -> float:
    symbol = symbol.strip().upper()
    return MARKET_DATA.get(symbol, {}).get("volatility", 0.18)


def merge_stock(stocks: List[Stock], symbol: str, quantity: int, buy_price: float) -> None:
    normalized = symbol.strip().upper()
    for stock in stocks:
        if stock.symbol == normalized:
            total_quantity = stock.quantity + quantity
            weighted_buy_price = ((stock.buy_price * stock.quantity) + (buy_price * quantity)) / total_quantity
            stock.quantity = total_quantity
            stock.buy_price = weighted_buy_price
            return
    stocks.append(Stock(normalized, quantity, buy_price))


def calculate_portfolio_summary(stocks: List[Stock]) -> Dict[str, float]:
    total_investment = sum(stock.investment for stock in stocks)
    total_value = sum(stock.value for stock in stocks)
    profit_loss = total_value - total_investment
    return {
        "investment": total_investment,
        "value": total_value,
        "profit_loss": profit_loss,
    }


def calculate_risk(stocks: List[Stock]) -> Dict[str, str | float]:
    if not stocks:
        return {
            "risk_level": "LOW",
            "diversification_score": 100.0,
            "volatility_score": 0.0,
            "summary": "No holdings. Risk is low because the portfolio is empty.",
        }

    total_value = sum(stock.value for stock in stocks)
    sectors = {stock.sector for stock in stocks}
    max_position_ratio = max((stock.value / total_value) if total_value else 0.0 for stock in stocks)
    volatility = sum(((abs(stock.current_price - stock.buy_price) / max(1.0, stock.buy_price)) * 0.7) + (get_volatility(stock.symbol) * 0.3) for stock in stocks) / len(stocks)

    if len(stocks) == 1 or len(sectors) <= 1 or max_position_ratio >= 0.55 or volatility >= 0.25:
        risk_level = "HIGH"
    elif len(sectors) == 2 or max_position_ratio >= 0.35 or volatility >= 0.12:
        risk_level = "MEDIUM"
    else:
        risk_level = "LOW"

    diversification_score = min(100.0, (len(sectors) * 25.0) + ((1.0 - max_position_ratio) * 50.0))
    return {
        "risk_level": risk_level,
        "diversification_score": round(diversification_score, 2),
        "volatility_score": round(volatility * 100.0, 2),
        "summary": (
            f"Holdings: {len(stocks)}, sectors: {len(sectors)}, largest position: {max_position_ratio * 100.0:.2f}%, "
            f"average volatility: {volatility * 100.0:.2f}%, risk level: {risk_level}"
        ),
    }


@app.route("/", methods=["GET"])
def index():
    if session.get("username"):
        return redirect(url_for("dashboard"))
    return render_template("index.html")


@app.route("/register", methods=["POST"])
def register():
    full_name = request.form.get("full_name", "").strip()
    username = request.form.get("username", "").strip()
    password = request.form.get("password", "").strip()

    if not full_name or not username or not password:
        flash("All registration fields are required.")
        return redirect(url_for("index"))

    users = load_users()
    key = username.lower()
    if key in users:
        flash("Username already exists.")
        return redirect(url_for("index"))

    users[key] = {"username": username, "password": password, "full_name": full_name}
    save_users(users)
    flash("Account created. Please log in.")
    return redirect(url_for("index"))


@app.route("/login", methods=["POST"])
def login():
    username = request.form.get("username", "").strip().lower()
    password = request.form.get("password", "").strip()

    users = load_users()
    user = users.get(username)
    if not user or user["password"] != password:
        flash("Invalid username or password.")
        return redirect(url_for("index"))

    session["username"] = user["username"]
    flash(f"Welcome, {user['full_name']}.")
    return redirect(url_for("dashboard"))


@app.route("/dashboard", methods=["GET"])
def dashboard():
    username = session.get("username")
    if not username:
        return redirect(url_for("index"))

    users = load_users()
    portfolios = load_stocks()
    user = users.get(username.lower())
    stocks = portfolios.get(username.lower(), [])
    summary = calculate_portfolio_summary(stocks)
    risk = calculate_risk(stocks)
    sources = {stock.symbol: price_source(stock.symbol) for stock in stocks}
    return render_template("dashboard.html", user=user, stocks=stocks, summary=summary, risk=risk, sources=sources)


@app.route("/stocks/add", methods=["POST"])
def add_stock():
    username = session.get("username")
    if not username:
        return redirect(url_for("index"))

    symbol = request.form.get("symbol", "").strip().upper()
    quantity = request.form.get("quantity", "").strip()
    buy_price = request.form.get("buy_price", "").strip()

    if not symbol or not quantity or not buy_price:
        flash("Symbol, quantity, and buy price are required.")
        return redirect(url_for("dashboard"))

    portfolios = load_stocks()
    stocks = portfolios.setdefault(username.lower(), [])
    merge_stock(stocks, symbol, int(quantity), float(buy_price))
    save_stocks(portfolios)
    flash("Stock added successfully.")
    return redirect(url_for("dashboard"))


@app.route("/stocks/remove", methods=["POST"])
def remove_stock():
    username = session.get("username")
    if not username:
        return redirect(url_for("index"))

    symbol = request.form.get("symbol", "").strip().upper()
    portfolios = load_stocks()
    stocks = portfolios.get(username.lower(), [])
    portfolios[username.lower()] = [stock for stock in stocks if stock.symbol != symbol]
    save_stocks(portfolios)
    flash("Stock removed if it existed.")
    return redirect(url_for("dashboard"))


@app.route("/logout", methods=["GET"])
def logout():
    session.clear()
    flash("You have been logged out.")
    return redirect(url_for("index"))


if __name__ == "__main__":
    app.run(debug=True)