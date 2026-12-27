"""Снимает с py-fsrs эталонные значения для тестов FsrsScheduler.

Запуск из корня репозитория:
    python -m pip install -r tools/fsrs-reference/requirements.txt
    python tools/fsrs-reference/generate.py
"""

from datetime import datetime, timedelta, timezone
from importlib.metadata import version
from pathlib import Path

from fsrs import Card, Rating, Scheduler

EXPECTED_VERSION = "6.3.4"
ROOT = Path(__file__).resolve().parents[2]
OUTPUT = ROOT / "domain/src/test/resources/fsrs/reference.csv"
START = datetime(2026, 1, 1, tzinfo=timezone.utc)

AGAIN = Rating.Again
GOOD = Rating.Good

# Оценка и опоздание в днях относительно назначенного срока
SEQUENCES = {
    "only_correct": [(GOOD, 0)] * 8,
    "first_wrong": [(AGAIN, 0)] + [(GOOD, 0)] * 6,
    "wrong_after_success": [(GOOD, 0)] * 4 + [(AGAIN, 0)] + [(GOOD, 0)] * 3,
    "late_answers": [(GOOD, 0), (GOOD, 3), (GOOD, 10), (AGAIN, 40), (GOOD, 5), (GOOD, 100)],
    "only_wrong": [(AGAIN, 0)] * 20,
    "wrong_after_long_break": [(AGAIN, 0), (AGAIN, 1000), (GOOD, 0)],
}


def rows():
    scheduler = Scheduler(
        desired_retention=0.9, learning_steps=(), relearning_steps=(), enable_fuzzing=False
    )
    for name, reviews in SEQUENCES.items():
        card = Card(card_id=1, due=START)
        for step, (rating, days_late) in enumerate(reviews):
            reviewed_at = card.due + timedelta(days=days_late)
            card, _ = scheduler.review_card(card, rating, reviewed_at)
            day = (reviewed_at - START).days
            interval = (card.due - reviewed_at).days
            yield f"{name},{step},{day},{rating.name.upper()},{card.stability!r},{card.difficulty!r},{interval}"


def main():
    if version("fsrs") != EXPECTED_VERSION:
        raise SystemExit(f"Нужна fsrs {EXPECTED_VERSION}, установлена {version('fsrs')}")
    lines = ["sequence,step,day,rating,stability,difficulty,interval_days", *rows()]
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")


if __name__ == "__main__":
    main()
