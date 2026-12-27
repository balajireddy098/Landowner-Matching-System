import csv
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

with open(ROOT / "data" / "failed_searches.csv",
          encoding="utf-8") as file:
    cases = list(csv.DictReader(file))

failed = [
    case for case in cases
    if case["search_name"] != case["stored_name"]
]

counts = Counter(
    case["difference_type"] for case in failed
)

total = len(failed)

print("ROOT CAUSE ANALYSIS")
print("Total searches:", len(cases))
print("Failed exact searches:", total)

results = []

for cause, count in counts.most_common():
    percentage = round(count / total * 100, 2)

    print(f"{cause}: {count} ({percentage}%)")

    results.append({
        "root_cause": cause,
        "count": count,
        "percentage": percentage
    })

print("Most common cause:", counts.most_common(1)[0][0])

with open(ROOT / "outputs" / "root_cause_analysis.csv",
          "w", newline="", encoding="utf-8") as file:
    writer = csv.DictWriter(
        file, fieldnames=["root_cause", "count", "percentage"]
    )
    writer.writeheader()
    writer.writerows(results)

print("RCA report saved successfully")